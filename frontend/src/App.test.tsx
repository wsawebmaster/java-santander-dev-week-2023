import { fireEvent, render, screen, within } from '@testing-library/react'
import { beforeEach, expect, test, vi } from 'vitest'
import App from './App'
import type { NewUser, User } from './types'

const ana: User = {
  id: 1,
  name: 'Ana',
  account: { id: 1, number: '0001-1', agency: '0001', balance: 1327.67, limit: 500 },
  card: { id: 1, number: 'xxxx 1111', limit: 1000 },
  features: [{ id: 7, icon: 'URL', description: 'Pix' }],
  news: [],
}

let users: User[]
let calls: { method: string; path: string; body?: NewUser; headers: Record<string, string> }[]
let fail: ((method: string) => Response | Error | undefined) | undefined

// Uma API de mentira, que confere o login e guarda os usuários na memória
beforeEach(() => {
  users = [structuredClone(ana)]
  calls = []
  fail = undefined
  vi.stubGlobal('fetch', vi.fn(async (path: string, init: RequestInit) => {
    const method = init.method!
    const headers = init.headers as Record<string, string>
    const body = init.body ? (JSON.parse(String(init.body)) as NewUser) : undefined
    calls.push({ method, path, body, headers })
    const failure = fail?.(method)
    if (failure instanceof Error) throw failure
    if (failure) return failure
    if (headers.Authorization !== `Basic ${btoa('dev:dev')}`) return new Response(null, { status: 401 })
    const id = Number(path.split('/')[3])
    if (method === 'GET' && !id) return Response.json(users)
    if (method === 'POST') {
      const created = { ...body!, id: 2 } as User
      users.push(created)
      return Response.json(created, { status: 201 })
    }
    const user = users.find((candidate) => candidate.id === id)
    if (!user) return new Response('Resource ID not found.', { status: 404 })
    if (method === 'DELETE') {
      users = users.filter((candidate) => candidate.id !== id)
      return new Response(null, { status: 204 })
    }
    if (method === 'PUT') Object.assign(user, body)
    return Response.json(user)
  }))
})

const type = (label: string, value: string) => fireEvent.change(screen.getByLabelText(label), { target: { value } })
const click = (name: string | RegExp) => fireEvent.click(screen.getByRole('button', { name }))

function submitLogin(password = 'dev') {
  render(<App />)
  type('Usuário', 'dev')
  type('Senha', password)
  click('Entrar')
}

async function login() {
  submitLogin()
  await screen.findByRole('heading', { name: 'Olá, dev' })
}

async function openAna() {
  await login()
  click(/Listar usuários/)
  fireEvent.click(await screen.findByRole('button', { name: 'Ana' }))
  await screen.findByRole('heading', { name: 'Ana' })
}

test('pede login antes de mostrar qualquer coisa', () => {
  render(<App />)

  expect(screen.getByRole('button', { name: 'Entrar' })).toBeInTheDocument()
  expect(screen.queryByText(/Listar usuários/)).not.toBeInTheDocument()
  expect(calls).toHaveLength(0)
})

test('recusa a senha errada', async () => {
  submitLogin('errada')

  expect(await screen.findByRole('alert')).toHaveTextContent('Usuário ou senha incorretos.')
  expect(calls[0].headers['X-Requested-With']).toBe('XMLHttpRequest')
  expect(screen.getByRole('button', { name: 'Entrar' })).toBeEnabled()
})

test.each([
  ['está desligada', new TypeError('Failed to fetch')],
  ['não é encontrada pelo proxy', new Response(null, { status: 502 })],
])('avisa quando a API %s', async (_, failure) => {
  fail = () => failure
  submitLogin()

  expect(await screen.findByRole('alert')).toHaveTextContent('Confira se ela está rodando')
})

test('não guarda o login no navegador e volta para a tela de login ao sair', async () => {
  await login()
  expect(localStorage).toHaveLength(0)
  expect(sessionStorage).toHaveLength(0)

  click('Sair')

  expect(screen.getByLabelText('Senha')).toHaveValue('')
})

