from __future__ import annotations

from datetime import datetime

from sqlalchemy import DateTime, Float, ForeignKey, Integer, String, Text, UniqueConstraint
from sqlalchemy.orm import Mapped, mapped_column, relationship

from database import Base


class Professor(Base):
    __tablename__ = "professors"

    id: Mapped[int] = mapped_column(Integer, primary_key=True, index=True)
    name: Mapped[str] = mapped_column(String(200), nullable=False)
    email: Mapped[str] = mapped_column(String(255), unique=True, nullable=False)
    department: Mapped[str] = mapped_column(String(200), nullable=False)

    exams: Mapped[list["Exam"]] = relationship(back_populates="professor", cascade="all, delete-orphan")


class Student(Base):
    __tablename__ = "students"

    id: Mapped[int] = mapped_column(Integer, primary_key=True, index=True)
    name: Mapped[str] = mapped_column(String(200), nullable=False)
    email: Mapped[str] = mapped_column(String(255), unique=True, nullable=False)
    year: Mapped[int] = mapped_column(Integer, nullable=False)
    gpa: Mapped[float] = mapped_column(Float, nullable=False)

    scores: Mapped[list["ExamScore"]] = relationship(back_populates="student", cascade="all, delete-orphan")
    skill_profiles: Mapped[list["SkillProfile"]] = relationship(back_populates="student", cascade="all, delete-orphan")
    narratives: Mapped[list["LearningNarrative"]] = relationship(back_populates="student", cascade="all, delete-orphan")


class Exam(Base):
    __tablename__ = "exams"

    id: Mapped[int] = mapped_column(Integer, primary_key=True, index=True)
    professor_id: Mapped[int] = mapped_column(ForeignKey("professors.id"), nullable=False, index=True)
    title: Mapped[str] = mapped_column(String(255), nullable=False)
    subject: Mapped[str] = mapped_column(String(200), nullable=False)
    created_at: Mapped[datetime] = mapped_column(DateTime, default=datetime.utcnow, nullable=False)

    professor: Mapped[Professor] = relationship(back_populates="exams")
    questions: Mapped[list["Question"]] = relationship(back_populates="exam", cascade="all, delete-orphan")
    scores: Mapped[list["ExamScore"]] = relationship(back_populates="exam", cascade="all, delete-orphan")


class Question(Base):
    __tablename__ = "questions"

    id: Mapped[int] = mapped_column(Integer, primary_key=True, index=True)
    exam_id: Mapped[int] = mapped_column(ForeignKey("exams.id"), nullable=False, index=True)
    text: Mapped[str] = mapped_column(Text, nullable=False)
    subject_tag: Mapped[str] = mapped_column(String(200), nullable=False)
    topic_tag: Mapped[str] = mapped_column(String(200), nullable=False)
    subtopic_tag: Mapped[str] = mapped_column(String(200), nullable=False)
    bloom_level: Mapped[str] = mapped_column(String(50), nullable=False)
    max_score: Mapped[float] = mapped_column(Float, default=10.0, nullable=False)

    exam: Mapped[Exam] = relationship(back_populates="questions")
    scores: Mapped[list["ExamScore"]] = relationship(back_populates="question", cascade="all, delete-orphan")


class ExamScore(Base):
    __tablename__ = "exam_scores"

    id: Mapped[int] = mapped_column(Integer, primary_key=True, index=True)
    exam_id: Mapped[int] = mapped_column(ForeignKey("exams.id"), nullable=False, index=True)
    student_id: Mapped[int] = mapped_column(ForeignKey("students.id"), nullable=False, index=True)
    question_id: Mapped[int] = mapped_column(ForeignKey("questions.id"), nullable=False, index=True)
    score: Mapped[float] = mapped_column(Float, nullable=False)

    exam: Mapped[Exam] = relationship(back_populates="scores")
    student: Mapped[Student] = relationship(back_populates="scores")
    question: Mapped[Question] = relationship(back_populates="scores")


class SkillProfile(Base):
    __tablename__ = "skill_profiles"
    __table_args__ = (UniqueConstraint("student_id", "subject", "topic", name="uq_skill_profile_student_subject_topic"),)

    id: Mapped[int] = mapped_column(Integer, primary_key=True, index=True)
    student_id: Mapped[int] = mapped_column(ForeignKey("students.id"), nullable=False, index=True)
    subject: Mapped[str] = mapped_column(String(200), nullable=False)
    topic: Mapped[str] = mapped_column(String(200), nullable=False)
    avg_score: Mapped[float] = mapped_column(Float, nullable=False)
    bloom_recall_avg: Mapped[float | None] = mapped_column(Float, nullable=True)
    bloom_apply_avg: Mapped[float | None] = mapped_column(Float, nullable=True)
    bloom_analyse_avg: Mapped[float | None] = mapped_column(Float, nullable=True)
    exam_count: Mapped[int] = mapped_column(Integer, nullable=False, default=0)
    updated_at: Mapped[datetime] = mapped_column(DateTime, default=datetime.utcnow, onupdate=datetime.utcnow, nullable=False)

    student: Mapped[Student] = relationship(back_populates="skill_profiles")


class LearningNarrative(Base):
    __tablename__ = "learning_narratives"

    id: Mapped[int] = mapped_column(Integer, primary_key=True, index=True)
    student_id: Mapped[int] = mapped_column(ForeignKey("students.id"), nullable=False, index=True)
    text: Mapped[str] = mapped_column(Text, nullable=False)
    created_at: Mapped[datetime] = mapped_column(DateTime, default=datetime.utcnow, nullable=False)

    student: Mapped[Student] = relationship(back_populates="narratives")
