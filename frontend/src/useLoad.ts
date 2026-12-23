import { useEffect, useState } from 'react'

type State<T> =
  | { status: 'loading' }
  | { status: 'error'; error: Error }
  | { status: 'ready'; data: T }

// Busca dados ao abrir a tela. O load precisa vir de um useCallback, para não buscar sem parar
export function useLoad<T>(load: () => Promise<T>) {
  const [state, setState] = useState<State<T>>({ status: 'loading' })
  const [attempt, setAttempt] = useState(0)

  useEffect(() => {
    let active = true
    load().then(
      (data) => active && setState({ status: 'ready', data }),
      (error: Error) => active && setState({ status: 'error', error }),
    )
    // Ignora a resposta se a tela já foi trocada
    return () => {
      active = false
    }
  }, [load, attempt])

  function reload() {
    setState({ status: 'loading' })
    setAttempt((current) => current + 1)
  }

  return { state, reload }
}
