import { useCallback, useRef, useState } from 'react'
import type { Api } from './api'
import { money } from './format'
import Icon from './Icon'
import Page from './Page'
import type { Item, User } from './types'
import { useLoad } from './useLoad'

interface Props {
  api: Api
  id: number
  onEdit: (user: User) => void
  onDeleted: (name: string) => void
}

function Items({ title, items, className }: { title: string; items: Item[]; className: string }) {
  if (items.length === 0) return null
  return (
    <section>
      <h2>{title}</h2>
      <ul className={className}>
        {items.map((item) => <li className="card" key={item.id}>{item.description ?? '—'}</li>)}
      </ul>
    </section>
  )
}

export default function UserDetails({ api, id, onEdit, onDeleted }: Props) {
  const load = useCallback(() => api.find(id), [api, id])
  const { state } = useLoad(load)
  const dialog = useRef<HTMLDialogElement>(null)
  const [deleting, setDeleting] = useState(false)
  const [error, setError] = useState('')

  if (state.status !== 'ready') {
    return (
      <Page title="Usuário">
        <div className="card">
          {state.status === 'loading' && <p role="status">Carregando usuário…</p>}
          {state.status === 'error' && <p role="alert" className="error">{state.error.message}</p>}
        </div>
      </Page>
    )
  }
  const user = state.data
  const { account } = user

  async function remove() {
    setDeleting(true)
    setError('')
    try {
      await api.remove(id)
      onDeleted(user.name)
    } catch (failure) {
      setError((failure as Error).message)
      setDeleting(false)
    }
  }

  return (
    <Page title={user.name} subtitle={`Ag ${account.agency ?? '—'}  Cc ${account.number}`}>
      <section className="card">
        <h2 className="with-icon"><Icon name="balance" /> Saldo disponível</h2>
        <p className="balance">{money(account.balance)}</p>
        <p>Saldo + Limite: {money((account.balance ?? 0) + (account.limit ?? 0))}</p>
        <p className="card-footer">Limite da conta: {money(account.limit)} · Id {user.id}</p>
      </section>
      <Items title="Funcionalidades" items={user.features} className="tiles" />
      <section className="card bank-card">
        <h2>Cartão</h2>
        <p>{user.card.number}</p>
        <p>Limite: {money(user.card.limit)}</p>
      </section>
      <Items title="Novidades" items={user.news} className="news" />

      <div className="actions">
        <button type="button" onClick={() => onEdit(user)}>Editar</button>
        <button type="button" className="secondary" onClick={() => dialog.current?.showModal()}>Excluir</button>
      </div>

      {/* O dialog do navegador já prende o foco e fecha com Esc */}
      <dialog
        ref={dialog}
        aria-labelledby="delete-title"
        onCancel={(event) => deleting && event.preventDefault()}
        onClose={() => setError('')}
      >
        <h2 id="delete-title">Excluir usuário?</h2>
        <p><strong>{user.name}</strong> será excluído com a conta, o cartão e os demais dados. Isso não pode ser desfeito.</p>
        {error && <p role="alert" className="error">{error}</p>}
        <div className="actions">
          <button type="button" className="secondary" onClick={() => dialog.current?.close()} disabled={deleting}>
            Cancelar
          </button>
          <button type="button" onClick={remove} disabled={deleting}>{deleting ? 'Excluindo…' : 'Sim, excluir'}</button>
        </div>
      </dialog>
    </Page>
  )
}
