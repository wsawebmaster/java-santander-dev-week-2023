import { useState } from 'react'
import type { Api } from './api'
import DeleteDialog from './DeleteDialog'
import { money } from './format'
import Page from './Page'
import type { User } from './types'
import { useLoad } from './useLoad'

interface Props {
  api: Api
  /** O visitante só escolhe a conta. A API também recusa as alterações dele */
  canEdit: boolean
  onSelect: (id: number) => void
  onCreate: () => void
  onEdit: (user: User) => void
  onDeleted: (user: User) => void
}

export default function Admin({ api, canEdit, onSelect, onCreate, onEdit, onDeleted }: Props) {
  const { state, reload } = useLoad(api.list)
  const [search, setSearch] = useState('')
  const [deleting, setDeleting] = useState<User | null>(null)

  const term = search.trim().toLowerCase()
  const users = state.status === 'ready' ? state.data : []
  const found = users.filter((user) => String(user.id) === term || user.name.toLowerCase().includes(term))

  return (
    <Page title={canEdit ? 'Administrar dados' : 'Escolher conta'} subtitle="Escolha a conta que aparece na tela inicial">
      <div className="card toolbar">
        <label>
          Buscar por nome ou id
          <input type="search" value={search} onChange={(event) => setSearch(event.target.value)} />
        </label>
        {canEdit && <button type="button" onClick={onCreate}>Cadastrar usuário</button>}
      </div>

      {state.status === 'loading' && <p role="status">Carregando usuários…</p>}
      {state.status === 'error' && (
        <div className="card">
          <p role="alert" className="error">{state.error.message}</p>
          <button type="button" className="card-link" onClick={reload}>Tentar de novo</button>
        </div>
      )}
      {state.status === 'ready' && found.length === 0 && (
        <p>{users.length === 0 ? 'Nenhum usuário cadastrado.' : 'Nenhum usuário encontrado.'}</p>
      )}

      <ul className="users">
        {found.map((user) => (
          <li className="card" key={user.id} aria-label={user.name}>
            <div>
              <h2>{user.name}</h2>
              <p className="muted">Id {user.id} · Ag {user.account.agency ?? '—'} · Cc {user.account.number}</p>
              <p>Saldo: {money(user.account.balance)}</p>
            </div>
            <div className="actions">
              <button type="button" onClick={() => onSelect(user.id)}>Ver conta</button>
              {canEdit && (
                <>
                  <button type="button" className="secondary" onClick={() => onEdit(user)}>Editar</button>
                  <button type="button" className="secondary" onClick={() => setDeleting(user)}>Excluir</button>
                </>
              )}
            </div>
          </li>
        ))}
      </ul>

      {deleting && (
        <DeleteDialog
          api={api}
          user={deleting}
          onClose={() => setDeleting(null)}
          onDeleted={() => {
            setDeleting(null)
            onDeleted(deleting)
            reload()
          }}
        />
      )}
    </Page>
  )
}
