import { useState, type FormEvent } from 'react'
import type { Api } from './api'
import Page from './Page'
import type { NewItem, NewUser, User } from './types'

interface Props {
  api: Api
  user?: User // Sem usuário, o formulário cadastra. Com usuário, altera
  onSaved: (user: User) => void
  onCancel: () => void
}

function ItemFields({ title, items, onChange }: {
  title: string
  items: NewItem[]
  onChange: (items: NewItem[]) => void
}) {
  return (
    <fieldset>
      <legend>{title}</legend>
      {items.map((item, index) => (
        <div className="item" key={index}>
          <input
            aria-label={`${title}: descrição ${index + 1}`}
            value={item.description ?? ''}
            maxLength={255}
            onChange={(event) =>
              onChange(items.map((old, i) => (i === index ? { ...old, description: event.target.value } : old)))}
          />
          <button type="button" className="secondary" onClick={() => onChange(items.filter((_, i) => i !== index))}>
            Remover
          </button>
        </div>
      ))}
      <button type="button" className="secondary" onClick={() => onChange([...items, { icon: null, description: '' }])}>
        Adicionar
      </button>
    </fieldset>
  )
}

// A API recria os itens a cada alteração, então o id antigo não é enviado
function withoutId({ icon, description }: NewItem): NewItem {
  return { icon, description }
}

export default function UserForm({ api, user, onSaved, onCancel }: Props) {
  const [features, setFeatures] = useState<NewItem[]>(user?.features.map(withoutId) ?? [])
  const [news, setNews] = useState<NewItem[]>(user?.news.map(withoutId) ?? [])
  const [error, setError] = useState('')
  const [saving, setSaving] = useState(false)

  async function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    const form = new FormData(event.currentTarget)
    const text = (name: string) => String(form.get(name)).trim()
    const amount = (name: string) => (text(name) === '' ? null : Number(text(name)))
    const filled = (items: NewItem[]) => items.filter((item) => item.description?.trim() || item.icon)
    const data: NewUser = {
      name: text('name'),
      account: {
        number: text('accountNumber'),
        agency: text('agency') || null,
        balance: amount('balance'),
        limit: amount('accountLimit'),
      },
      card: { number: text('cardNumber'), limit: amount('cardLimit') },
      features: filled(features),
      news: filled(news),
    }
    setSaving(true)
    setError('')
    try {
      onSaved(user ? await api.update(user.id, data) : await api.create(data))
    } catch (failure) {
      setError((failure as Error).message)
      setSaving(false)
    }
  }

  return (
    <Page title={user ? `Editar ${user.name}` : 'Cadastrar usuário'}>
      <form className="card" onSubmit={submit}>
        <label>Nome<input name="name" required maxLength={255} defaultValue={user?.name} autoFocus /></label>
        <div className="columns">
          <label>
            Agência
            <input name="agency" maxLength={255} defaultValue={user?.account.agency ?? ''} />
          </label>
          <label>
            Número da conta
            <input name="accountNumber" required maxLength={255} defaultValue={user?.account.number} />
          </label>
          <label>
            Saldo (R$)
            <input name="balance" type="number" step="0.01" defaultValue={user?.account.balance ?? ''} />
          </label>
          <label>
            Limite da conta (R$)
            <input name="accountLimit" type="number" step="0.01" defaultValue={user?.account.limit ?? ''} />
          </label>
          <label>
            Número do cartão
            <input name="cardNumber" required maxLength={255} defaultValue={user?.card.number} />
          </label>
          <label>
            Limite do cartão (R$)
            <input name="cardLimit" type="number" step="0.01" defaultValue={user?.card.limit ?? ''} />
          </label>
        </div>
        <ItemFields title="Funcionalidades" items={features} onChange={setFeatures} />
        <ItemFields title="Novidades" items={news} onChange={setNews} />
        {error && <p role="alert" className="error">{error}</p>}
        <div className="actions">
          <button type="submit" disabled={saving}>{saving ? 'Salvando…' : 'Salvar'}</button>
          <button type="button" className="secondary" onClick={onCancel} disabled={saving}>Cancelar</button>
        </div>
      </form>
    </Page>
  )
}
