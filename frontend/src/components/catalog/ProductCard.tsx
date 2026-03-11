import Link from 'next/link'
import { ShoppingCart } from 'lucide-react'
import type { Product } from '@/types/api'
import { formatCurrency } from '@/lib/utils'

interface Props {
  product: Product
  onAddToCart?: (productId: string) => void
}

export default function ProductCard({ product, onAddToCart }: Props) {
  return (
    <div className="group flex flex-col overflow-hidden rounded-xl border bg-white shadow-sm
                    transition hover:shadow-md">
      <div className="aspect-square bg-gray-100" />

      <div className="flex flex-1 flex-col gap-2 p-4">
        <Link href={`/products/${product.id}`} className="font-semibold text-gray-800
               line-clamp-2 hover:text-brand-600">
          {product.name}
        </Link>

        <p className="text-sm text-gray-500 line-clamp-2">{product.description}</p>

        <div className="mt-auto flex items-center justify-between pt-2">
          <span className="text-lg font-bold text-brand-600">
            {formatCurrency(product.price.amount, product.price.currency)}
          </span>

          {onAddToCart && product.stockQuantity > 0 ? (
            <button
              onClick={() => onAddToCart(product.id)}
              className="flex items-center gap-1 rounded-lg bg-brand-600 px-3 py-1.5
                         text-sm text-white hover:bg-brand-700"
            >
              <ShoppingCart className="h-4 w-4" />
              Adicionar
            </button>
          ) : (
            <span className="text-xs text-red-500">Sem estoque</span>
          )}
        </div>
      </div>
    </div>
  )
}
