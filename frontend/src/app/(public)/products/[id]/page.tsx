import { notFound } from 'next/navigation'
import AddToCartButton from './AddToCartButton'
import type { Product, ApiResponse } from '@/types/api'
import { formatCurrency } from '@/lib/utils'

async function fetchProduct(id: string): Promise<Product | null> {
  const base = process.env.NEXT_PUBLIC_API_URL ?? 'http://localhost:8080'
  const res = await fetch(`${base}/products/${id}`, { next: { revalidate: 60 } })
  if (!res.ok) return null
  const json: ApiResponse<Product> = await res.json()
  return json.data
}

export default async function ProductPage({ params }: { params: { id: string } }) {
  const product = await fetchProduct(params.id)
  if (!product) notFound()

  return (
    <div className="mx-auto max-w-5xl px-4 py-12">
      <div className="grid gap-12 md:grid-cols-2">
        {/* Imagem */}
        <div className="aspect-square rounded-2xl bg-gray-100" />

        {/* Detalhes */}
        <div className="flex flex-col gap-6">
          <div>
            <h1 className="text-3xl font-bold text-gray-900">{product.name}</h1>
            <p className="mt-1 text-sm text-gray-500">SKU: {product.id.slice(0, 8).toUpperCase()}</p>
          </div>

          <p className="text-4xl font-extrabold text-brand-600">
            {formatCurrency(product.price.amount, product.price.currency)}
          </p>

          <p className="leading-relaxed text-gray-600">{product.description}</p>

          <div className="text-sm text-gray-500">
            {product.stockQuantity > 0 ? (
              <span className="text-green-600 font-medium">✓ Em estoque ({product.stockQuantity} unidades)</span>
            ) : (
              <span className="text-red-500 font-medium">✗ Sem estoque</span>
            )}
          </div>

          <AddToCartButton product={product} />
        </div>
      </div>
    </div>
  )
}
