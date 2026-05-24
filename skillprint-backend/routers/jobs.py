from __future__ import annotations

import re
from statistics import mean

from fastapi import APIRouter, Depends
from sqlalchemy.orm import Session

from database import get_db
from models import SkillProfile, Student
from schemas import JobMatchRequest, JobMatchResult
from services.ai_service import match_students

router = APIRouter(prefix="/api/jobs", tags=["jobs"])

DOMAIN_KEYWORDS: dict[str, tuple[str, ...]] = {
    "algorithms": (
        "algorithm",
        "dynamic programming",
        "graph",
        "complexity",
        "dijkstra",
        "binary search",
        "sorting",
        "problem solving",
        "tutor",
    ),
    "ml": (
        "machine learning",
        "regression",
        "classification",
        "gradient descent",
        "feature",
        "model",
        "training",
        "inference",
    ),
    "systems": (
        "backend",
        "api",
        "system design",
        "architecture",
        "database",
        "microservice",
        "distributed",
        "devops",
        "deployment",
    ),
    "data": (
        "data analyst",
        "analytics",
        "statistics",
        "reporting",
        "dashboard",
        "sql",
        "metric",
        "insight",
        "evaluation",
        "validation",
        "database",
        "modeling",
        "feature",
    ),
    "theory": (
        "proof",
        "mathematics",
        "linear algebra",
        "reasoning",
        "formal",
        "theorem",
    ),
}


def _parse_year_filter(value: str | None) -> int | None:
    if not value:
        return None
    if value.lower() == "all":
        return None
    match = re.search(r"\d+", value)
    if not match:
        return None
    return int(match.group(0))


def _job_domain_weights(job_description: str) -> dict[str, float]:
    text = (job_description or "").lower()
    weights: dict[str, float] = {}
    for domain, keywords in DOMAIN_KEYWORDS.items():
        score = sum(1 for keyword in keywords if keyword in text)
        weights[domain] = float(score)

    if any(token in text for token in ("backend", "api", "microservice", "system architecture", "distributed")):
        weights["systems"] += 15.0
    if any(token in text for token in ("machine learning", "regression", "classification", "gradient descent")):
        weights["ml"] += 12.0
    if any(token in text for token in ("data analyst", "analytics", "statistics", "reporting", "dashboard")):
        weights["data"] += 12.0
    if any(token in text for token in ("algorithm", "dynamic programming", "graph", "complexity", "tutor")):
        weights["algorithms"] += 12.0
        weights["theory"] += 6.0

    if sum(weights.values()) == 0:
        return {domain: 1.0 for domain in DOMAIN_KEYWORDS}
    return {domain: value + 1.0 for domain, value in weights.items()}


def _profile_domain_scores(profiles: list[SkillProfile]) -> dict[str, float]:
    domain_values: dict[str, list[float]] = {domain: [] for domain in DOMAIN_KEYWORDS}
    for profile in profiles:
        combined_text = f"{profile.subject} {profile.topic}".lower()
        matched = False
        for domain, keywords in DOMAIN_KEYWORDS.items():
            if any(keyword in combined_text for keyword in keywords):
                domain_values[domain].append(profile.avg_score)
                matched = True
        if not matched:
            domain_values["theory"].append(profile.avg_score)

    scores: dict[str, float] = {}
    for domain, values in domain_values.items():
        scores[domain] = mean(values) if values else 0.0
    return scores


def _heuristic_match(
    job_description: str,
    student: Student,
    profiles: list[SkillProfile],
) -> tuple[float, str]:
    weights = _job_domain_weights(job_description)
    domain_scores = _profile_domain_scores(profiles)
    weight_total = sum(weights.values()) or 1.0
    weighted_score = sum(weights[d] * domain_scores.get(d, 0.0) for d in weights) / weight_total
    gpa_bonus = min(0.05, max(0.0, (student.gpa - 3.5) * 0.02))
    final_score = max(0.0, min(100.0, (weighted_score + gpa_bonus) * 100))

    top_domains = sorted(weights.items(), key=lambda item: item[1], reverse=True)[:2]
    top_domain_names = ", ".join(domain for domain, _ in top_domains)
    explanation = f"Strongest alignment in {top_domain_names}; score derived from verified profile averages."
    return round(final_score, 2), explanation


@router.post("/match", response_model=list[JobMatchResult])
async def match_job(payload: JobMatchRequest, db: Session = Depends(get_db)):
    year_filter = _parse_year_filter(payload.year_filter)

    query = db.query(Student)
    if year_filter:
        query = query.filter(Student.year == year_filter)
    if payload.min_gpa is not None:
        query = query.filter(Student.gpa >= payload.min_gpa)

    students = query.order_by(Student.id.asc()).all()

    profiles_by_student: dict[int, list[SkillProfile]] = {}
    ai_candidates: list[dict] = []
    for student in students:
        profiles = db.query(SkillProfile).filter(SkillProfile.student_id == student.id).all()
        profiles_by_student[student.id] = profiles
        ai_candidates.append(
            {
                "student_id": student.id,
                "name": student.name,
                "year": student.year,
                "gpa": student.gpa,
                "skills": [
                    {
                        "subject": p.subject,
                        "topic": p.topic,
                        "avg_score": p.avg_score,
                    }
                    for p in profiles
                ],
            }
        )

    ai_scores: dict[int, tuple[float, str]] = {}
    if ai_candidates:
        try:
            ai_results = await match_students(payload.job_description, ai_candidates)
            for row in ai_results:
                ai_scores[int(row["student_id"])] = (
                    max(0.0, min(100.0, float(row.get("match_score", 0.0)))),
                    str(row.get("explanation", "AI-ranked match.")),
                )
        except Exception:
            ai_scores = {}

    results: list[JobMatchResult] = []
    for student in students:
        heuristic_score, heuristic_explanation = _heuristic_match(payload.job_description, student, profiles_by_student[student.id])
        if student.id in ai_scores:
            ai_score, ai_explanation = ai_scores[student.id]
            score = round((0.6 * heuristic_score) + (0.4 * ai_score), 2)
            explanation = f"{heuristic_explanation} AI note: {ai_explanation}"
        else:
            score = heuristic_score
            explanation = heuristic_explanation

        results.append(
            JobMatchResult(
                student_id=student.id,
                name=student.name,
                year=student.year,
                gpa=student.gpa,
                match_score=round(score, 2),
                explanation=explanation,
            )
        )

    results.sort(key=lambda item: item.match_score, reverse=True)
    return results
