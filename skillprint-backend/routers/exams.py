from __future__ import annotations

import csv
import io
from collections import defaultdict

from fastapi import APIRouter, Depends, File, HTTPException, UploadFile
from sqlalchemy import func
from sqlalchemy.orm import Session

from database import get_db
from models import Exam, ExamScore, Professor, Question, Student
from schemas import (
    ExamCreate,
    ExamOut,
    ExamWithCount,
    HeatmapRow,
    QuestionCreate,
    QuestionOut,
    UploadScoresResponse,
)
from services.skill_service import recalculate_profile

router = APIRouter(prefix="/api/exams", tags=["exams"])


@router.post("", response_model=ExamOut)
def create_exam(payload: ExamCreate, db: Session = Depends(get_db)):
    professor = db.query(Professor).filter(Professor.id == payload.professor_id).first()
    if not professor:
        raise HTTPException(status_code=404, detail="Professor not found.")

    exam = Exam(title=payload.title, subject=payload.subject, professor_id=payload.professor_id)
    db.add(exam)
    db.commit()
    db.refresh(exam)
    return exam


@router.get("/{exam_id}", response_model=ExamWithCount)
def get_exam(exam_id: int, db: Session = Depends(get_db)):
    exam = db.query(Exam).filter(Exam.id == exam_id).first()
    if not exam:
        raise HTTPException(status_code=404, detail="Exam not found.")
    question_count = db.query(func.count(Question.id)).filter(Question.exam_id == exam_id).scalar() or 0
    return ExamWithCount(
        id=exam.id,
        professor_id=exam.professor_id,
        title=exam.title,
        subject=exam.subject,
        created_at=exam.created_at,
        question_count=question_count,
    )


@router.post("/{exam_id}/questions", response_model=QuestionOut)
def add_question(exam_id: int, payload: QuestionCreate, db: Session = Depends(get_db)):
    exam = db.query(Exam).filter(Exam.id == exam_id).first()
    if not exam:
        raise HTTPException(status_code=404, detail="Exam not found.")

    question = Question(
        exam_id=exam_id,
        text=payload.text,
        subject_tag=payload.subject_tag,
        topic_tag=payload.topic_tag,
        subtopic_tag=payload.subtopic_tag,
        bloom_level=payload.bloom_level,
        max_score=payload.max_score,
    )
    db.add(question)
    db.commit()
    db.refresh(question)
    return question


@router.get("/{exam_id}/questions", response_model=list[QuestionOut])
def get_exam_questions(exam_id: int, db: Session = Depends(get_db)):
    exam = db.query(Exam).filter(Exam.id == exam_id).first()
    if not exam:
        raise HTTPException(status_code=404, detail="Exam not found.")
    return db.query(Question).filter(Question.exam_id == exam_id).order_by(Question.id.asc()).all()


@router.post("/{exam_id}/upload-scores", response_model=UploadScoresResponse)
def upload_scores(exam_id: int, file: UploadFile = File(...), db: Session = Depends(get_db)):
    exam = db.query(Exam).filter(Exam.id == exam_id).first()
    if not exam:
        raise HTTPException(status_code=404, detail="Exam not found.")

    if not file.filename or not file.filename.lower().endswith(".csv"):
        raise HTTPException(status_code=400, detail="Only CSV files are supported.")

    raw_data = file.file.read()
    if not raw_data:
        raise HTTPException(status_code=400, detail="Uploaded CSV is empty.")

    reader = csv.DictReader(io.StringIO(raw_data.decode("utf-8-sig")))
    required_columns = {"student_id", "question_id", "score"}
    if not required_columns.issubset(set(reader.fieldnames or [])):
        raise HTTPException(
            status_code=400,
            detail=f"CSV must include columns: {', '.join(sorted(required_columns))}",
        )

    question_ids = {qid for (qid,) in db.query(Question.id).filter(Question.exam_id == exam_id).all()}
    student_ids = {sid for (sid,) in db.query(Student.id).all()}

    errors: list[str] = []
    scores_to_create: list[ExamScore] = []
    updated_students: set[int] = set()

    for line_number, row in enumerate(reader, start=2):
        try:
            student_id = int(str(row["student_id"]).strip())
            question_id = int(str(row["question_id"]).strip())
            score = float(str(row["score"]).strip())
        except Exception:  # noqa: BLE001
            errors.append(f"Line {line_number}: invalid numeric values.")
            continue

        if question_id not in question_ids:
            errors.append(f"Line {line_number}: question_id {question_id} not in exam {exam_id}.")
            continue
        if student_id not in student_ids:
            errors.append(f"Line {line_number}: student_id {student_id} does not exist.")
            continue

        scores_to_create.append(
            ExamScore(
                exam_id=exam_id,
                student_id=student_id,
                question_id=question_id,
                score=score,
            )
        )
        updated_students.add(student_id)

    if scores_to_create:
        db.add_all(scores_to_create)
        db.commit()
        for student_id in updated_students:
            recalculate_profile(student_id, db)

    return UploadScoresResponse(
        students_updated=len(updated_students),
        scores_created=len(scores_to_create),
        errors=errors,
    )


@router.get("/{exam_id}/heatmap", response_model=list[HeatmapRow])
def get_exam_heatmap(exam_id: int, db: Session = Depends(get_db)):
    exam = db.query(Exam).filter(Exam.id == exam_id).first()
    if not exam:
        raise HTTPException(status_code=404, detail="Exam not found.")

    rows = (
        db.query(
            Question.topic_tag.label("topic"),
            func.avg(ExamScore.score / Question.max_score).label("avg_score"),
            func.count(ExamScore.id).label("question_count"),
        )
        .join(ExamScore, ExamScore.question_id == Question.id)
        .filter(Question.exam_id == exam_id)
        .group_by(Question.topic_tag)
        .all()
    )

    heatmap = [
        HeatmapRow(
            topic=row.topic,
            avg_score=round(float(row.avg_score or 0.0), 4),
            question_count=int(row.question_count or 0),
        )
        for row in rows
    ]

    if heatmap:
        return heatmap

    # No scores yet: return topic buckets with zero scores and question counts from exam questions.
    topic_counts = defaultdict(int)
    for (topic,) in db.query(Question.topic_tag).filter(Question.exam_id == exam_id).all():
        topic_counts[topic] += 1

    return [HeatmapRow(topic=topic, avg_score=0.0, question_count=count) for topic, count in topic_counts.items()]
