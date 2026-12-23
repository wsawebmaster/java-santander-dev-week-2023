import { fireEvent, render, screen, waitFor, within } from '@testing-library/react'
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
let canEdit: boolean
let calls: { method: string; path: string; body?: NewUser; headers: Record<string, string> }[]
let fail: ((method: string) => Response | Error | undefined) | undefined

// Uma API de mentira, que confere o login e guarda os usuários na memória
beforeEach(() => {
  users = [structuredClone(ana)]
  calls = []
  canEdit = true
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
    if (path === '/me') return Response.json({ canEdit })
    const id = Number(path.split('/')[2])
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
  await screen.findByRole('heading', { name: /^Olá/ })
}

async function openAdmin() {
  await login()
  click('Administrar dados')
  await waitFor(() => expect(screen.queryByText('Carregando usuários…')).not.toBeInTheDocument())
}

const inUser = (name: string) => within(screen.getByRole('listitem', { name }))
const clickIn = (user: string, name: string) => fireEvent.click(inUser(user).getByRole('button', { name }))

test('pede login antes de mostrar qualquer coisa', () => {
  render(<App />)

  expect(screen.getByRole('button', { name: 'Entrar' })).toBeInTheDocument()
  expect(screen.queryByText('Administrar dados')).not.toBeInTheDocument()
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

test('depois do login, mostra a primeira conta cadastrada', async () => {
  await login()

  expect(await screen.findByRole('heading', { name: 'Olá, Ana' })).toBeInTheDocument()
  expect(screen.getByText(/Ag 0001\s+Cc 0001-1/)).toBeInTheDocument()
  expect(screen.getByText(/^R\$\s1\.327,67$/)).toBeInTheDocument()
  expect(screen.getByText(/Saldo \+ Limite: R\$\s1\.827,67/)).toBeInTheDocument()
  expect(screen.getByRole('heading', { name: 'Cartão xxxx 1111' })).toBeInTheDocument()
  click('Pix')
  expect(screen.getByRole('status')).toHaveTextContent('Pix: apenas ilustrativo')
})

test('troca os dados da tela pela conta escolhida', async () => {
  users.push({ ...structuredClone(ana), id: 5, name: 'Caio', account: { ...ana.account, number: '0005-5', balance: 20 } })
  await openAdmin()
  clickIn('Caio', 'Ver conta')

  expect(await screen.findByRole('heading', { name: 'Olá, Caio' })).toBeInTheDocument()
  expect(screen.getByText(/Cc 0005-5/)).toBeInTheDocument()
  expect(screen.getByText(/^R\$\s20,00$/)).toBeInTheDocument()

  // A escolha continua valendo ao ir e voltar
  click('Administrar dados')
  click('Voltar à conta')
  expect(await screen.findByRole('heading', { name: 'Olá, Caio' })).toBeInTheDocument()
})

test('volta para a primeira conta se a escolhida for excluída', async () => {
  users.push({ ...structuredClone(ana), id: 5, name: 'Caio' })
  await openAdmin()
  clickIn('Caio', 'Ver conta')
  await screen.findByRole('heading', { name: 'Olá, Caio' })
  click('Administrar dados')
  await screen.findByRole('listitem', { name: 'Caio' })
  clickIn('Caio', 'Excluir')
  click('Sim, excluir')
  await screen.findByText('Usuário Caio excluído.')
  click('Voltar à conta')

  expect(await screen.findByRole('heading', { name: 'Olá, Ana' })).toBeInTheDocument()
})

test('avisa quando não há contas', async () => {
  users = []
  await login()

  expect(await screen.findByText(/Nenhuma conta cadastrada/)).toBeInTheDocument()
})

test('o visitante escolhe a conta, mas não vê as opções de alterar', async () => {
  canEdit = false
  users.push({ ...structuredClone(ana), id: 5, name: 'Caio' })
  await login()
  expect(screen.queryByText('Administrar dados')).not.toBeInTheDocument()
  click('Escolher conta')
  await screen.findByRole('listitem', { name: 'Caio' })
  for (const name of ['Cadastrar usuário', 'Editar', 'Excluir']) {
    expect(screen.queryByRole('button', { name })).not.toBeInTheDocument()
  }
  clickIn('Caio', 'Ver conta')

  expect(await screen.findByRole('heading', { name: 'Olá, Caio' })).toBeInTheDocument()
})

test('busca por nome ou id', async () => {
  users.push({ ...structuredClone(ana), id: 5, name: 'Caio' })
  await openAdmin()
  type('Buscar por nome ou id', '5')
  expect(screen.getByRole('listitem', { name: 'Caio' })).toBeInTheDocument()
  expect(screen.queryByRole('listitem', { name: 'Ana' })).not.toBeInTheDocument()
  type('Buscar por nome ou id', 'an')
  expect(screen.getByRole('listitem', { name: 'Ana' })).toBeInTheDocument()
  type('Buscar por nome ou id', '99')
  expect(screen.getByText('Nenhum usuário encontrado.')).toBeInTheDocument()
})

test('cadastra um usuário e abre a conta dele', async () => {
  await openAdmin()
  click('Cadastrar usuário')
  type('Nome', ' Bia ')
  type('Número da conta', '0002-2')
  type('Número do cartão', 'xxxx 2222')
  type('Saldo (R$)', '10.5')
  fireEvent.click(screen.getAllByRole('button', { name: 'Adicionar' })[0])
  type('Funcionalidades: descrição 1', 'Pagar')
  fireEvent.click(screen.getAllByRole('button', { name: 'Adicionar' })[1])
  click('Salvar')

  expect(await screen.findByRole('heading', { name: 'Olá, Bia' })).toBeInTheDocument()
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
  await openAdmin()
  click('Cadastrar usuário')
  type('Nome', 'Bia')
  type('Número da conta', '0001-1')
  type('Número do cartão', 'xxxx 2222')
  fail = (method) => (method === 'POST' ? new Response('This Account number already exists.', { status: 422 }) : undefined)
  click('Salvar')

  expect(await screen.findByRole('alert')).toHaveTextContent('Já existe um usuário com esse número de conta.')
  expect(screen.getByLabelText('Nome')).toHaveValue('Bia')
})

test('edita sem perder os dados que não mudaram', async () => {
  await openAdmin()
  clickIn('Ana', 'Editar')
  type('Nome', 'Ana Maria')
  click('Salvar')

  expect(await screen.findByRole('heading', { name: 'Olá, Ana Maria' })).toBeInTheDocument()
  expect(calls.find((call) => call.method === 'PUT')!.body).toEqual({
    name: 'Ana Maria',
    account: { number: '0001-1', agency: '0001', balance: 1327.67, limit: 500 },
    card: { number: 'xxxx 1111', limit: 1000 },
    features: [{ icon: 'URL', description: 'Pix' }],
    news: [],
  })
})

test('depois de editar outra conta, mostra os dados novos dela', async () => {
  users.push({ ...structuredClone(ana), id: 5, name: 'Caio' })
  await openAdmin()
  clickIn('Caio', 'Editar')
  type('Saldo (R$)', '99')
  click('Salvar')

  expect(await screen.findByRole('heading', { name: 'Olá, Caio' })).toBeInTheDocument()
  expect(screen.getByText(/^R\$\s99,00$/)).toBeInTheDocument()
})

test('só exclui depois da confirmação na janela', async () => {
  await openAdmin()
  expect(screen.queryByRole('dialog')).not.toBeInTheDocument()
  clickIn('Ana', 'Excluir')
  expect(screen.getByRole('dialog', { name: 'Excluir usuário?' })).toHaveTextContent('Ana')
  click('Cancelar')
  expect(screen.queryByRole('dialog')).not.toBeInTheDocument()
  expect(calls.some((call) => call.method === 'DELETE')).toBe(false)

  clickIn('Ana', 'Excluir')
  click('Sim, excluir')

  expect(await screen.findByText('Usuário Ana excluído.')).toBeInTheDocument()
  expect(await screen.findByText('Nenhum usuário cadastrado.')).toBeInTheDocument()
})

test('mostra na janela o erro da exclusão', async () => {
  await openAdmin()
  clickIn('Ana', 'Excluir')
  fail = (method) => (method === 'DELETE' ? new Response(null, { status: 502 }) : undefined)
  click('Sim, excluir')

  expect(await within(screen.getByRole('dialog')).findByRole('alert')).toHaveTextContent('Confira se ela está rodando')
  expect(screen.getByRole('button', { name: 'Sim, excluir' })).toBeEnabled()
})
