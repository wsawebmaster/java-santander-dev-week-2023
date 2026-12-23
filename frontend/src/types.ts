// Mesmo formato das respostas da API
export interface Item {
  id: number
  icon: string | null
  description: string | null
}

export interface User {
  id: number
  name: string
  account: {
    id: number
    number: string
    agency: string | null
    balance: number | null
    limit: number | null
  }
  card: {
    id: number
    number: string
    limit: number | null
  }
  features: Item[]
  news: Item[]
}

// O que é enviado no cadastro e na alteração: os ids são definidos pela API
export type NewItem = Omit<Item, 'id'>

export interface NewUser {
  name: string
  account: Omit<User['account'], 'id'>
  card: Omit<User['card'], 'id'>
  features: NewItem[]
  news: NewItem[]
}
