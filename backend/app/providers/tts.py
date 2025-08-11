from __future__ import annotations
import os
import io
import uuid
import httpx
from pydub import AudioSegment
from ..config import get_settings

settings = get_settings()


class TTSProvider:
    async def synthesize(self, *, text: str, language: str = "pt-BR", voice_style: str = "dark_cinematic", out_dir: str = ".") -> str:
        raise NotImplementedError


class HuggingFaceTTS(TTSProvider):
    def __init__(self, api_key: str):
        self.api_key = api_key
        self.client = httpx.AsyncClient(timeout=120)

    def _model_for_language(self, language: str) -> str:
        if language.lower().startswith("pt"):
            return settings.hf_tts_model_pt
        return settings.hf_tts_model_en

    async def synthesize(self, *, text: str, language: str = "pt-BR", voice_style: str = "dark_cinematic", out_dir: str = ".") -> str:
        model = self._model_for_language(language)
        url = f"https://api-inference.huggingface.co/models/{model}"
        headers = {"Authorization": f"Bearer {self.api_key}", "Accept": "audio/wav"}
        body = {"inputs": text, "options": {"wait_for_model": True}}
        resp = await self.client.post(url, headers=headers, json=body)
        resp.raise_for_status()
        audio_wav = resp.content
        os.makedirs(out_dir, exist_ok=True)
        out_path = os.path.join(out_dir, f"narration_{uuid.uuid4().hex}.wav")
        with open(out_path, "wb") as f:
            f.write(audio_wav)
        # validate by loading
        _ = AudioSegment.from_file(out_path)
        return out_path


def get_tts_provider() -> TTSProvider:
    if not settings.hf_api_key:
        raise RuntimeError("HF_API_KEY ausente. Configure para usar TTS via Hugging Face.")
    return HuggingFaceTTS(api_key=settings.hf_api_key)