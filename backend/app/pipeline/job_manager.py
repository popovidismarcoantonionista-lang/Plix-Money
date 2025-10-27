from __future__ import annotations
import os
import uuid
import asyncio
from datetime import datetime
from typing import Optional
from ..config import Settings
from ..models import GenerateRequest, JobStatus, JobResult
from .generator import VideoPipeline


class JobManager:
    def __init__(self, settings: Settings):
        self.settings = settings
        self.pipeline = VideoPipeline(settings)
        self.jobs: dict[str, JobStatus] = {}
        self.results: dict[str, JobResult] = {}
        self.lock = asyncio.Lock()

    def _job_dir(self, job_id: str) -> str:
        d = os.path.join(self.settings.video_output_dir, job_id)
        os.makedirs(d, exist_ok=True)
        return d

    async def enqueue(self, req: GenerateRequest, scheduled: bool = False) -> JobStatus:
        job_id = uuid.uuid4().hex
        status = JobStatus(job_id=job_id, status="scheduled" if scheduled else "queued", progress=0, message="", request=req)
        async with self.lock:
            self.jobs[job_id] = status
        if not scheduled:
            asyncio.create_task(self._run_job(job_id))
        return status

    def get_status(self, job_id: str) -> Optional[JobStatus]:
        return self.jobs.get(job_id)

    def get_result(self, job_id: str) -> Optional[JobResult]:
        return self.results.get(job_id)

    def describe_providers(self):
        return {
            "llm": type(self.pipeline.llm).__name__,
            "tts": type(self.pipeline.tts).__name__,
            "imagery": type(self.pipeline.img).__name__,
        }

    async def _run_job(self, job_id: str):
        job = self.jobs.get(job_id)
        if not job:
            return
        job.status = "running"
        job.progress = 1
        job.message = "Iniciando pipeline"
        self.jobs[job_id] = job
        try:
            job_dir = self._job_dir(job_id)
            # step updates
            job.message = "Gerando roteiro e metadados"
            self.jobs[job_id] = job
            # run pipeline
            result_dict = await self.pipeline.run(job.request, job_dir)
            res = JobResult(**result_dict)
            self.results[job_id] = res
            job.result = res
            job.progress = 100
            job.status = "completed"
            job.message = "Concluído"
            self.jobs[job_id] = job
        except Exception as e:
            job.status = "failed"
            job.message = f"Erro: {e}"
            self.jobs[job_id] = job