test('lista os usuários', async () => {
  await login()
  click(/Listar usuários/)

  const row = (await screen.findByRole('rowheader', { name: 'Ana' })).closest('tr')!
  expect(within(row).getByText('0001-1')).toBeInTheDocument()
  expect(within(row).getByText(/R\$\s1\.327,67/)).toBeInTheDocument()
})

test('avisa quando não há usuários', async () => {
  users = []
  await login()
  click(/Listar usuários/)

  expect(await screen.findByText('Nenhum usuário cadastrado.')).toBeInTheDocument()
})

test('busca por id e avisa se o usuário não existir', async () => {
  await login()
  click(/Buscar por id/)
  type('Id do usuário', '99')
  click('Buscar')

  expect(await screen.findByRole('alert')).toHaveTextContent('Usuário não encontrado.')
})

test('cadastra um usuário e abre os detalhes dele', async () => {
  await login()
  click(/Cadastrar usuário/)
  type('Nome', ' Bia ')
  type('Número da conta', '0002-2')
  type('Número do cartão', 'xxxx 2222')
  type('Saldo (R$)', '10.5')
  fireEvent.click(screen.getAllByRole('button', { name: 'Adicionar' })[0])
  type('Funcionalidades: descrição 1', 'Pagar')
  fireEvent.click(screen.getAllByRole('button', { name: 'Adicionar' })[1])
  click('Salvar')

  expect(await screen.findByRole('heading', { name: 'Bia' })).toBeInTheDocument()
  expect(screen.getByText('Usuário cadastrado.')).toBeInTheDocument()
  // Campos vazios viram null e itens em branco não são enviados
  expect(calls.find((call) => call.method === 'POST')!.body).toEqual({
    name: 'Bia',
    account: { number: '0002-2', agency: null, balance: 10.5, limit: null },
    card: { number: 'xxxx 2222', limit: null },
    features: [{ icon: null, description: 'Pagar' }],
    news: [],
  })
})

test('mostra em português o erro da API e mantém o que foi digitado', async () => {
  await login()
  click(/Cadastrar usuário/)
  type('Nome', 'Bia')
  type('Número da conta', '0001-1')
  type('Número do cartão', 'xxxx 2222')
  fail = (method) => (method === 'POST' ? new Response('This Account number already exists.', { status: 422 }) : undefined)
  click('Salvar')

  expect(await screen.findByRole('alert')).toHaveTextContent('Já existe um usuário com esse número de conta.')
  expect(screen.getByLabelText('Nome')).toHaveValue('Bia')
})

test('edita sem perder os dados que não mudaram', async () => {
  await openAna()
  click('Editar')
  type('Nome', 'Ana Maria')
  click('Salvar')

  expect(await screen.findByRole('heading', { name: 'Ana Maria' })).toBeInTheDocument()
  expect(calls.find((call) => call.method === 'PUT')!.body).toEqual({
    name: 'Ana Maria',
    account: { number: '0001-1', agency: '0001', balance: 1327.67, limit: 500 },
    card: { number: 'xxxx 1111', limit: 1000 },
    features: [{ icon: 'URL', description: 'Pix' }],
    news: [],
  })
})

test('só exclui depois da confirmação na janela', async () => {
  await openAna()
  expect(screen.queryByRole('dialog')).not.toBeInTheDocument()
  click('Excluir')
  expect(screen.getByRole('dialog', { name: 'Excluir usuário?' })).toHaveTextContent('Ana')
  click('Cancelar')
  expect(screen.queryByRole('dialog')).not.toBeInTheDocument()
  expect(calls.some((call) => call.method === 'DELETE')).toBe(false)

  click('Excluir')
  click('Sim, excluir')

  expect(await screen.findByText('Usuário Ana excluído.')).toBeInTheDocument()
  expect(await screen.findByText('Nenhum usuário cadastrado.')).toBeInTheDocument()
})

test('mostra na janela o erro da exclusão', async () => {
  await openAna()
  click('Excluir')
  fail = (method) => (method === 'DELETE' ? new Response(null, { status: 502 }) : undefined)
  click('Sim, excluir')

  expect(await within(screen.getByRole('dialog')).findByRole('alert')).toHaveTextContent('Confira se ela está rodando')
  expect(screen.getByRole('button', { name: 'Sim, excluir' })).toBeEnabled()
})
