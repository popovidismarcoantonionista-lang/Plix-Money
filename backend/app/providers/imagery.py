from __future__ import annotations
import os
import io
import uuid
import random
from typing import List
import base64
import httpx
from PIL import Image, ImageDraw, ImageFilter
from ..config import get_settings

settings = get_settings()


class ImageryProvider:
    async def generate_images(self, *, prompt: str, num_images: int = 6, aspect_ratio: tuple[int, int] = (9, 16), out_dir: str = ".") -> List[str]:
        raise NotImplementedError


class ReplicateSDProvider(ImageryProvider):
    def __init__(self, api_token: str):
        self.api_token = api_token
        self.client = httpx.AsyncClient(timeout=300)
        self.model = "stability-ai/sdxl"

    async def generate_images(self, *, prompt: str, num_images: int = 6, aspect_ratio: tuple[int, int] = (9, 16), out_dir: str = ".") -> List[str]:
        headers = {"Authorization": f"Token {self.api_token}", "Content-Type": "application/json"}
        url = "https://api.replicate.com/v1/predictions"
        w, h = 768, 1344  # ~9:16
        out_paths: List[str] = []
        for _ in range(num_images):
            body = {
                "version": "d24f2049f4e0c00c3c2a165496b2fcd3d4af2b4d27d3b7f8b9d9f3c8c7c9c2f0",
                "input": {
                    "prompt": prompt,
                    "width": w,
                    "height": h,
                },
            }
            resp = await self.client.post(url, headers=headers, json=body)
            resp.raise_for_status()
            data = resp.json()
            get_url = data["urls"]["get"]
            # poll
            while True:
                r = await self.client.get(get_url, headers=headers)
                r.raise_for_status()
                jd = r.json()
                if jd["status"] in ("succeeded", "failed", "canceled"):
                    if jd["status"] == "succeeded":
                        img_url = jd["output"][0]
                        img_bytes = (await self.client.get(img_url)).content
                        os.makedirs(out_dir, exist_ok=True)
                        path = os.path.join(out_dir, f"img_{uuid.uuid4().hex}.png")
                        with open(path, "wb") as f:
                            f.write(img_bytes)
                        out_paths.append(path)
                    break
        return out_paths


class SDWebUIProvider(ImageryProvider):
    def __init__(self, base_url: str):
        self.base_url = base_url.rstrip("/")
        self.client = httpx.AsyncClient(timeout=120)

    async def generate_images(self, *, prompt: str, num_images: int = 6, aspect_ratio: tuple[int, int] = (9, 16), out_dir: str = ".") -> List[str]:
        w, h = 768, 1344
        body = {
            "prompt": prompt,
            "width": w,
            "height": h,
            "steps": 25,
            "sampler_name": "Euler a",
            "batch_size": 1,
            "n_iter": num_images,
            "cfg_scale": 6.5,
            "seed": random.randint(1, 2**31 - 1),
        }
        resp = await self.client.post(f"{self.base_url}/sdapi/v1/txt2img", json=body)
        resp.raise_for_status()
        data = resp.json()
        paths: List[str] = []
        for b64 in data.get("images", []):
            img = Image.open(io.BytesIO(base64.b64decode(b64.split(",")[-1])))
            os.makedirs(out_dir, exist_ok=True)
            path = os.path.join(out_dir, f"img_{uuid.uuid4().hex}.png")
            img.save(path)
            paths.append(path)
        return paths


class ProceduralDarkProvider(ImageryProvider):
    def _make_dark_canvas(self, size: tuple[int, int]) -> Image.Image:
        w, h = size
        img = Image.new("RGB", size, (10, 10, 14))
        draw = ImageDraw.Draw(img)
        # radial vignette
        for r in range(max(w, h)//2, 0, -8):
            alpha = int(255 * (1 - r / (max(w, h)//2 + 1)))
            overlay = Image.new("RGBA", size, (0, 0, 0, alpha//3))
            img = Image.alpha_composite(img.convert("RGBA"), overlay).convert("RGB")
        # subtle noise lines
        for _ in range(200):
            x1 = random.randint(0, w)
            y1 = random.randint(0, h)
            x2 = x1 + random.randint(-30, 30)
            y2 = y1 + random.randint(-30, 30)
            col = (random.randint(20, 40), random.randint(20, 40), random.randint(30, 60))
            draw.line((x1, y1, x2, y2), fill=col, width=1)
        img = img.filter(ImageFilter.GaussianBlur(0.8))
        return img

    async def generate_images(self, *, prompt: str, num_images: int = 6, aspect_ratio: tuple[int, int] = (9, 16), out_dir: str = ".") -> List[str]:
        w, h = 768, 1344
        os.makedirs(out_dir, exist_ok=True)
        paths: List[str] = []
        for _ in range(num_images):
            img = self._make_dark_canvas((w, h))
            path = os.path.join(out_dir, f"img_{uuid.uuid4().hex}.png")
            img.save(path)
            paths.append(path)
        return paths


def get_imagery_provider() -> ImageryProvider:
    # priority by preference
    if settings.replicate_api_token and settings.provider_prefs in ("auto", "replicate"):
        return ReplicateSDProvider(api_token=settings.replicate_api_token)
    if settings.sd_webui_url and settings.provider_prefs in ("auto", "sdwebui"):
        return SDWebUIProvider(base_url=settings.sd_webui_url)
    return ProceduralDarkProvider()