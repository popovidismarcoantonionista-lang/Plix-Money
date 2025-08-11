from __future__ import annotations
import os
import uuid
import numpy as np
from pydub import AudioSegment


def generate_dark_pad(duration_seconds: float = 60.0, samplerate: int = 44100) -> AudioSegment:
    t = np.linspace(0, duration_seconds, int(samplerate * duration_seconds), endpoint=False)
    # base frequencies for a minor chord pad
    freqs = [130.81, 155.56, 207.65]  # C3, D#3, G#3
    signal = np.zeros_like(t)
    for f in freqs:
        phase = np.random.rand() * 2 * np.pi
        sig = 0.3 * np.sin(2 * np.pi * f * t + phase)
        lfo = 0.5 + 0.5 * np.sin(2 * np.pi * 0.1 * t)
        signal += sig * lfo
    # subtle noise
    noise = 0.02 * np.random.randn(len(t))
    signal += noise
    # normalize
    signal = signal / np.max(np.abs(signal))
    # fade in/out
    fade_len = int(0.8 * samplerate)
    window = np.ones_like(signal)
    window[:fade_len] *= np.linspace(0.0, 1.0, fade_len)
    window[-fade_len:] *= np.linspace(1.0, 0.0, fade_len)
    signal *= window
    # to 16-bit PCM
    pcm = (signal * 32767).astype(np.int16).tobytes()
    audio = AudioSegment(
        data=pcm,
        sample_width=2,
        frame_rate=samplerate,
        channels=1,
    )
    return audio - 12  # reduce volume


def mix_music_with_voice(music: AudioSegment, voice_wav_path: str) -> AudioSegment:
    voice = AudioSegment.from_file(voice_wav_path)
    music = music[: len(voice)] if len(music) > len(voice) else music
    # ducking: lower music under voice
    mixed = voice.overlay(music - 14)
    return mixed