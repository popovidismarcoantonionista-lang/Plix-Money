import { useEffect, useMemo, useState } from 'react'
import axios from 'axios'

type Niche = 'psicologia'|'curiosidades'|'misterios'|'crimes_reais'|'filosofia'|'religiao'|'reflexoes'|'conspiracoes'

type Platform = 'shorts'|'tiktok'|'instagram_reel'|'long_form'

type GenerateRequest = {
  theme: string
  niche: Niche
  platform: Platform
  duration_seconds: number
  language: string
  voice_style: string
}

type JobResult = {
  video_url: string
  thumbnail_url: string
  title: string
  description: string
  tags: string[]
  srt_url: string
}

type JobStatus = {
  job_id: string
  status: 'queued'|'running'|'completed'|'failed'|'scheduled'
  progress: number
  message: string
  request: GenerateRequest
  result?: JobResult
}

function App() {
  const [theme, setTheme] = useState('O enigma do silêncio nas grandes cidades')
  const [niche, setNiche] = useState<Niche>('misterios')
  const [platform, setPlatform] = useState<Platform>('shorts')
  const [duration, setDuration] = useState(60)
  const [language, setLanguage] = useState('pt-BR')
  const [voiceStyle, setVoiceStyle] = useState('dark_cinematic')
  const [batchText, setBatchText] = useState('')
  const [jobs, setJobs] = useState<JobStatus[]>([])

  const canSubmit = theme.trim().length >= 3

  async function submitOne() {
    const payload: GenerateRequest = { theme, niche, platform, duration_seconds: duration, language, voice_style: voiceStyle }
    const { data } = await axios.post<JobStatus>('/api/generate', payload)
    setJobs(j => [data, ...j])
  }

  async function submitBatch() {
    const themes = batchText.split('\n').map(s => s.trim()).filter(Boolean).slice(0, 20)
    if (themes.length === 0) return
    const { data } = await axios.post<JobStatus[]>('/api/batch_generate', { themes, niche, platform, duration_seconds: duration, language, voice_style: voiceStyle })
    setJobs(j => [...data, ...j])
  }

  useEffect(() => {
    const iv = setInterval(async () => {
      if (jobs.length === 0) return
      const updated = await Promise.all(jobs.map(async (job) => {
        if (job.status === 'completed' || job.status === 'failed') return job
        const { data } = await axios.get<JobStatus>(`/api/jobs/${job.job_id}`)
        return data
      }))
      setJobs(updated)
    }, 1500)
    return () => clearInterval(iv)
  }, [jobs])

  return (
    <div className="max-w-6xl mx-auto p-4 space-y-6">
      <header className="flex items-center justify-between">
        <h1 className="text-2xl font-bold">Dark Viral Video Factory</h1>
        <a className="button" href="https://github.com/" target="_blank" rel="noreferrer">Docs</a>
      </header>

      <div className="grid md:grid-cols-2 gap-4">
        <div className="card space-y-3">
          <h2 className="font-semibold">Gerar único</h2>
          <input className="input" placeholder="Tema" value={theme} onChange={e => setTheme(e.target.value)} />
          <div className="grid grid-cols-2 gap-2">
            <select className="input" value={niche} onChange={e => setNiche(e.target.value as Niche)}>
              {['psicologia','curiosidades','misterios','crimes_reais','filosofia','religiao','reflexoes','conspiracoes'].map(n => <option key={n} value={n}>{n}</option>)}
            </select>
            <select className="input" value={platform} onChange={e => setPlatform(e.target.value as Platform)}>
              {['shorts','tiktok','instagram_reel','long_form'].map(p => <option key={p} value={p}>{p}</option>)}
            </select>
          </div>
          <div className="grid grid-cols-3 gap-2">
            <input className="input" type="number" min={20} max={600} value={duration} onChange={e => setDuration(parseInt(e.target.value||'60'))} />
            <select className="input" value={language} onChange={e => setLanguage(e.target.value)}>
              <option value="pt-BR">pt-BR</option>
              <option value="en">en</option>
            </select>
            <select className="input" value={voiceStyle} onChange={e => setVoiceStyle(e.target.value)}>
              <option value="dark_cinematic">dark_cinematic</option>
              <option value="whisper">whisper</option>
              <option value="narrator">narrator</option>
            </select>
          </div>
          <button className="button" disabled={!canSubmit} onClick={submitOne}>Gerar</button>
        </div>

        <div className="card space-y-3">
          <h2 className="font-semibold">Produção em lote (máx. 20 temas)</h2>
          <textarea className="input h-40" placeholder={'Um tema por linha'} value={batchText} onChange={e => setBatchText(e.target.value)} />
          <button className="button" onClick={submitBatch}>Gerar em Lote</button>
        </div>
      </div>

      <div className="space-y-3">
        <h2 className="font-semibold">Tarefas</h2>
        <div className="grid md:grid-cols-2 gap-4">
          {jobs.map(job => (
            <div className="card" key={job.job_id}>
              <div className="flex items-center justify-between">
                <div className="text-sm text-gray-400">{job.job_id.slice(0,8)}</div>
                <div className="text-sm">{job.status} · {job.progress}%</div>
              </div>
              <div className="mt-2 text-lg font-semibold">{job.result?.title || job.request.theme}</div>
              <div className="h-2 bg-gray-800 rounded mt-2">
                <div className="h-full bg-accent rounded" style={{width: `${job.progress}%`}}></div>
              </div>
              {job.status === 'completed' && job.result && (
                <div className="mt-3 space-y-2">
                  <img className="w-full rounded" src={job.result.thumbnail_url} alt="thumb" />
                  <video className="w-full rounded" src={job.result.video_url} controls preload="metadata" />
                  <div className="text-sm text-gray-400 line-clamp-3">{job.result.description}</div>
                  <div className="flex flex-wrap gap-2 text-xs">
                    {job.result.tags.map(t => <span key={t} className="px-2 py-1 bg-gray-800 rounded">#{t}</span>)}
                  </div>
                  <div className="flex gap-2">
                    <a className="button" href={job.result.video_url} download>Baixar Vídeo</a>
                    <a className="button" href={job.result.srt_url} download>Baixar SRT</a>
                  </div>
                </div>
              )}
              {job.status === 'failed' && (
                <div className="text-red-400 mt-2">{job.message}</div>
              )}
            </div>
          ))}
        </div>
      </div>
    </div>
  )
}

export default App