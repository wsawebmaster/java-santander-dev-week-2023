import { useRef, useState } from 'react'
import Icon from './Icon'
import type { Item } from './types'

// Uma novidade por vez: arraste para o lado ou clique nas bolinhas
export default function News({ items }: { items: Item[] }) {
  const list = useRef<HTMLUListElement>(null)
  const [current, setCurrent] = useState(0)

  function show(index: number) {
    const element = list.current!
    element.scrollTo({ left: (index * element.scrollWidth) / items.length, behavior: 'smooth' })
  }

  return (
    <section aria-label="Novidades">
      <ul
        className="news"
        ref={list}
        onScroll={({ currentTarget }) =>
          setCurrent(Math.round((currentTarget.scrollLeft * items.length) / currentTarget.scrollWidth))}
      >
        {items.map((item) => (
          <li key={item.id}>
            <div className="card"><Icon name="news" /><p>{item.description ?? '—'}</p></div>
          </li>
        ))}
      </ul>
      {items.length > 1 && (
        <div className="dots">
          {items.map((item, index) => (
            <button
              type="button"
              key={item.id}
              aria-label={`Novidade ${index + 1}`}
              aria-current={index === current}
              onClick={() => show(index)}
            />
          ))}
        </div>
      )}
    </section>
  )
}
