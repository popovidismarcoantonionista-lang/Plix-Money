from __future__ import annotations
import os
import uuid
from typing import List
import httpx
from PIL import Image
import io
from ..config import get_settings

settings = get_settings()


class ImageryProvider:
    async def generate_images(self, *, prompt: str, num_images: int = 6, aspect_ratio: tuple[int, int] = (9, 16), out_dir: str = ".") -> List[str]:
        raise NotImplementedError


class HuggingFaceImageProvider(ImageryProvider):
    def __init__(self, api_key: str, model: str):
        self.api_key = api_key
        self.model = model
        self.client = httpx.AsyncClient(timeout=300)
        self.url = f"https://api-inference.huggingface.co/models/{self.model}"
        self.headers = {"Authorization": f"Bearer {self.api_key}", "Accept": "image/png"}

    async def _txt2img(self, prompt: str) -> bytes:
        payload = {"inputs": prompt, "options": {"wait_for_model": True}}
        resp = await self.client.post(self.url, headers=self.headers, json=payload)
        resp.raise_for_status()
        return resp.content

    async def generate_images(self, *, prompt: str, num_images: int = 6, aspect_ratio: tuple[int, int] = (9, 16), out_dir: str = ".") -> List[str]:
        os.makedirs(out_dir, exist_ok=True)
        paths: List[str] = []
        for _ in range(num_images):
            img_bytes = await self._txt2img(prompt)
            # ensure image decodes
            img = Image.open(io.BytesIO(img_bytes)).convert("RGB")
            # Optionally enforce 9:16 crop
            w, h = img.size
            target_w, target_h = 768, 1365
            img = img.resize((target_w, target_h))
            path = os.path.join(out_dir, f"img_{uuid.uuid4().hex}.png")
            img.save(path, format="PNG")
            paths.append(path)
        return paths


def get_imagery_provider() -> ImageryProvider:
    if not settings.hf_api_key:
        raise RuntimeError("HF_API_KEY ausente. Configure para usar imagens via Hugging Face.")
    return HuggingFaceImageProvider(api_key=settings.hf_api_key, model=settings.hf_image_model)