'use client'

import { useRouter } from 'next/navigation'
import Link from 'next/link'
import api from '@/lib/api'
import ProductForm, { type ProductFormData } from '@/components/product/ProductForm'

export default function NewProductPage() {
  const router = useRouter()

  async function handleSubmit(data: ProductFormData) {
    await api.post('/products', {
      name:        data.name,
      description: data.description,
      price:       { amount: data.price, currency: 'BRL' },
      categoryId:  data.categoryId,
    })
    router.push('/products')
  }

  return (
    <div className="mx-auto max-w-2xl">
      <div className="mb-6">
        <Link href="/products" className="text-sm text-brand-600 hover:underline">
          ← Voltar para produtos
        </Link>
      </div>
      <div className="rounded-2xl border bg-white p-6 shadow-sm">
        <h2 className="mb-6 text-lg font-semibold text-gray-800">Novo produto</h2>
        <ProductForm onSubmit={handleSubmit} submitLabel="Criar produto" />
      </div>
    </div>
  )
}
