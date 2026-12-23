import { useState } from 'react'
import type { Api } from './api'
import Icon from './Icon'
import Page from './Page'
import type { User } from './types'
import UserDetails from './UserDetails'
import UserForm from './UserForm'
import UserList from './UserList'
import UserSearch from './UserSearch'

type View =
  | { name: 'menu' | 'list' | 'search' | 'new' }
  | { name: 'details'; id: number }
  | { name: 'edit'; user: User }

const OPTIONS = [
  { view: 'list', title: 'Listar usuários', text: 'Ver todos e abrir um deles para editar ou excluir' },
  { view: 'new', title: 'Cadastrar usuário', text: 'Criar um usuário com conta e cartão' },
  { view: 'search', title: 'Buscar por id', text: 'Abrir um usuário pelo número dele' },
] as const

export default function Dashboard({ api, onLogout }: { api: Api; onLogout: () => void }) {
  const [view, setView] = useState<View>({ name: 'menu' })
  const [message, setMessage] = useState('')

  function go(next: View, notice = '') {
    setView(next)
    setMessage(notice)
  }

  return (
    <>
      <header>
        <div className="inner">
          {view.name === 'menu'
            ? <strong>Dev Week 2023</strong>
            : <button type="button" onClick={() => go({ name: 'menu' })}>← Menu</button>}
          <button type="button" onClick={onLogout}>Sair</button>
        </div>
      </header>

      {view.name === 'menu' && (
        <Page title={`Olá, ${api.username}`} subtitle="O que você quer fazer?">
          <div className="menu">
            {OPTIONS.map((option) => (
              <button type="button" className="card" key={option.view} onClick={() => go({ name: option.view })}>
                <Icon name={option.view} />
                <strong>{option.title}</strong>
                <span>{option.text}</span>
              </button>
            ))}
          </div>
        </Page>
      )}
      {view.name === 'list' && <UserList api={api} onOpen={(id) => go({ name: 'details', id })} />}
      {view.name === 'search' && <UserSearch onOpen={(id) => go({ name: 'details', id })} />}
      {view.name === 'details' && (
        <UserDetails
          api={api}
          id={view.id}
          onEdit={(user) => go({ name: 'edit', user })}
          onDeleted={(name) => go({ name: 'list' }, `Usuário ${name} excluído.`)}
        />
      )}
      {view.name === 'new' && (
        <UserForm
          api={api}
          onSaved={(user) => go({ name: 'details', id: user.id }, 'Usuário cadastrado.')}
          onCancel={() => go({ name: 'menu' })}
        />
      )}
      {view.name === 'edit' && (
        <UserForm
          api={api}
          user={view.user}
          onSaved={(user) => go({ name: 'details', id: user.id }, 'Alterações salvas.')}
          onCancel={() => go({ name: 'details', id: view.user.id })}
        />
      )}

      {message && <p role="status" className="toast">{message}</p>}
    </>
  )
}
