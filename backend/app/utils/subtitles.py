from __future__ import annotations
from dataclasses import dataclass
from typing import List


@dataclass
class Segment:
    start: float
    end: float
    text: str


def allocate_timings(script_sentences: list[str], total_duration: float) -> List[Segment]:
    words = [max(1, len(s.split())) for s in script_sentences]
    total_words = sum(words) or 1
    segments: List[Segment] = []
    cursor = 0.0
    for s, w in zip(script_sentences, words):
        dur = max(1.2, total_duration * (w / total_words))
        seg = Segment(start=cursor, end=min(total_duration, cursor + dur), text=s)
        segments.append(seg)
        cursor += dur
    # normalize last end
    if segments:
        segments[-1].end = total_duration
    return segments


def to_srt(segments: List[Segment]) -> str:
    def fmt_time(t: float) -> str:
        ms = int((t - int(t)) * 1000)
        s = int(t) % 60
        m = (int(t) // 60) % 60
        h = int(t) // 3600
        return f"{h:02d}:{m:02d}:{s:02d},{ms:03d}"

    lines: list[str] = []
    for idx, seg in enumerate(segments, start=1):
        lines.append(str(idx))
        lines.append(f"{fmt_time(seg.start)} --> {fmt_time(seg.end)}")
        lines.append(seg.text)
        lines.append("")
    return "\n".join(lines)