'use client'

import Link from 'next/link'
import { ShoppingCart, User, LogOut } from 'lucide-react'
import { useAuth } from '@/providers/AuthProvider'
import { useCart } from '@/hooks/useCart'
import { useRouter } from 'next/navigation'

export default function Header() {
  const { user, logout } = useAuth()
  const { cart }         = useCart()
  const router           = useRouter()
  const itemCount        = cart?.items.reduce((s, i) => s + i.quantity, 0) ?? 0

  async function handleLogout() {
    await logout()
    router.push('/')
  }

  return (
    <header className="sticky top-0 z-40 border-b bg-white shadow-sm">
      <div className="mx-auto flex h-16 max-w-7xl items-center justify-between px-4">
        <Link href="/" className="text-xl font-bold text-brand-600">
          E-Commerce
        </Link>

        <nav className="flex items-center gap-4">
          <Link href="/cart" className="relative p-2 text-gray-600 hover:text-brand-600">
            <ShoppingCart className="h-5 w-5" />
            {itemCount > 0 && (
              <span className="absolute -right-1 -top-1 flex h-4 w-4 items-center justify-center
                               rounded-full bg-brand-600 text-[10px] font-bold text-white">
                {itemCount}
              </span>
            )}
          </Link>

          {user ? (
            <div className="flex items-center gap-3">
              <Link href="/profile" className="flex items-center gap-1 text-sm text-gray-600 hover:text-brand-600">
                <User className="h-4 w-4" />
                {user.name ?? user.email.split('@')[0]}
              </Link>
              <button onClick={handleLogout} className="text-gray-400 hover:text-red-500">
                <LogOut className="h-4 w-4" />
              </button>
            </div>
          ) : (
            <Link
              href="/auth/login"
              className="rounded-lg bg-brand-600 px-4 py-1.5 text-sm font-medium text-white hover:bg-brand-700"
            >
              Entrar
            </Link>
          )}
        </nav>
      </div>
    </header>
  )
}
