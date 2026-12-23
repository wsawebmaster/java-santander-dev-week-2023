import { useState } from 'react'
import type { Api } from './api'
import Dashboard from './Dashboard'
import Login from './Login'

export default function App() {
  const [session, setSession] = useState<{ api: Api; canEdit: boolean } | null>(null)

  if (!session) return <Login onLogin={(api, canEdit) => setSession({ api, canEdit })} />
  return <Dashboard {...session} onLogout={() => setSession(null)} />
}
