import { Suspense } from 'react'
import ProductGrid from '@/components/catalog/ProductGrid'
import Spinner from '@/components/ui/Spinner'
import type { Product, Category, ApiResponse } from '@/types/api'

interface SearchParams {
  search?: string
  categoryId?: string
}

async function fetchProducts(params: SearchParams): Promise<Product[]> {
  const base = process.env.NEXT_PUBLIC_API_URL ?? 'http://localhost:8080'
  const qs = new URLSearchParams()
  if (params.search) qs.set('search', params.search)
  if (params.categoryId) qs.set('categoryId', params.categoryId)

  const res = await fetch(`${base}/products?${qs}`, { next: { revalidate: 60 } })
  if (!res.ok) return []
  const json: ApiResponse<Product[]> = await res.json()
  return json.data
}

async function fetchCategories(): Promise<Category[]> {
  const base = process.env.NEXT_PUBLIC_API_URL ?? 'http://localhost:8080'
  const res = await fetch(`${base}/categories`, { next: { revalidate: 300 } })
  if (!res.ok) return []
  const json: ApiResponse<Category[]> = await res.json()
  return json.data
}

export default async function HomePage({
  searchParams,
}: {
  searchParams: SearchParams
}) {
  const [products, categories] = await Promise.all([
    fetchProducts(searchParams),
    fetchCategories(),
  ])

  return (
    <div className="mx-auto max-w-7xl px-4 py-10">
      {/* ── Filtros ─────────────────────────────── */}
      <form method="GET" className="mb-8 flex flex-wrap gap-4">
        <input
          name="search"
          defaultValue={searchParams.search}
          placeholder="Buscar produtos…"
          className="flex-1 min-w-[200px] rounded-lg border border-gray-300 px-4 py-2 text-sm
                     focus:border-brand-500 focus:outline-none focus:ring-1 focus:ring-brand-500"
        />
        <select
          name="categoryId"
          defaultValue={searchParams.categoryId ?? ''}
          className="rounded-lg border border-gray-300 px-4 py-2 text-sm
                     focus:border-brand-500 focus:outline-none focus:ring-1 focus:ring-brand-500"
        >
          <option value="">Todas as categorias</option>
          {categories.map((c) => (
            <option key={c.id} value={c.id}>
              {c.name}
            </option>
          ))}
        </select>
        <button
          type="submit"
          className="rounded-lg bg-brand-600 px-5 py-2 text-sm font-medium text-white hover:bg-brand-700"
        >
          Buscar
        </button>
      </form>

      {/* ── Produtos ────────────────────────────── */}
      <Suspense fallback={<div className="flex justify-center py-20"><Spinner /></div>}>
        <ProductGrid products={products} />
      </Suspense>
    </div>
  )
}
