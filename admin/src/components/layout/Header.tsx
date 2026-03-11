'use client'

import { usePathname } from 'next/navigation'

const titles: Record<string, string> = {
  '/dashboard': 'Dashboard',
  '/products':  'Produtos',
  '/orders':    'Pedidos',
  '/users':     'Usuários',
  '/reports':   'Relatórios',
}

function getTitle(pathname: string): string {
  for (const [key, label] of Object.entries(titles)) {
    if (pathname === key || pathname.startsWith(key + '/')) return label
  }
  return 'Admin'
}

export default function Header() {
  const pathname = usePathname()

  return (
    <header className="flex h-16 items-center border-b bg-white px-6">
      <h1 className="text-lg font-semibold text-gray-800">{getTitle(pathname)}</h1>
    </header>
  )
}
