from __future__ import annotations

from datetime import datetime
from typing import Literal

from pydantic import AliasChoices, BaseModel, ConfigDict, Field


class QuestionTagRequest(BaseModel):
    model_config = ConfigDict(populate_by_name=True)

    question_text: str = Field(min_length=5, validation_alias=AliasChoices("question_text", "text"))


class QuestionTagResponse(BaseModel):
    subject: str
    topic: str
    subtopic: str
    bloom_level: str


class ExamCreate(BaseModel):
    title: str
    subject: str
    professor_id: int


class ExamOut(BaseModel):
    model_config = ConfigDict(from_attributes=True)

    id: int
    professor_id: int
    title: str
    subject: str
    created_at: datetime


class ExamWithCount(BaseModel):
    id: int
    professor_id: int
    title: str
    subject: str
    created_at: datetime
    question_count: int


class QuestionCreate(BaseModel):
    text: str
    subject_tag: str
    topic_tag: str
    subtopic_tag: str
    bloom_level: str
    max_score: float = 10.0


class QuestionOut(BaseModel):
    model_config = ConfigDict(from_attributes=True)

    id: int
    exam_id: int
    text: str
    subject_tag: str
    topic_tag: str
    subtopic_tag: str
    bloom_level: str
    max_score: float


class UploadScoresResponse(BaseModel):
    students_updated: int
    scores_created: int
    errors: list[str]


class HeatmapRow(BaseModel):
    topic: str
    avg_score: float
    question_count: int


class SkillProfileOut(BaseModel):
    model_config = ConfigDict(from_attributes=True)

    id: int
    student_id: int
    subject: str
    topic: str
    avg_score: float
    bloom_recall_avg: float | None
    bloom_apply_avg: float | None
    bloom_analyse_avg: float | None
    exam_count: int
    updated_at: datetime


class LearningNarrativeOut(BaseModel):
    model_config = ConfigDict(from_attributes=True)

    id: int
    student_id: int
    text: str
    created_at: datetime


class StudentOut(BaseModel):
    model_config = ConfigDict(from_attributes=True)

    id: int
    name: str
    email: str
    year: int
    gpa: float


class StudentDetailOut(BaseModel):
    student: StudentOut
    skill_profiles: list[SkillProfileOut]
    latest_narrative: LearningNarrativeOut | None


class NarrativeResponse(BaseModel):
    text: str


class JobMatchRequest(BaseModel):
    job_description: str
    year_filter: str | None = None
    min_gpa: float | None = None


class JobMatchResult(BaseModel):
    student_id: int
    name: str
    year: int
    gpa: float
    match_score: float
    explanation: str


class JobMatchResponse(BaseModel):
    results: list[JobMatchResult]


BloomCategory = Literal["recall", "apply", "analyse", "other"]
