import type { FormEvent } from 'react'
import Page from './Page'

export default function UserSearch({ onOpen }: { onOpen: (id: number) => void }) {
  function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    onOpen(Number(new FormData(event.currentTarget).get('id')))
  }

  return (
    <Page title="Buscar por id">
      <form className="card" onSubmit={submit}>
        <label>
          Id do usuário
          <input name="id" type="number" min="1" step="1" required autoFocus />
        </label>
        <button type="submit">Buscar</button>
      </form>
    </Page>
  )
}
