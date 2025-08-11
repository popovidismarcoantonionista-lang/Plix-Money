import os
from functools import lru_cache
from pydantic import BaseModel
from dotenv import load_dotenv

load_dotenv()


class Settings(BaseModel):
    # Hugging Face
    hf_api_key: str | None = os.getenv("HF_API_KEY")
    hf_text_model: str = os.getenv("HF_TEXT_MODEL", "HuggingFaceH4/zephyr-7b-beta")
    hf_tts_model_pt: str = os.getenv("HF_TTS_MODEL_PT", "facebook/mms-tts-por")
    hf_tts_model_en: str = os.getenv("HF_TTS_MODEL_EN", "facebook/mms-tts-eng")
    hf_image_model: str = os.getenv("HF_IMAGE_MODEL", "stabilityai/sdxl-turbo")

    # Legacy providers (kept for compatibility but unused if HF is set)
    openai_api_key: str | None = os.getenv("OPENAI_API_KEY")
    openai_model: str = os.getenv("OPENAI_MODEL", "gpt-4o-mini")
    eleven_api_key: str | None = os.getenv("ELEVEN_API_KEY")
    replicate_api_token: str | None = os.getenv("REPLICATE_API_TOKEN")
    pexels_api_key: str | None = os.getenv("PEXELS_API_KEY")
    sd_webui_url: str | None = os.getenv("SD_WEBUI_URL")

    video_output_dir: str = os.getenv("VIDEO_OUTPUT_DIR", "./data/outputs")
    provider_prefs: str = os.getenv("PROVIDER_PREFS", "huggingface")


@lru_cache
def get_settings() -> "Settings":
    return Settings()