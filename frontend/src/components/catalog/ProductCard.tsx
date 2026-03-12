import Link from 'next/link'
import { Package, ShoppingCart } from 'lucide-react'
import type { Product } from '@/types/api'
import { formatCurrency } from '@/lib/utils'

interface Props {
  product:      Product
  onAddToCart?: (productId: string) => void
}

export default function ProductCard({ product, onAddToCart }: Props) {
  const inStock = product.stockQuantity > 0

  return (
    <div className="group flex flex-col overflow-hidden rounded-xl border border-gray-100
                    bg-white shadow-sm transition-shadow duration-200 hover:shadow-md">

      {/* Imagem placeholder */}
      <div className="relative aspect-square overflow-hidden bg-gradient-to-br from-blue-50 to-brand-100
                      flex items-center justify-center">
        <Package className="h-16 w-16 text-brand-200 transition-transform duration-300 group-hover:scale-110" />
        {!inStock && (
          <div className="absolute inset-0 flex items-center justify-center bg-black/10">
            <span className="rounded bg-black/60 px-2 py-1 text-xs font-medium text-white">
              Sem estoque
            </span>
          </div>
        )}
      </div>

      {/* Conteúdo */}
      <div className="flex flex-1 flex-col p-4">
        <Link
          href={`/products/${product.id}`}
          className="mb-1 text-sm font-semibold leading-snug text-[#2D3748] line-clamp-2
                     hover:text-brand-500 transition-colors"
        >
          {product.name}
        </Link>

        <p className="mb-4 text-xs text-gray-400 line-clamp-1">{product.description}</p>

        <div className="mt-auto space-y-3">
          {/* Preço */}
          <div>
            <p className="text-xl font-bold text-brand-500">
              {formatCurrency(product.price.amount, product.price.currency)}
            </p>
            <p className="text-xs text-gray-400">
              {inStock
                ? `${product.stockQuantity} disponível${product.stockQuantity !== 1 ? 'is' : ''}`
                : 'Indisponível'}
            </p>
          </div>

          {/* Botão */}
          {onAddToCart && inStock ? (
            <button
              onClick={() => onAddToCart(product.id)}
              className="flex w-full items-center justify-center gap-2 rounded-lg bg-brand-500
                         py-2 text-sm font-medium text-white transition-colors hover:bg-brand-600"
            >
              <ShoppingCart className="h-4 w-4" />
              Adicionar ao carrinho
            </button>
          ) : (
            <button
              disabled
              className="w-full cursor-not-allowed rounded-lg bg-gray-100 py-2
                         text-sm font-medium text-gray-400"
            >
              Indisponível
            </button>
          )}
        </div>
      </div>
    </div>
  )
}
