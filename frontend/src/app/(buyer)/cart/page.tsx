'use client'

import Link from 'next/link'
import { useRouter } from 'next/navigation'
import { useCart } from '@/hooks/useCart'
import CartItem from '@/components/cart/CartItem'
import CartSummary from '@/components/cart/CartSummary'
import Spinner from '@/components/ui/Spinner'

export default function CartPage() {
  const { cart, isLoading, updateItem, removeItem } = useCart()
  const router = useRouter()

  if (isLoading) {
    return (
      <div className="flex min-h-[calc(100vh-8rem)] items-center justify-center">
        <Spinner />
      </div>
    )
  }

  if (!cart || cart.items.length === 0) {
    return (
      <div className="mx-auto max-w-3xl px-4 py-16 text-center">
        <p className="mb-6 text-lg text-gray-500">Seu carrinho está vazio.</p>
        <Link
          href="/"
          className="inline-block rounded-lg bg-brand-600 px-6 py-2.5 text-sm font-medium text-white hover:bg-brand-700"
        >
          Ver produtos
        </Link>
      </div>
    )
  }

  return (
    <div className="mx-auto max-w-5xl px-4 py-10">
      <h1 className="mb-8 text-2xl font-bold text-gray-900">Carrinho</h1>

      <div className="grid gap-8 lg:grid-cols-3">
        {/* Itens */}
        <div className="lg:col-span-2 rounded-xl border bg-white p-6 shadow-sm">
          {cart.items.map((item) => (
            <CartItem
              key={item.productId}
              item={item}
              onUpdate={(id, qty) => updateItem.mutate({ productId: id, quantity: qty })}
              onRemove={(id) => removeItem.mutate(id)}
            />
          ))}
        </div>

        {/* Resumo */}
        <CartSummary
          total={cart.total}
          onCheckout={() => router.push('/checkout')}
          loading={false}
        />
      </div>
    </div>
  )
}
