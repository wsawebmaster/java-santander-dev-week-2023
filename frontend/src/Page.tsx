import type { ReactNode } from 'react'

interface Props {
  title: string
  subtitle?: string
  children: ReactNode
}

// Faixa vermelha com o título e, por cima dela, os cartões com o conteúdo
export default function Page({ title, subtitle, children }: Props) {
  return (
    <>
      <div className="band">
        <div className="inner">
          <h1>{title}</h1>
          {subtitle && <p>{subtitle}</p>}
        </div>
      </div>
      <main className="inner content">{children}</main>
    </>
  )
}
