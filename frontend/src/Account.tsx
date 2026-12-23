import { useCallback } from 'react'
import type { Api } from './api'
import { money } from './format'
import Icon, { type IconName } from './Icon'
import News from './News'
import Page from './Page'
import { useLoad } from './useLoad'

interface Props {
  api: Api
  canEdit: boolean
  /** Sem id, mostra a primeira conta cadastrada */
  id: number | null
  onNotice: (message: string) => void
}

const ICONS: Record<string, IconName> = { pix: 'pix', pagar: 'pay', transferir: 'transfer' }

function iconFor(description: string | null) {
  return ICONS[description?.trim().toLowerCase() ?? ''] ?? 'other'
}

// Simula a tela inicial do aplicativo, como no Figma do projeto
export default function Account({ api, canEdit, id, onNotice }: Props) {
  const load = useCallback(
    () => (id === null ? api.list().then((users) => users[0] ?? null) : api.find(id)),
    [api, id],
  )
  const { state } = useLoad(load)
  const user = state.status === 'ready' ? state.data : null

  if (!user) {
    return (
      <div className="account">
        <Page title="Olá">
          <div className="card">
            {state.status === 'loading' && <p role="status">Carregando conta…</p>}
            {state.status === 'error' && <p role="alert" className="error">{state.error.message}</p>}
            {state.status === 'ready' && (
              <p>Nenhuma conta cadastrada.{canEdit && ' Clique em Administrar dados para criar a primeira.'}</p>
            )}
          </div>
        </Page>
      </div>
    )
  }

  const { account, card, features, news } = user
  const simulate = (name: string) => onNotice(`${name}: apenas ilustrativo nesta simulação.`)

  return (
    <div className="account">
      <Page title={`Olá, ${user.name}`} subtitle={`Ag ${account.agency ?? '—'}  Cc ${account.number}`}>
        <section className="card">
          <h2 className="with-icon"><Icon name="balance" /> Saldo disponível</h2>
          <p className="balance">{money(account.balance)}</p>
          <p>Saldo + Limite: {money((account.balance ?? 0) + (account.limit ?? 0))}</p>
          <button type="button" className="card-link" onClick={() => simulate('Extrato')}>Ver extrato</button>
        </section>

        {features.length > 0 && (
          <ul className="tiles" aria-label="Funcionalidades">
            {features.map(({ id: featureId, description }) => (
              <li key={featureId}>
                <button type="button" className="card" onClick={() => simulate(description ?? 'Função')}>
                  <Icon name={iconFor(description)} />
                  {description ?? '—'}
                </button>
              </li>
            ))}
          </ul>
        )}

        <section className="card bank-card">
          <h2>Cartão {card.number}</h2>
          <p>Limite: {money(card.limit)}</p>
        </section>

        {news.length > 0 && <News items={news} />}
      </Page>
    </div>
  )
}
