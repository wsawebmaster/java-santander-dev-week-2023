import type { NewUser, User } from './types'

const API_DOWN = 'Não foi possível falar com a API. Confira se ela está rodando.'

const MESSAGES: Record<string, string> = {
  'This Account number already exists.': 'Já existe um usuário com esse número de conta.',
  'This Card number already exists.': 'Já existe um usuário com esse número de cartão.',
  'Name is required.': 'Preencha o nome.',
  'Account number is required.': 'Preencha o número da conta.',
  'Card number is required.': 'Preencha o número do cartão.',
  'Invalid or repeated data.': 'Algum valor é longo demais, grande demais ou repetido.',
}

export class ApiError extends Error {
  readonly status: number

  constructor(message: string, status = 0) {
    super(message)
    this.status = status
  }
}

async function toError(response: Response) {
  const { status } = response
  if (status === 401) return new ApiError('Usuário ou senha incorretos.', status)
  if (status === 403) return new ApiError('Este acesso é só para consulta.', status)
  if (status === 404) return new ApiError('Usuário não encontrado.', status)
  if (status >= 502 && status <= 504) return new ApiError(API_DOWN, status)
  const text = await response.text()
  return new ApiError(MESSAGES[text] ?? `A API respondeu com o erro ${status}.`, status)
}

function basicAuth(username: string, password: string) {
  const bytes = new TextEncoder().encode(`${username}:${password}`)
  return `Basic ${btoa(String.fromCharCode(...bytes))}`
}

// O login fica só na memória da página: ao recarregar, é preciso entrar de novo
export function createApi(username: string, password: string) {
  const authorization = basicAuth(username, password)

  async function request(path: string, method = 'GET', body?: NewUser) {
    let response: Response
    try {
      response = await fetch(path, {
        method,
        headers: {
          Authorization: authorization,
          // Evita que o navegador abra a janela de login dele quando a senha está errada
          'X-Requested-With': 'XMLHttpRequest',
          ...(body && { 'Content-Type': 'application/json' }),
        },
        body: body && JSON.stringify(body),
      })
    } catch {
      throw new ApiError(API_DOWN)
    }
    if (!response.ok) throw await toError(response)
    return response
  }

  return {
    me: async (): Promise<{ canEdit: boolean }> => (await request('/me')).json(),
    list: async (): Promise<User[]> => (await request('/users')).json(),
    find: async (id: number): Promise<User> => (await request(`/users/${id}`)).json(),
    create: async (user: NewUser): Promise<User> => (await request('/users', 'POST', user)).json(),
    update: async (id: number, user: NewUser): Promise<User> => (await request(`/users/${id}`, 'PUT', user)).json(),
    remove: async (id: number): Promise<void> => {
      await request(`/users/${id}`, 'DELETE')
    },
  }
}

export type Api = ReturnType<typeof createApi>
