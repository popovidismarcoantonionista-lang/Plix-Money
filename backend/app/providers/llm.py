from __future__ import annotations
import os
import random
from typing import Protocol
import httpx
from jinja2 import Template
from ..config import get_settings

settings = get_settings()


SCRIPT_PROMPT_TMPL = Template(
    """
Gere um roteiro para um vídeo {{ platform }} no nicho de {{ niche }}.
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
Gere título (10 variações), descrição curta e 20 tags para SEO para um vídeo {{ platform }}.
Tema: {{ theme }} | Nicho: {{ niche }} | Idioma: {{ language }}.

Formato JSON: {"titles": [..], "description": "...", "tags": [..]}
"""
)


class LLMProvider(Protocol):
    async def generate_script(self, *, theme: str, niche: str, platform: str, duration_seconds: int, language: str) -> dict: ...
    async def generate_metadata(self, *, theme: str, niche: str, platform: str, language: str) -> dict: ...


class OpenAIProvider:
    def __init__(self, api_key: str, model: str):
        self.api_key = api_key
        self.model = model
        self.client = httpx.AsyncClient(timeout=60)

    async def _chat(self, prompt: str) -> str:
        # Use the responses endpoint compatible with Chat Completions style
        url = "https://api.openai.com/v1/chat/completions"
        headers = {"Authorization": f"Bearer {self.api_key}", "Content-Type": "application/json"}
        body = {
            "model": self.model,
            "messages": [
                {"role": "system", "content": "Você é um roteirista especialista em vídeos dark virais."},
                {"role": "user", "content": prompt},
            ],
            "temperature": 0.9,
            "top_p": 0.95,
        }
        resp = await self.client.post(url, headers=headers, json=body)
        resp.raise_for_status()
        data = resp.json()
        return data["choices"][0]["message"]["content"]

    async def generate_script(self, *, theme: str, niche: str, platform: str, duration_seconds: int, language: str) -> dict:
        prompt = SCRIPT_PROMPT_TMPL.render(
            theme=theme, niche=niche, platform=platform, duration_seconds=duration_seconds, language=language
        )
        text = await self._chat(prompt)
        import json
        try:
            return json.loads(text)
        except Exception:
            # fallback: wrap heuristically
            return {
                "title": f"{theme} — o lado oculto",
                "description": f"Um mergulho dark em {theme}.",
                "tags": [niche, theme, "dark", platform],
                "script": [s.strip() for s in text.split("\n") if s.strip()][:20],
            }

    async def generate_metadata(self, *, theme: str, niche: str, platform: str, language: str) -> dict:
        prompt = META_PROMPT_TMPL.render(theme=theme, niche=niche, platform=platform, language=language)
        text = await self._chat(prompt)
        import json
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
        sentences = []
        hook = f"Ninguém espera isso sobre {theme}..." if language.startswith("pt") else f"You won't expect this about {theme}..."
        sentences.append(hook)
        for i in range(8):
            sentences.append(f"[{i+1}] Um fato perturbador sobre {theme} que muda tudo.")
        sentences.append("No fim, a pergunta é: você encara a verdade?")
        return {
            "title": f"{theme} — o lado que assusta",
            "description": f"Uma jornada sombria por {theme}.",
            "tags": [niche, theme, "dark", platform],
            "script": sentences,
        }

    async def generate_metadata(self, *, theme: str, niche: str, platform: str, language: str) -> dict:
        return {
            "titles": [f"{theme}: o segredo proibido", f"{theme}: a verdade sombria"],
            "description": f"Descubra o que não te contam sobre {theme}.",
            "tags": [niche, theme, "dark", platform],
        }


def get_llm_provider() -> LLMProvider:
    if settings.openai_api_key and settings.provider_prefs in ("auto", "openai"):
        return OpenAIProvider(api_key=settings.openai_api_key, model=settings.openai_model)
    return StubLLMProvider()