'use client'

import type { Product } from '@/types/api'
import ProductCard from './ProductCard'
import { useCart } from '@/hooks/useCart'
import Spinner from '@/components/ui/Spinner'

interface Props {
  products: Product[]
}

export default function ProductGrid({ products }: Props) {
  const { addItem } = useCart()

  if (products.length === 0) {
    return (
      <div className="py-16 text-center text-gray-500">
        Nenhum produto encontrado.
      </div>
    )
  }

  return (
    <div className="grid grid-cols-1 gap-6 sm:grid-cols-2 md:grid-cols-3 lg:grid-cols-4">
      {products.map((p) => (
        <ProductCard
          key={p.id}
          product={p}
          onAddToCart={(id) => addItem.mutate({ productId: id, quantity: 1 })}
        />
      ))}
    </div>
  )
}
