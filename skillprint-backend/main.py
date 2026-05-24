from __future__ import annotations

from fastapi import FastAPI
from fastapi.middleware.cors import CORSMiddleware
from dotenv import load_dotenv

from database import Base, engine
from routers.exams import router as exams_router
from routers.jobs import router as jobs_router
from routers.questions import router as questions_router
from routers.students import router as students_router

load_dotenv()

Base.metadata.create_all(bind=engine)

app = FastAPI(title="SkillPrint Backend", version="1.0.0")

app.add_middleware(
    CORSMiddleware,
    allow_origins=["http://localhost:5173"],
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)

app.include_router(questions_router)
app.include_router(exams_router)
app.include_router(students_router)
app.include_router(jobs_router)


@app.get("/")
def healthcheck():
    return {"status": "ok", "service": "skillprint-backend"}
