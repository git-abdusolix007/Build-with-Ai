from __future__ import annotations

from fastapi import APIRouter, HTTPException

from schemas import QuestionTagRequest, QuestionTagResponse
from services.ai_service import tag_question

router = APIRouter(prefix="/api/questions", tags=["questions"])


@router.post("/tag", response_model=QuestionTagResponse)
async def tag_exam_question(payload: QuestionTagRequest):
    try:
        tags = await tag_question(payload.question_text)
    except Exception as exc:  # noqa: BLE001
        raise HTTPException(status_code=502, detail=f"Failed to tag question: {exc}") from exc
    return QuestionTagResponse(**tags)
