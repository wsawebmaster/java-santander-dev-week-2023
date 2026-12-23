const PATHS = {
  balance: 'M12 3a9 9 0 1 0 0 18 9 9 0 0 0 0-18ZM14.5 9c-.5-1-1.4-1.5-2.5-1.5-1.5 0-2.5.8-2.5 2 0 3 5 1.5 5 4.5 0 1.2-1 2-2.5 2-1.2 0-2.1-.5-2.5-1.5M12 6v12',
  pix: 'M12 3l3.5 3.5L12 10 8.5 6.5ZM12 14l3.5 3.5L12 21l-3.5-3.5ZM6.5 8.5L10 12l-3.5 3.5L3 12ZM17.5 8.5L21 12l-3.5 3.5L14 12Z',
  pay: 'M4 5v14M7 5v14M10 5v14M13 5v14M17 5v14M20 5v14',
  transfer: 'M4 8h15l-4-4M20 16H5l4 4',
  other: 'M5 5h5v5H5ZM14 5h5v5h-5ZM5 14h5v5H5ZM14 14h5v5h-5Z',
  news: 'M12 8a4 4 0 1 0 0 8 4 4 0 0 0 0-8ZM12 2v3M12 19v3M2 12h3M19 12h3M5 5l2 2M17 17l2 2M19 5l-2 2M7 17l-2 2',
}

export type IconName = keyof typeof PATHS

export default function Icon({ name }: { name: IconName }) {
  return (
    <svg className="icon" viewBox="0 0 24 24" aria-hidden="true">
      <path d={PATHS[name]} />
    </svg>
  )
}
