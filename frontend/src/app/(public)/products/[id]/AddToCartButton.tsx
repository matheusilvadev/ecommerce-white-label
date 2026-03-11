'use client'

import { useState } from 'react'
import { ShoppingCart, Check } from 'lucide-react'
import { useCart } from '@/hooks/useCart'
import Button from '@/components/ui/Button'
import type { Product } from '@/types/api'

export default function AddToCartButton({ product }: { product: Product }) {
  const { addItem } = useCart()
  const [added, setAdded] = useState(false)

  async function handleAdd() {
    await addItem.mutateAsync({ productId: product.id, quantity: 1 })
    setAdded(true)
    setTimeout(() => setAdded(false), 2000)
  }

  if (product.stockQuantity === 0) {
    return (
      <Button variant="secondary" size="lg" disabled>
        Sem estoque
      </Button>
    )
  }

  return (
    <Button size="lg" onClick={handleAdd} loading={addItem.isPending}>
      {added ? (
        <>
          <Check className="h-5 w-5" /> Adicionado!
        </>
      ) : (
        <>
          <ShoppingCart className="h-5 w-5" /> Adicionar ao carrinho
        </>
      )}
    </Button>
  )
}
