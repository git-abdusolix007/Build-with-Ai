from __future__ import annotations

from fastapi import APIRouter, Depends, HTTPException
from sqlalchemy.orm import Session

from database import get_db
from models import LearningNarrative, SkillProfile, Student
from schemas import (
    NarrativeResponse,
    StudentDetailOut,
    StudentOut,
)
from services.ai_service import generate_narrative

router = APIRouter(prefix="/api/students", tags=["students"])


@router.get("", response_model=list[StudentOut])
def list_students(db: Session = Depends(get_db)):
    return db.query(Student).order_by(Student.id.asc()).all()


@router.get("/{student_id}", response_model=StudentDetailOut)
def get_student(student_id: int, db: Session = Depends(get_db)):
    student = db.query(Student).filter(Student.id == student_id).first()
    if not student:
        raise HTTPException(status_code=404, detail="Student not found.")

    profiles = (
        db.query(SkillProfile)
        .filter(SkillProfile.student_id == student_id)
        .order_by(SkillProfile.subject.asc(), SkillProfile.topic.asc())
        .all()
    )
    latest_narrative = (
        db.query(LearningNarrative)
        .filter(LearningNarrative.student_id == student_id)
        .order_by(LearningNarrative.created_at.desc())
        .first()
    )

    return StudentDetailOut(
        student=StudentOut.model_validate(student),
        skill_profiles=profiles,
        latest_narrative=latest_narrative,
    )


@router.post("/{student_id}/narrative", response_model=NarrativeResponse)
async def create_narrative(student_id: int, db: Session = Depends(get_db)):
    student = db.query(Student).filter(Student.id == student_id).first()
    if not student:
        raise HTTPException(status_code=404, detail="Student not found.")

    profiles = (
        db.query(SkillProfile)
        .filter(SkillProfile.student_id == student_id)
        .order_by(SkillProfile.avg_score.desc())
        .all()
    )
    if not profiles:
        raise HTTPException(status_code=400, detail="Student has no skill profiles yet.")

    profile_payload = [
        {
            "subject": p.subject,
            "topic": p.topic,
            "avg_score": p.avg_score,
            "bloom_recall_avg": p.bloom_recall_avg,
            "bloom_apply_avg": p.bloom_apply_avg,
            "bloom_analyse_avg": p.bloom_analyse_avg,
            "exam_count": p.exam_count,
        }
        for p in profiles
    ]

    try:
        narrative_text = await generate_narrative(student.name, profile_payload)
    except Exception as exc:  # noqa: BLE001
        raise HTTPException(status_code=502, detail=f"Failed to generate narrative: {exc}") from exc

    narrative = LearningNarrative(student_id=student_id, text=narrative_text)
    db.add(narrative)
    db.commit()

    return NarrativeResponse(text=narrative_text)
