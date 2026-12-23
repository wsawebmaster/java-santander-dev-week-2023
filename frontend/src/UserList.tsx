import type { Api } from './api'
import { money } from './format'
import Page from './Page'
import { useLoad } from './useLoad'

interface Props {
  api: Api
  onOpen: (id: number) => void
}

export default function UserList({ api, onOpen }: Props) {
  const { state, reload } = useLoad(api.list)

  return (
    <Page title="Usuários" subtitle="Clique no nome para abrir">
      <div className="card">
        {state.status === 'loading' && <p role="status">Carregando usuários…</p>}
        {state.status === 'error' && <p role="alert" className="error">{state.error.message}</p>}
        {state.status === 'ready' && state.data.length === 0 && <p>Nenhum usuário cadastrado.</p>}
        {state.status === 'ready' && state.data.length > 0 && (
          <div className="table-wrapper">
            <table>
              <thead>
                <tr>
                  <th scope="col">Id</th>
                  <th scope="col">Nome</th>
                  <th scope="col">Agência</th>
                  <th scope="col">Conta</th>
                  <th scope="col">Cartão</th>
                  <th scope="col" className="number">Saldo</th>
                </tr>
              </thead>
              <tbody>
                {state.data.map((user) => (
                  <tr key={user.id}>
                    <td>{user.id}</td>
                    <th scope="row">
                      <button type="button" className="link" onClick={() => onOpen(user.id)}>{user.name}</button>
                    </th>
                    <td>{user.account.agency ?? '—'}</td>
                    <td>{user.account.number}</td>
                    <td>{user.card.number}</td>
                    <td className="number">{money(user.account.balance)}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
        <button type="button" className="card-link" onClick={reload} disabled={state.status === 'loading'}>
          Atualizar
        </button>
      </div>
    </Page>
  )
}
