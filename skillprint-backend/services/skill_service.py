from __future__ import annotations

from collections import defaultdict
from statistics import mean

from sqlalchemy.orm import Session

from models import ExamScore, Question, SkillProfile


def _to_bloom_bucket(level: str) -> str:
    normalized = level.strip().lower()
    if normalized in {"recall", "remember", "understand"}:
        return "recall"
    if normalized == "apply":
        return "apply"
    if normalized in {"analyse", "analyze", "evaluate", "create"}:
        return "analyse"
    return "other"


def recalculate_profile(student_id: int, db: Session) -> list[SkillProfile]:
    joined_rows = (
        db.query(ExamScore, Question)
        .join(Question, ExamScore.question_id == Question.id)
        .filter(ExamScore.student_id == student_id)
        .all()
    )

    grouped: dict[tuple[str, str], list[tuple[float, str, int]]] = defaultdict(list)
    exam_ids_by_group: dict[tuple[str, str], set[int]] = defaultdict(set)
    for exam_score, question in joined_rows:
        if question.max_score <= 0:
            continue
        normalized_score = max(0.0, min(1.0, exam_score.score / question.max_score))
        key = (question.subject_tag, question.topic_tag)
        grouped[key].append((normalized_score, question.bloom_level, exam_score.exam_id))
        exam_ids_by_group[key].add(exam_score.exam_id)

    existing = db.query(SkillProfile).filter(SkillProfile.student_id == student_id).all()
    existing_map = {(profile.subject, profile.topic): profile for profile in existing}

    updated_records: list[SkillProfile] = []
    seen_keys: set[tuple[str, str]] = set()

    for (subject, topic), items in grouped.items():
        seen_keys.add((subject, topic))
        all_scores = [score for score, _, _ in items]
        recall_scores = [score for score, level, _ in items if _to_bloom_bucket(level) == "recall"]
        apply_scores = [score for score, level, _ in items if _to_bloom_bucket(level) == "apply"]
        analyse_scores = [score for score, level, _ in items if _to_bloom_bucket(level) == "analyse"]

        payload = {
            "avg_score": mean(all_scores) if all_scores else 0.0,
            "bloom_recall_avg": mean(recall_scores) if recall_scores else None,
            "bloom_apply_avg": mean(apply_scores) if apply_scores else None,
            "bloom_analyse_avg": mean(analyse_scores) if analyse_scores else None,
            "exam_count": len(exam_ids_by_group[(subject, topic)]),
        }

        profile = existing_map.get((subject, topic))
        if profile is None:
            profile = SkillProfile(
                student_id=student_id,
                subject=subject,
                topic=topic,
                **payload,
            )
            db.add(profile)
        else:
            profile.avg_score = payload["avg_score"]
            profile.bloom_recall_avg = payload["bloom_recall_avg"]
            profile.bloom_apply_avg = payload["bloom_apply_avg"]
            profile.bloom_analyse_avg = payload["bloom_analyse_avg"]
            profile.exam_count = payload["exam_count"]

        updated_records.append(profile)

    for profile in existing:
        if (profile.subject, profile.topic) not in seen_keys:
            db.delete(profile)

    db.commit()
    for profile in updated_records:
        db.refresh(profile)
    return updated_records
