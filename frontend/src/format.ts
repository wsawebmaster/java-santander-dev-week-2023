const currency = new Intl.NumberFormat('pt-BR', { style: 'currency', currency: 'BRL' })

export function money(value: number | null) {
  return value === null ? '—' : currency.format(value)
}
