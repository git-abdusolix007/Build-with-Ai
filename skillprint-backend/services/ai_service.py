from __future__ import annotations

import asyncio
import json
import os
import re
from typing import Any

from openai import AsyncAzureOpenAI


def _load_client() -> tuple[AsyncAzureOpenAI, str]:
    endpoint = os.environ.get("AZURE_OPENAI_ENDPOINT", "https://hack-gpa-ai.openai.azure.com/")
    api_key = os.environ.get("AZURE_OPENAI_KEY")
    deployment = os.environ.get("AZURE_OPENAI_DEPLOYMENT", "gpt-4.1-mini")
    api_version = os.environ.get("AZURE_OPENAI_API_VERSION", "2024-12-01-preview")
    if not endpoint or not api_key or not deployment:
        raise RuntimeError("Azure OpenAI environment variables are not configured.")

    client = AsyncAzureOpenAI(
        azure_endpoint=endpoint,
        api_key=api_key,
        api_version=api_version,
    )
    return client, deployment


def _extract_json(content: str) -> Any:
    content = content.strip()
    try:
        return json.loads(content)
    except json.JSONDecodeError:
        match = re.search(r"\{.*\}|\[.*\]", content, re.DOTALL)
        if not match:
            raise
        return json.loads(match.group(0))


async def _with_retry(callable_coro):
    last_error: Exception | None = None
    for attempt in range(2):
        try:
            return await callable_coro()
        except Exception as exc:  # noqa: BLE001
            last_error = exc
            if attempt == 0:
                await asyncio.sleep(1)
                continue
            raise last_error


async def tag_question(question_text: str) -> dict[str, str]:
    client, deployment = _load_client()

    async def _call():
        completion = await client.chat.completions.create(
            model=deployment,
            response_format={"type": "json_object"},
            temperature=0.1,
            messages=[
                {
                    "role": "system",
                    "content": (
                        "You are an academic assessment classifier. "
                        "Return strict JSON with keys: subject, topic, subtopic, bloom_level."
                    ),
                },
                {
                    "role": "user",
                    "content": f"Question: {question_text}",
                },
            ],
        )
        content = completion.choices[0].message.content or "{}"
        payload = _extract_json(content)
        return {
            "subject": str(payload.get("subject", "General")),
            "topic": str(payload.get("topic", "General Topic")),
            "subtopic": str(payload.get("subtopic", "General Subtopic")),
            "bloom_level": str(payload.get("bloom_level", "Understand")),
        }

    return await _with_retry(_call)


async def generate_narrative(student_name: str, profiles: list[dict[str, Any]]) -> str:
    client, deployment = _load_client()

    async def _call():
        completion = await client.chat.completions.create(
            model=deployment,
            temperature=0.4,
            messages=[
                {
                    "role": "system",
                    "content": (
                        "Write a concise academic learning profile (3-5 sentences). "
                        "Mention strengths, growth areas, and one practical recommendation."
                    ),
                },
                {
                    "role": "user",
                    "content": f"Student: {student_name}\nSkill profiles: {json.dumps(profiles)}",
                },
            ],
        )
        return (completion.choices[0].message.content or "").strip()

    return await _with_retry(_call)


async def match_students(job_description: str, students: list[dict[str, Any]]) -> list[dict[str, Any]]:
    client, deployment = _load_client()

    async def _call():
        completion = await client.chat.completions.create(
            model=deployment,
            response_format={"type": "json_object"},
            temperature=0.2,
            messages=[
                {
                    "role": "system",
                    "content": (
                        "Rank students for a job. Return JSON with key 'results' as an array of objects: "
                        "student_id (int), match_score (0-100 number), explanation (short text)."
                    ),
                },
                {
                    "role": "user",
                    "content": (
                        f"Job description:\n{job_description}\n\nCandidates:\n{json.dumps(students)}\n"
                        "Rank all candidates."
                    ),
                },
            ],
        )
        content = completion.choices[0].message.content or "{}"
        parsed = _extract_json(content)
        results = parsed.get("results", [])
        if not isinstance(results, list):
            return []
        normalized: list[dict[str, Any]] = []
        for row in results:
            if not isinstance(row, dict) or "student_id" not in row:
                continue
            normalized.append(
                {
                    "student_id": int(row["student_id"]),
                    "match_score": float(row.get("match_score", 0)),
                    "explanation": str(row.get("explanation", "AI-ranked match.")),
                }
            )
        return normalized

    return await _with_retry(_call)
