from __future__ import annotations
from pydantic import BaseModel, Field
from typing import Optional, Literal
from datetime import datetime

Niche = Literal[
    "psicologia",
    "curiosidades",
    "misterios",
    "crimes_reais",
    "filosofia",
    "religiao",
    "reflexoes",
    "conspiracoes",
]

Platform = Literal["shorts", "tiktok", "instagram_reel", "long_form"]


class GenerateRequest(BaseModel):
    theme: str = Field(..., min_length=3, max_length=200)
    niche: Niche = "misterios"
    platform: Platform = "shorts"
    duration_seconds: int = Field(60, ge=20, le=600)
    language: str = "pt-BR"
    voice_style: str = "dark_cinematic"
    schedule_time: Optional[datetime] = None


class BatchGenerateRequest(BaseModel):
    themes: list[str] = Field(..., min_items=1, max_items=20)
    niche: Niche = "misterios"
    platform: Platform = "shorts"
    duration_seconds: int = 60
    language: str = "pt-BR"
    voice_style: str = "dark_cinematic"
    schedule_time: Optional[datetime] = None


class JobResult(BaseModel):
    video_url: str
    thumbnail_url: str
    title: str
    description: str
    tags: list[str]
    srt_url: str


class JobStatus(BaseModel):
    job_id: str
    status: Literal["queued", "running", "completed", "failed", "scheduled"]
    progress: int = 0
    message: str = ""
    request: GenerateRequest
    result: Optional[JobResult] = None