import { useEffect, useRef, useState } from 'react'
import type { Api } from './api'
import type { User } from './types'

interface Props {
  api: Api
  user: User
  onDeleted: () => void
  onClose: () => void
}

export default function DeleteDialog({ api, user, onDeleted, onClose }: Props) {
  const dialog = useRef<HTMLDialogElement>(null)
  const [deleting, setDeleting] = useState(false)
  const [error, setError] = useState('')

  useEffect(() => {
    if (!dialog.current!.open) dialog.current!.showModal()
  }, [])

  async function remove() {
    setDeleting(true)
    setError('')
    try {
      await api.remove(user.id)
      onDeleted()
    } catch (failure) {
      setError((failure as Error).message)
      setDeleting(false)
    }
  }

  // O dialog do navegador já prende o foco e fecha com Esc
  return (
    <dialog
      ref={dialog}
      aria-labelledby="delete-title"
      onCancel={(event) => deleting && event.preventDefault()}
      onClose={onClose}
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
  )
}
