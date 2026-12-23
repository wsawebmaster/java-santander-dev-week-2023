import { useState, type FormEvent } from 'react'
import { createApi, type Api } from './api'
import Page from './Page'

export default function Login({ onLogin }: { onLogin: (api: Api, canEdit: boolean) => void }) {
  const [error, setError] = useState('')
  const [sending, setSending] = useState(false)

  async function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    const form = new FormData(event.currentTarget)
    const api = createApi(String(form.get('username')), String(form.get('password')))
    setSending(true)
    setError('')
    try {
      // Se a API responder, a senha está certa
      const { canEdit } = await api.me()
      onLogin(api, canEdit)
    } catch (failure) {
      setError((failure as Error).message)
      setSending(false)
    }
  }

  return (
    <Page title="Dev Week 2023" subtitle="Projeto de estudo, sem vínculo com o banco">
      <form className="card narrow" onSubmit={submit}>
        <h2>Entrar</h2>
        <p className="muted">Use o usuário e a senha que você recebeu.</p>
        <label>
          Usuário
          <input name="username" autoComplete="username" required autoFocus />
        </label>
        <label>
          Senha
          <input name="password" type="password" autoComplete="current-password" required />
        </label>
        {error && <p role="alert" className="error">{error}</p>}
        <button type="submit" disabled={sending}>{sending ? 'Entrando…' : 'Entrar'}</button>
        {import.meta.env.DEV && (
          <p className="muted">No computador, use o usuário <code>dev</code> e a senha <code>dev</code>. Para só consultar, use <code>visitante</code> nos dois.</p>
        )}
      </form>
    </Page>
  )
}
