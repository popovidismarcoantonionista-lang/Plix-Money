import os
import asyncio
from fastapi import FastAPI, BackgroundTasks, HTTPException
from fastapi.middleware.cors import CORSMiddleware
from fastapi.staticfiles import StaticFiles
from pydantic import BaseModel
from .config import Settings, get_settings
from .models import (
    GenerateRequest,
    BatchGenerateRequest,
    JobStatus,
    JobResult,
)
from .pipeline.job_manager import JobManager

settings: Settings = get_settings()
app = FastAPI(title="Dark Viral Video Factory", version="0.1.0")

# CORS for local dev
app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)

# Static files for outputs (optional)
output_dir = os.path.abspath(settings.video_output_dir)
os.makedirs(output_dir, exist_ok=True)
app.mount("/outputs", StaticFiles(directory=output_dir), name="outputs")

job_manager = JobManager(settings=settings)


@app.get("/api/health")
async def health():
    return {"status": "ok"}


@app.post("/api/generate", response_model=JobStatus)
async def generate_video(req: GenerateRequest):
    job = await job_manager.enqueue(req)
    return job


@app.post("/api/batch_generate", response_model=list[JobStatus])
async def batch_generate(req: BatchGenerateRequest):
    jobs: list[JobStatus] = []
    for theme in req.themes:
        single = GenerateRequest(
            theme=theme,
            niche=req.niche,
            platform=req.platform,
            duration_seconds=req.duration_seconds,
            language=req.language,
            voice_style=req.voice_style,
            schedule_time=req.schedule_time,
        )
        job = await job_manager.enqueue(single)
        jobs.append(job)
    return jobs


@app.get("/api/jobs/{job_id}", response_model=JobStatus)
async def get_job(job_id: str):
    job = job_manager.get_status(job_id)
    if job is None:
        raise HTTPException(status_code=404, detail="Job not found")
    return job


@app.get("/api/jobs/{job_id}/result", response_model=JobResult)
async def get_result(job_id: str):
    result = job_manager.get_result(job_id)
    if result is None:
        raise HTTPException(status_code=404, detail="Result not ready")
    return result


@app.get("/api/providers")
async def providers():
    return job_manager.describe_providers()


@app.post("/api/schedule", response_model=JobStatus)
async def schedule(req: GenerateRequest):
    job = await job_manager.enqueue(req, scheduled=True)
    return job