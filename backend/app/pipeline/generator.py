from __future__ import annotations
import os
import uuid
from typing import Tuple
from PIL import Image, ImageDraw, ImageFont, ImageFilter
from ..config import Settings
from ..models import GenerateRequest
from ..providers.llm import get_llm_provider
from ..providers.tts import get_tts_provider
from ..providers.imagery import get_imagery_provider
from ..utils.subtitles import allocate_timings, to_srt
from ..utils.audio import generate_dark_pad, mix_music_with_voice
from .editing import VideoEditor


class VideoPipeline:
    def __init__(self, settings: Settings):
        self.settings = settings
        self.llm = get_llm_provider()
        self.tts = get_tts_provider()
        self.img = get_imagery_provider()
        self.editor = VideoEditor()

    async def run(self, req: GenerateRequest, job_dir: str) -> dict:
        os.makedirs(job_dir, exist_ok=True)
        # 1) Script + metadata
        script_data = await self.llm.generate_script(
            theme=req.theme,
            niche=req.niche,
            platform=req.platform,
            duration_seconds=req.duration_seconds,
            language=req.language,
        )
        meta_data = await self.llm.generate_metadata(
            theme=req.theme,
            niche=req.niche,
            platform=req.platform,
            language=req.language,
        )
        title = (meta_data.get("titles") or [script_data.get("title", req.theme)])[0]
        tags = meta_data.get("tags") or script_data.get("tags", [])
        description = meta_data.get("description") or script_data.get("description", "")
        sentences = script_data.get("script") or []
        if not sentences:
            sentences = [script_data.get("title", req.theme)]
        # 2) TTS narration
        narration_wav = await self.tts.synthesize(text=" ".join(sentences), language=req.language, voice_style=req.voice_style, out_dir=job_dir)
        # 3) Imagery generation
        prompt = f"Dark, cinematic, moody, mysterious, {req.niche}, '{req.theme}', dramatic lighting, high contrast, film grain, vignette"
        images = await self.img.generate_images(prompt=prompt, num_images=max(6, len(sentences)//2), out_dir=job_dir)
        # 4) Timings + SRT
        from pydub import AudioSegment
        voice_audio = AudioSegment.from_file(narration_wav)
        segments = allocate_timings(sentences, voice_audio.duration_seconds)
        srt_text = to_srt(segments)
        srt_path = os.path.join(job_dir, f"subs_{uuid.uuid4().hex}.srt")
        with open(srt_path, "w", encoding="utf-8") as f:
            f.write(srt_text)
        # 5) Background music + mix
        music = generate_dark_pad(duration_seconds=voice_audio.duration_seconds)
        mixed = mix_music_with_voice(music, narration_wav)
        mixed_path = os.path.join(job_dir, f"mixed_{uuid.uuid4().hex}.wav")
        mixed.export(mixed_path, format="wav")
        # 6) Video assembly
        video_path, _ = self.editor.assemble(images=images, narration_wav=mixed_path, segments=segments, out_dir=job_dir)
        # 7) Thumbnail
        thumb_path = self._make_thumbnail(title=title, bg_image=images[0] if images else None, out_dir=job_dir)
        # URLs served via StaticFiles
        base_url = "/outputs"
        return {
            "video_url": f"{base_url}/{os.path.basename(job_dir)}/{os.path.basename(video_path)}",
            "thumbnail_url": f"{base_url}/{os.path.basename(job_dir)}/{os.path.basename(thumb_path)}",
            "title": title,
            "description": description,
            "tags": tags,
            "srt_url": f"{base_url}/{os.path.basename(job_dir)}/{os.path.basename(srt_path)}",
        }

    def _make_thumbnail(self, *, title: str, bg_image: str | None, out_dir: str) -> str:
        size = (1280, 720)
        if bg_image and os.path.exists(bg_image):
            img = Image.open(bg_image).convert("RGB").resize(size)
        else:
            from PIL import ImageFilter
            img = Image.new("RGB", size, (12, 12, 16))
        # dark overlay
        overlay = Image.new("RGBA", size, (0, 0, 0, 160))
        img = Image.alpha_composite(img.convert("RGBA"), overlay).convert("RGB")
        draw = ImageDraw.Draw(img)
        try:
            font = ImageFont.truetype("/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf", 68)
        except Exception:
            font = None
        text = title[:60]
        # wrap
        words = text.split()
        lines = []
        current = ""
        for w in words:
            t = (current + " " + w).strip()
            bbox = draw.textbbox((0,0), t, font=font)
            if bbox[2] > int(size[0]*0.9):
                lines.append(current)
                current = w
            else:
                current = t
        if current:
            lines.append(current)
        y = int(size[1]*0.35)
        for i, line in enumerate(lines):
            bbox = draw.textbbox((0,0), line, font=font)
            x = (size[0] - (bbox[2]-bbox[0])) // 2
            # shadow
            draw.text((x+3, y+3), line, font=font, fill=(0,0,0))
            draw.text((x, y), line, font=font, fill=(235,235,240))
            y += (bbox[3]-bbox[1]) + 10
        path = os.path.join(out_dir, f"thumb_{uuid.uuid4().hex}.jpg")
        img.save(path, quality=92)
        return path