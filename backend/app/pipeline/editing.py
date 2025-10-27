from __future__ import annotations
import os
import uuid
from typing import List
from moviepy.editor import (
    AudioFileClip,
    ImageClip,
    CompositeVideoClip,
    concatenate_videoclips,
    ColorClip,
)
from PIL import Image, ImageDraw, ImageFont
from ..utils.subtitles import Segment


class VideoEditor:
    def __init__(self, fps: int = 30):
        self.fps = fps
        self.font_path = "/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf"
        if not os.path.exists(self.font_path):
            self.font_path = None

    def _make_subtitle_clip(self, text: str, duration: float, size: tuple[int, int]):
        # Render text onto transparent image using PIL
        w, h = size
        img = Image.new("RGBA", (w, h), (0, 0, 0, 0))
        draw = ImageDraw.Draw(img)
        font_size = max(28, int(h * 0.035))
        font = ImageFont.truetype(self.font_path, font_size) if self.font_path else None
        # text box
        margin = int(h * 0.06)
        max_width = int(w * 0.9)
        # manual wrap
        words = text.split()
        lines: List[str] = []
        current = ""
        for word in words:
            test = (current + " " + word).strip()
            bbox = draw.textbbox((0, 0), test, font=font)
            if bbox[2] > max_width:
                lines.append(current)
                current = word
            else:
                current = test
        if current:
            lines.append(current)
        total_text = "\n".join(lines)
        bbox = draw.multiline_textbbox((0, 0), total_text, font=font, spacing=6)
        tw, th = bbox[2] - bbox[0], bbox[3] - bbox[1]
        x = (w - tw) // 2
        y = h - th - margin
        # draw shadow
        draw.rectangle((x - 12, y - 8, x + tw + 12, y + th + 8), fill=(0, 0, 0, 130))
        draw.multiline_text((x, y), total_text, font=font, fill=(255, 255, 255, 255), spacing=6, align="center")
        import numpy as np
        frame = np.array(img)
        clip = ImageClip(frame).set_duration(duration)
        return clip

    def _ken_burns(self, image_path: str, duration: float, size: tuple[int, int]):
        clip = ImageClip(image_path).set_duration(duration)
        # Scale to cover
        clip = clip.resize(height=size[1]) if clip.h < size[1] else clip
        clip = clip.resize(width=size[0]) if clip.w < size[0] else clip
        # Pan slowly
        def zoom(t):
            return 1.04 + 0.02 * (t / duration)
        def pos(t):
            return (-(clip.w * zoom(t) - size[0]) / 2, -(clip.h * zoom(t) - size[1]) / 2)
        return clip.fx(lambda c: c.resize(lambda t: zoom(t)).set_position(pos))

    def assemble(self, *, images: List[str], narration_wav: str, segments: List[Segment], out_dir: str, resolution: tuple[int, int] = (1080, 1920)) -> tuple[str, str]:
        os.makedirs(out_dir, exist_ok=True)
        # Build visual track by mapping segments to images (cycle if needed)
        visual_clips = []
        for idx, seg in enumerate(segments):
            img_path = images[idx % len(images)] if images else None
            dur = max(0.6, seg.end - seg.start)
            if img_path:
                kb = self._ken_burns(img_path, dur, resolution)
            else:
                kb = ColorClip(size=resolution, color=(10, 10, 14)).set_duration(dur)
            sub = self._make_subtitle_clip(seg.text, dur, resolution)
            composed = CompositeVideoClip([kb.set_position((0, 0)), sub.set_position((0, 0))], size=resolution).set_duration(dur)
            visual_clips.append(composed)
        video = concatenate_videoclips(visual_clips, method="compose")
        audio = AudioFileClip(narration_wav)
        video = video.set_audio(audio)
        out_path = os.path.join(out_dir, f"video_{uuid.uuid4().hex}.mp4")
        video.write_videofile(out_path, fps=self.fps, codec="libx264", audio_codec="aac", threads=4, verbose=False, logger=None)
        srt_path = os.path.join(out_dir, os.path.basename(out_path).replace(".mp4", ".srt"))
        return out_path, srt_path