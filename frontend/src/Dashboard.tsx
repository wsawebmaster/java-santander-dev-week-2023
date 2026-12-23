import { useEffect, useState } from 'react'
import Account from './Account'
import Admin from './Admin'
import type { Api } from './api'
import type { User } from './types'
import UserForm from './UserForm'

type View = { name: 'account' | 'admin' | 'new' } | { name: 'edit'; user: User }

const MESSAGE_TIME = 6000

export default function Dashboard({ api, onLogout }: { api: Api; onLogout: () => void }) {
  const [view, setView] = useState<View>({ name: 'account' })
  const [selectedId, setSelectedId] = useState<number | null>(null)
  const [message, setMessage] = useState('')

  useEffect(() => {
    if (!message) return
    const timer = setTimeout(() => setMessage(''), MESSAGE_TIME)
    return () => clearTimeout(timer)
  }, [message])

  function go(next: View, notice = '') {
    setView(next)
    setMessage(notice)
    window.scrollTo(0, 0)
  }

  return (
    <>
      <header>
        <div className="inner">
          <button type="button" onClick={onLogout}>Sair</button>
          <strong>Dev Week 2023</strong>
          {view.name === 'account'
            ? <button type="button" onClick={() => go({ name: 'admin' })}>Administrar dados</button>
            : <button type="button" onClick={() => go({ name: 'account' })}>Voltar à conta</button>}
        </div>
      </header>

      {view.name === 'account' && <Account api={api} id={selectedId} onNotice={setMessage} />}
      {view.name === 'admin' && (
        <Admin
          api={api}
          onSelect={(id) => {
            setSelectedId(id)
            go({ name: 'account' })
          }}
          onCreate={() => go({ name: 'new' })}
          onEdit={(user) => go({ name: 'edit', user })}
          onDeleted={(user) => {
            // Se era a conta em exibição, a tela inicial volta para a primeira cadastrada
            if (user.id === selectedId) setSelectedId(null)
            setMessage(`Usuário ${user.name} excluído.`)
          }}
        />
      )}
      {(view.name === 'new' || view.name === 'edit') && (
        <UserForm
          api={api}
          user={view.name === 'edit' ? view.user : undefined}
          onSaved={() => go({ name: 'admin' }, view.name === 'edit' ? 'Alterações salvas.' : 'Usuário cadastrado.')}
          onCancel={() => go({ name: 'admin' })}
        />
      )}

      {message && <p role="status" className="toast">{message}</p>}
    </>
  )
}
