'use client'

import { useEffect, useRef, useState } from 'react'
import Link from 'next/link'
import { ChevronDown, LogOut, Package, Search, ShoppingCart, User } from 'lucide-react'
import { useAuth } from '@/providers/AuthProvider'
import { useCart } from '@/hooks/useCart'
import { useRouter } from 'next/navigation'

export default function Header() {
  const { user, logout } = useAuth()
  const { cart }         = useCart()
  const router           = useRouter()
  const itemCount        = cart?.items.reduce((s, i) => s + i.quantity, 0) ?? 0

  const [dropdownOpen, setDropdownOpen] = useState(false)
  const dropdownRef = useRef<HTMLDivElement>(null)

  useEffect(() => {
    function onClickOutside(e: MouseEvent) {
      if (dropdownRef.current && !dropdownRef.current.contains(e.target as Node)) {
        setDropdownOpen(false)
      }
    }
    document.addEventListener('mousedown', onClickOutside)
    return () => document.removeEventListener('mousedown', onClickOutside)
  }, [])

  async function handleLogout() {
    setDropdownOpen(false)
    await logout()
    router.push('/')
  }

  return (
    <>
      {/* ── Faixa de anúncio ──────────────────────────────────────────────── */}
      <div className="bg-[#1A1A2E] px-4 py-2 text-center text-xs text-white">
        🚀 Template white-label de e-commerce — Adquira para o seu negócio{' '}
        <span className="mx-1 opacity-50">|</span>
        <a href="#" className="underline underline-offset-2 hover:text-blue-200">
          Saiba mais
        </a>
      </div>

      {/* ── Header principal + nav secundária (sticky) ────────────────────── */}
      <div className="sticky top-0 z-40 bg-white shadow-sm">

        {/* Header principal */}
        <header className="border-b border-gray-100">
          <div className="mx-auto flex h-16 max-w-7xl items-center gap-4 px-4">

            {/* Logo */}
            <Link
              href="/"
              className="flex shrink-0 items-center gap-2 text-xl font-extrabold text-brand-500"
            >
              <Package className="h-6 w-6" />
              <span className="hidden sm:block">E-Commerce</span>
            </Link>

            {/* Barra de busca */}
            <form action="/" method="GET" className="flex flex-1 items-center">
              <div className="flex w-full overflow-hidden rounded-lg border border-gray-300
                              focus-within:border-brand-500 focus-within:ring-1 focus-within:ring-brand-500">
                <input
                  name="search"
                  placeholder="Buscar produtos, marcas e muito mais…"
                  className="flex-1 min-w-0 px-4 py-2 text-sm text-gray-800 outline-none placeholder:text-gray-400"
                />
                <button
                  type="submit"
                  className="flex shrink-0 items-center gap-1.5 bg-brand-500 px-4 py-2
                             text-sm font-medium text-white transition-colors hover:bg-brand-600"
                >
                  <Search className="h-4 w-4" />
                  <span className="hidden sm:block">Buscar</span>
                </button>
              </div>
            </form>

            {/* Carrinho + usuário */}
            <div className="flex shrink-0 items-center gap-3">

              {/* Carrinho */}
              <Link href="/cart" className="relative p-1.5 text-gray-500 hover:text-brand-500">
                <ShoppingCart className="h-6 w-6" />
                {itemCount > 0 && (
                  <span className="absolute -right-1 -top-1 flex h-4 w-4 items-center justify-center
                                   rounded-full bg-brand-500 text-[10px] font-bold text-white">
                    {itemCount}
                  </span>
                )}
              </Link>

              {/* Usuário autenticado */}
              {user ? (
                <div className="relative" ref={dropdownRef}>
                  <button
                    onClick={() => setDropdownOpen(o => !o)}
                    className="flex items-center gap-1.5 rounded-lg px-2 py-1.5 text-sm
                               font-medium text-gray-700 hover:bg-gray-50"
                  >
                    <User className="h-5 w-5 text-brand-500" />
                    <span className="hidden md:block max-w-[120px] truncate">
                      {user.name ?? user.email.split('@')[0]}
                    </span>
                    <ChevronDown className={`h-4 w-4 text-gray-400 transition-transform duration-200
                                            ${dropdownOpen ? 'rotate-180' : ''}`} />
                  </button>

                  {dropdownOpen && (
                    <div className="absolute right-0 top-full mt-1.5 w-52 rounded-xl border border-gray-100
                                    bg-white py-1 shadow-lg ring-1 ring-black/5">
                      <div className="border-b border-gray-100 px-4 py-2.5">
                        <p className="text-xs text-gray-400">Conectado como</p>
                        <p className="truncate text-sm font-medium text-gray-800">{user.email}</p>
                      </div>

                      <Link
                        href="/profile"
                        onClick={() => setDropdownOpen(false)}
                        className="flex items-center gap-2.5 px-4 py-2.5 text-sm text-gray-700 hover:bg-gray-50"
                      >
                        <User className="h-4 w-4 text-gray-400" />
                        Minha conta
                      </Link>
                      <Link
                        href="/orders"
                        onClick={() => setDropdownOpen(false)}
                        className="flex items-center gap-2.5 px-4 py-2.5 text-sm text-gray-700 hover:bg-gray-50"
                      >
                        <Package className="h-4 w-4 text-gray-400" />
                        Meus pedidos
                      </Link>

                      <div className="my-1 border-t border-gray-100" />

                      <button
                        onClick={handleLogout}
                        className="flex w-full items-center gap-2.5 px-4 py-2.5 text-sm text-red-500 hover:bg-red-50"
                      >
                        <LogOut className="h-4 w-4" />
                        Sair
                      </button>
                    </div>
                  )}
                </div>
              ) : (
                /* Não autenticado */
                <div className="flex items-center gap-2">
                  <Link
                    href="/auth/login"
                    className="text-sm font-medium text-gray-700 hover:text-brand-500"
                  >
                    Entrar
                  </Link>
                  <Link
                    href="/auth/register"
                    className="rounded-lg bg-brand-500 px-3 py-1.5 text-sm font-medium
                               text-white transition-colors hover:bg-brand-600"
                  >
                    Criar conta
                  </Link>
                </div>
              )}
            </div>
          </div>
        </header>

        {/* Navegação secundária */}
        <nav className="border-b border-gray-100 bg-white">
          <div className="mx-auto flex max-w-7xl items-center gap-6 px-4 py-2">
            <Link href="/" className="text-sm font-medium text-gray-600 hover:text-brand-500">
              Categorias
            </Link>
            <Link href="/?ofertas=1" className="text-sm text-gray-500 hover:text-brand-500">
              Ofertas
            </Link>
            <Link href="/?sort=popular" className="text-sm text-gray-500 hover:text-brand-500">
              Mais vendidos
            </Link>
          </div>
        </nav>
      </div>
    </>
  )
}
