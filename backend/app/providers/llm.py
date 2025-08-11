from __future__ import annotations
import json
from typing import Protocol
import httpx
from jinja2 import Template
from ..config import get_settings

settings = get_settings()


SCRIPT_PROMPT_TMPL = Template(
    """
Escreva um roteiro para um vídeo {{ platform }} no nicho de {{ niche }}.
Tema: {{ theme }}
Idioma: {{ language }}
Duração alvo: {{ duration_seconds }} segundos.

Regras de storytelling:
- Gancho fortíssimo nos primeiros 3–5 segundos
- Quebra de padrão e suspense crescente
- Ritmo com frases curtas e imagens mentais marcantes
- Final chocante ou reflexivo
- Sem enrolação, sem clichês óbvios, 100% original
- Tom dark, misterioso, cinematográfico

Retorne em JSON com campos: title, description, tags (lista), script (lista de sentenças curtas).
"""
)

META_PROMPT_TMPL = Template(
    """
Gere 10 variações de título, descrição curta e 20 tags SEO para um vídeo {{ platform }}.
Tema: {{ theme }} | Nicho: {{ niche }} | Idioma: {{ language }}.

Formato JSON: {"titles": [..], "description": "...", "tags": [..]}
"""
)


class LLMProvider(Protocol):
    async def generate_script(self, *, theme: str, niche: str, platform: str, duration_seconds: int, language: str) -> dict: ...
    async def generate_metadata(self, *, theme: str, niche: str, platform: str, language: str) -> dict: ...


class HuggingFaceLLMProvider:
    def __init__(self, api_key: str, model: str):
        self.api_key = api_key
        self.model = model
        self.client = httpx.AsyncClient(timeout=90)
        self.url = f"https://api-inference.huggingface.co/models/{self.model}"
        self.headers = {"Authorization": f"Bearer {self.api_key}"}

    async def _gen(self, prompt: str) -> str:
        payload = {
            "inputs": prompt,
            "parameters": {
                "max_new_tokens": 800,
                "temperature": 0.9,
                "top_p": 0.95,
                "repetition_penalty": 1.05,
                "return_full_text": False,
            },
            "options": {"wait_for_model": True}
        }
        resp = await self.client.post(self.url, headers=self.headers, json=payload)
        resp.raise_for_status()
        data = resp.json()
        # HF text-generation commonly returns a list with {'generated_text': ...}
        if isinstance(data, list) and len(data) > 0 and isinstance(data[0], dict) and "generated_text" in data[0]:
            return data[0]["generated_text"]
        if isinstance(data, dict) and "generated_text" in data:
            return data["generated_text"]
        # some models return plain string
        if isinstance(data, str):
            return data
        # fallback to stringifying
        return json.dumps(data)

    async def generate_script(self, *, theme: str, niche: str, platform: str, duration_seconds: int, language: str) -> dict:
        prompt = SCRIPT_PROMPT_TMPL.render(
            theme=theme, niche=niche, platform=platform, duration_seconds=duration_seconds, language=language
        )
        text = await self._gen(prompt)
        try:
            return json.loads(text)
        except Exception:
            # simple heuristic
            lines = [s.strip() for s in text.split("\n") if s.strip()]
            return {
                "title": f"{theme} — o lado oculto",
                "description": f"Um mergulho dark em {theme}.",
                "tags": [niche, theme, "dark", platform],
                "script": lines[:20] if lines else [f"Ninguém espera isso sobre {theme}..."]
            }

    async def generate_metadata(self, *, theme: str, niche: str, platform: str, language: str) -> dict:
        prompt = META_PROMPT_TMPL.render(theme=theme, niche=niche, platform=platform, language=language)
        text = await self._gen(prompt)
        try:
            return json.loads(text)
        except Exception:
            return {
                "titles": [f"{theme}: o que ninguém te contou"],
                "description": f"Perspectiva sombria sobre {theme}.",
                "tags": [niche, theme, "dark", platform],
            }


class StubLLMProvider:
    async def generate_script(self, *, theme: str, niche: str, platform: str, duration_seconds: int, language: str) -> dict:
        return {
            "title": f"{theme} — o lado que assusta",
            "description": f"Uma jornada sombria por {theme}.",
            "tags": [niche, theme, "dark", platform],
            "script": [f"Ninguém espera isso sobre {theme}..."] + [f"Um detalhe perturbador de {theme}." for _ in range(8)] + ["No fim, você encara a verdade?"],
        }

    async def generate_metadata(self, *, theme: str, niche: str, platform: str, language: str) -> dict:
        return {
            "titles": [f"{theme}: o segredo proibido", f"{theme}: a verdade sombria"],
            "description": f"Descubra o que não te contam sobre {theme}.",
            "tags": [niche, theme, "dark", platform],
        }


def get_llm_provider() -> LLMProvider:
    if settings.hf_api_key:
        return HuggingFaceLLMProvider(api_key=settings.hf_api_key, model=settings.hf_text_model)
    return StubLLMProvider()