# Dark Viral Video Factory

Plataforma end-to-end para gerar vídeos dark automáticos com alta retenção e potencial viral. Interface moderna e responsiva, produção em lote, exportação e agendamento.

## Recursos
- Geração de roteiros com storytelling (ganchos, suspense, quebra de padrão, final impactante)
- Narração com voz humana realista (via provedores TTS) com pausas e emoção
- Geração de imagens/vídeos ilustrativos com estética dark (IA ou fallback procedural)
- Edição automática: cortes, zoom dinâmico, legendas animadas, trilha emocional
- Thumbnails virais otimizadas para CTR
- Título, descrição e tags para YouTube Shorts, TikTok e vídeos longos
- Exportação e agendamento (stub incluído)
- Produção em lote (até 20 temas)
- Múltiplos nichos: psicologia, curiosidades, mistérios, crimes reais, filosofia, religião, reflexões, conspirações

## Arquitetura
- Backend: FastAPI (Python), pipeline modular com provedores pluggáveis (LLM, TTS, Imagem)
- Frontend: React + Vite + Tailwind, UI responsiva (mobile e desktop)
- Renderização de vídeo: MoviePy + PIL, áudio gerado/procedural com NumPy/PyDub

## Requisitos
- Python 3.10+
- Node 18+
- FFmpeg recomendado (melhor performance), mas não obrigatório

## Variáveis de ambiente (opcionais)
Crie um arquivo `.env` em `backend/` com:

```
OPENAI_API_KEY=
OPENAI_MODEL=gpt-4o-mini
ELEVEN_API_KEY=
REPLICATE_API_TOKEN=
PEXELS_API_KEY=
# URL do Automatic1111/Stable Diffusion (se disponível)
SD_WEBUI_URL=http://localhost:7860
# Configs gerais
VIDEO_OUTPUT_DIR=./data/outputs
PROVIDER_PREFS=auto  # auto | openai | replicate | sdwebui | pexels | stub
```

Sem chaves, o sistema usa fallbacks (geração procedural de imagens, TTS via gTTS ou sintético simples) para permitir testes locais.

## Instalação

### Backend
```
cd backend
python -m venv .venv
source .venv/bin/activate
pip install -r requirements.txt
cp .env.example .env  # edite se necessário
uvicorn app.main:app --reload --host 0.0.0.0 --port 8000
```

### Frontend
```
cd frontend
npm install
npm run dev -- --host
```

Acesse a UI em `http://localhost:5173` (ou porta exibida). O frontend chama o backend em `http://localhost:8000` (configurável em `frontend/.env`).

## Uso
- Modo simples: informe um tema e selecione nicho, plataforma e duração. Clique em "Gerar".
- Modo lote: cole até 20 temas (um por linha) e clique em "Gerar em Lote".
- Acompanhe o progresso em "Tarefas"; ao concluir, faça download do vídeo e thumbnail ou agende.

## Provedores Suportados
- LLM: OpenAI (recomendado), stub local
- TTS: ElevenLabs (recomendado), gTTS fallback
- Imagens/Vídeos: Replicate (Stable Diffusion), SD WebUI, Pexels (stock), procedural (fallback)

## Observações
- Para melhor TTS, configure ElevenLabs. Para melhor qualidade visual, configure Replicate ou SD WebUI.
- O pipeline preza por unicidade: prompts com semente aleatória, variação de estilos, e títulos com teste de alternativas.

## Docker (opcional)
```
docker compose up --build
```
Backend expõe `:8000` e frontend `:5173`.

## Licença
Uso livre para estudo e prototipagem. Verifique licenças de provedores externos (OpenAI, ElevenLabs, Pexels, etc).