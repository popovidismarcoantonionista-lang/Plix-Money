# Dark Viral Video Factory

Plataforma end-to-end para gerar vídeos dark automáticos com alta retenção e potencial viral. Interface moderna e responsiva, produção em lote, exportação e agendamento.

## Recursos
- Geração de roteiros com storytelling (ganchos, suspense, quebra de padrão, final impactante)
- Narração com voz humana realista (via API do Hugging Face)
- Geração de imagens/vídeos ilustrativos dark (Stable Diffusion Turbo via Hugging Face)
- Edição automática: cortes, zoom dinâmico, legendas animadas, trilha emocional
- Thumbnails virais otimizadas para CTR
- Título, descrição e tags para YouTube Shorts, TikTok e vídeos longos
- Exportação e agendamento (stub incluído)
- Produção em lote (até 20 temas)
- Múltiplos nichos: psicologia, curiosidades, mistérios, crimes reais, filosofia, religião, reflexões, conspirações

## Arquitetura
- Backend: FastAPI (Python) com provedores exclusivos do Hugging Face Inference API
- Frontend: React + Vite + Tailwind
- Renderização: MoviePy + PIL, áudio próprio com NumPy/PyDub

## Requisitos
- Python 3.10+
- Node 18+
- FFmpeg recomendado (imageio-ffmpeg incluso)

## Variáveis de ambiente
Crie um arquivo `.env` em `backend/` com:

```
HF_API_KEY=
HF_TEXT_MODEL=HuggingFaceH4/zephyr-7b-beta
HF_TTS_MODEL_PT=facebook/mms-tts-por
HF_TTS_MODEL_EN=facebook/mms-tts-eng
HF_IMAGE_MODEL=stabilityai/sdxl-turbo
VIDEO_OUTPUT_DIR=./data/outputs
PROVIDER_PREFS=huggingface
```

A plataforma usa exclusivamente a API do Hugging Face. Modelos podem ser trocados conforme disponibilidade/qualidade.

## Instalação

### Backend
```
cd backend
python -m venv .venv
source .venv/bin/activate
pip install -r requirements.txt
cp .env.example .env  # configure as chaves e modelos
uvicorn app.main:app --reload --host 0.0.0.0 --port 8000
```

### Frontend
```
cd frontend
npm install
npm run dev -- --host
```

Acesse `http://localhost:5173`. O frontend usa o backend em `http://localhost:8000`.

## Observações
- TTS: modelos MMS (facebook/mms-tts-por, -eng) oferecem vozes simples; você pode usar outros TTS no HF (ex.: XTTS v2) ajustando as variáveis.
- Texto: `HuggingFaceH4/zephyr-7b-beta` é leve e bom custo/benefício. Altere para `Qwen/Qwen2.5-7B-Instruct` ou `mistralai/Mixtral-8x7B-Instruct` conforme sua conta.
- Imagens: `stabilityai/sdxl-turbo` é rápido; mude para SDXL/SD1.5 fine-tunados para estética dark.

## Docker (opcional)
```
docker compose up --build
```

## Licença
Uso livre para estudo e prototipagem. Verifique termos dos modelos no Hugging Face.