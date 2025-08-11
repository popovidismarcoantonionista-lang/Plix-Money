from __future__ import annotations
import os
import io
import uuid
import httpx
from pydub import AudioSegment
from gtts import gTTS
from ..config import get_settings

settings = get_settings()


class TTSProvider:
    async def synthesize(self, *, text: str, language: str = "pt-BR", voice_style: str = "dark_cinematic", out_dir: str = ".") -> str:
        raise NotImplementedError


class ElevenLabsTTS(TTSProvider):
    def __init__(self, api_key: str):
        self.api_key = api_key
        self.client = httpx.AsyncClient(timeout=60)
        # Default voice id can be customized via API; using 'Rachel' as example ID
        self.voice_id = "21m00Tcm4TlvDq8ikWAM"  # public demo voice

    async def synthesize(self, *, text: str, language: str = "pt-BR", voice_style: str = "dark_cinematic", out_dir: str = ".") -> str:
        url = f"https://api.elevenlabs.io/v1/text-to-speech/{self.voice_id}"
        headers = {"xi-api-key": self.api_key, "accept": "audio/mpeg", "Content-Type": "application/json"}
        body = {
            "text": text,
            "model_id": "eleven_multilingual_v2",
            "voice_settings": {"stability": 0.3, "similarity_boost": 0.8, "style": 0.7, "use_speaker_boost": True},
        }
        resp = await self.client.post(url, headers=headers, json=body)
        resp.raise_for_status()
        audio_mp3 = resp.content
        audio = AudioSegment.from_file(io.BytesIO(audio_mp3), format="mp3")
        os.makedirs(out_dir, exist_ok=True)
        out_path = os.path.join(out_dir, f"narration_{uuid.uuid4().hex}.wav")
        audio.export(out_path, format="wav")
        return out_path


class GTTSProvider(TTSProvider):
    async def synthesize(self, *, text: str, language: str = "pt-BR", voice_style: str = "dark_cinematic", out_dir: str = ".") -> str:
        tts = gTTS(text=text, lang="pt" if language.startswith("pt") else "en")
        fp = io.BytesIO()
        tts.write_to_fp(fp)
        fp.seek(0)
        audio = AudioSegment.from_file(fp, format="mp3")
        os.makedirs(out_dir, exist_ok=True)
        out_path = os.path.join(out_dir, f"narration_{uuid.uuid4().hex}.wav")
        audio.export(out_path, format="wav")
        return out_path


def get_tts_provider() -> TTSProvider:
    if settings.eleven_api_key and settings.provider_prefs in ("auto", "eleven", "elevenlabs"):
        return ElevenLabsTTS(api_key=settings.eleven_api_key)
    return GTTSProvider()