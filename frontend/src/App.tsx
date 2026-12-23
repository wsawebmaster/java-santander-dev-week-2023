import { useState } from 'react'
import type { Api } from './api'
import Dashboard from './Dashboard'
import Login from './Login'

export default function App() {
  const [api, setApi] = useState<Api | null>(null)

  if (!api) return <Login onLogin={setApi} />
  return <Dashboard api={api} onLogout={() => setApi(null)} />
}
