import { Suspense } from 'react'
import Link from 'next/link'
import { CreditCard, RotateCcw, Shield, Truck } from 'lucide-react'
import ProductGrid from '@/components/catalog/ProductGrid'
import Spinner from '@/components/ui/Spinner'
import type { ApiResponse, Category, Product } from '@/types/api'

interface SearchParams {
  search?:     string
  categoryId?: string
}

async function fetchProducts(params: SearchParams): Promise<Product[]> {
  const base = process.env.NEXT_PUBLIC_API_URL ?? 'http://localhost:8080'
  const qs   = new URLSearchParams()
  if (params.search)     qs.set('search',     params.search)
  if (params.categoryId) qs.set('categoryId', params.categoryId)
  const res = await fetch(`${base}/products?${qs}`, { next: { revalidate: 60 } })
  if (!res.ok) return []
  const json: ApiResponse<Product[]> = await res.json()
  return json.data
}

async function fetchCategories(): Promise<Category[]> {
  const base = process.env.NEXT_PUBLIC_API_URL ?? 'http://localhost:8080'
  const res  = await fetch(`${base}/categories`, { next: { revalidate: 300 } })
  if (!res.ok) return []
  const json: ApiResponse<Category[]> = await res.json()
  return json.data
}

const FEATURES = [
  {
    Icon: Truck,
    title: 'Frete grátis',
    desc:  'Em compras acima de R$ 99 para todo o Brasil',
  },
  {
    Icon: CreditCard,
    title: 'Parcele sem juros',
    desc:  'Em até 12x no cartão de crédito',
  },
  {
    Icon: Shield,
    title: 'Compra protegida',
    desc:  'Seus dados e pagamentos sempre seguros',
  },
  {
    Icon: RotateCcw,
    title: 'Devolução fácil',
    desc:  'Até 7 dias para troca ou devolução',
  },
]

export default async function HomePage({
  searchParams,
}: {
  searchParams: SearchParams
}) {
  const [products, categories] = await Promise.all([
    fetchProducts(searchParams),
    fetchCategories(),
  ])

  const activeCategory = searchParams.categoryId

  return (
    <div className="bg-[#F8F9FA]">

      {/* ── Hero ──────────────────────────────────────────────────────────── */}
      <section
        className="relative overflow-hidden px-4 pb-24 pt-16 text-center text-white"
        style={{ background: 'linear-gradient(135deg, #4A90D9 0%, #6BA8E5 100%)' }}
      >
        {/* Decoração de fundo */}
        <div className="pointer-events-none absolute inset-0 overflow-hidden">
          <div className="absolute -left-24 -top-24 h-72 w-72 rounded-full bg-white/10" />
          <div className="absolute -bottom-16 -right-16 h-64 w-64 rounded-full bg-white/10" />
        </div>

        <div className="relative mx-auto max-w-2xl">
          <p className="mb-2 text-sm font-medium uppercase tracking-widest text-blue-100">
            Bem-vindo à nossa loja
          </p>
          <h1 className="mb-4 text-4xl font-extrabold leading-tight sm:text-5xl">
            Encontre tudo o que<br className="hidden sm:block" /> você precisa
          </h1>
          <p className="mb-8 text-lg text-blue-100">
            Produtos de qualidade com os melhores preços e entrega rápida para todo o Brasil.
          </p>
          <Link
            href="#produtos"
            className="inline-block rounded-xl bg-white px-8 py-3 text-base font-semibold
                       text-brand-600 shadow-lg transition-transform hover:-translate-y-0.5 hover:shadow-xl"
          >
            Ver ofertas
          </Link>
        </div>
      </section>

      {/* ── Cards de benefícios (flutua sobre o hero) ─────────────────────── */}
      <section className="mx-auto max-w-7xl px-4">
        <div className="-mt-10 grid grid-cols-1 gap-4 sm:grid-cols-2 lg:grid-cols-4">
          {FEATURES.map(({ Icon, title, desc }) => (
            <div
              key={title}
              className="flex flex-col items-center gap-3 rounded-2xl bg-white p-6
                         text-center shadow-md transition-shadow hover:shadow-lg"
            >
              <div className="flex h-14 w-14 items-center justify-center rounded-full bg-brand-50">
                <Icon className="h-7 w-7 text-brand-500" />
              </div>
              <h3 className="font-semibold text-[#2D3748]">{title}</h3>
              <p className="text-xs leading-relaxed text-gray-400">{desc}</p>
            </div>
          ))}
        </div>
      </section>

      {/* ── Filtro por categoria (pills) ──────────────────────────────────── */}
      {categories.length > 0 && (
        <section className="mx-auto max-w-7xl px-4 pt-12">
          <div className="flex flex-wrap gap-2">
            <Link
              href="/"
              className={`rounded-full px-4 py-1.5 text-sm font-medium transition-colors
                ${!activeCategory
                  ? 'bg-brand-500 text-white shadow-sm'
                  : 'bg-white text-gray-600 shadow-sm hover:bg-brand-50 hover:text-brand-600'}`}
            >
              Todos
            </Link>
            {categories.map((c) => (
              <Link
                key={c.id}
                href={`/?categoryId=${c.id}`}
                className={`rounded-full px-4 py-1.5 text-sm font-medium transition-colors
                  ${activeCategory === c.id
                    ? 'bg-brand-500 text-white shadow-sm'
                    : 'bg-white text-gray-600 shadow-sm hover:bg-brand-50 hover:text-brand-600'}`}
              >
                {c.name}
              </Link>
            ))}
          </div>
        </section>
      )}

      {/* ── Grid de produtos ──────────────────────────────────────────────── */}
      <section id="produtos" className="mx-auto max-w-7xl px-4 pb-20 pt-8">
        <div className="mb-6 flex items-center justify-between">
          <h2 className="text-xl font-bold text-[#2D3748]">
            {searchParams.search
              ? `Resultados para "${searchParams.search}"`
              : 'Produtos em destaque'}
          </h2>
          {products.length > 0 && (
            <span className="text-sm text-gray-400">
              {products.length} produto{products.length !== 1 ? 's' : ''}
            </span>
          )}
        </div>

        <Suspense
          fallback={
            <div className="flex justify-center py-20">
              <Spinner />
            </div>
          }
        >
          <ProductGrid products={products} />
        </Suspense>
      </section>

    </div>
  )
}
