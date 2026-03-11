'use client'

import { useState } from 'react'
import { useRouter, useParams } from 'next/navigation'
import Link from 'next/link'
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query'
import api from '@/lib/api'
import type { ApiResponse, Product } from '@/types/api'
import ProductForm, { type ProductFormData } from '@/components/product/ProductForm'
import Button from '@/components/ui/Button'
import Badge from '@/components/ui/Badge'
import Spinner from '@/components/ui/Spinner'

export default function EditProductPage() {
  const { id }         = useParams<{ id: string }>()
  const router         = useRouter()
  const queryClient    = useQueryClient()
  const [stockDelta, setStockDelta] = useState('')

  const { data: product, isLoading } = useQuery<Product>({
    queryKey: ['product', id],
    queryFn: async () => {
      const { data } = await api.get<ApiResponse<Product>>(`/products/${id}`)
      return data.data
    },
  })

  const activateMutation = useMutation({
    mutationFn: () => api.put(`/products/${id}/activate`),
    onSuccess: () => queryClient.invalidateQueries({ queryKey: ['product', id] }),
  })

  const deactivateMutation = useMutation({
    mutationFn: () => api.put(`/products/${id}/deactivate`),
    onSuccess: () => queryClient.invalidateQueries({ queryKey: ['product', id] }),
  })

  const stockMutation = useMutation({
    mutationFn: (delta: number) => api.put(`/products/${id}/stock`, { delta }),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['product', id] })
      setStockDelta('')
    },
  })

  async function handleSubmit(data: ProductFormData) {
    await api.put(`/products/${id}`, {
      name:        data.name,
      description: data.description,
      price:       { amount: data.price, currency: 'BRL' },
      categoryId:  data.categoryId,
    })
    router.push('/products')
  }

  if (isLoading) {
    return (
      <div className="flex h-64 items-center justify-center">
        <Spinner size={10} />
      </div>
    )
  }

  if (!product) return null

  return (
    <div className="mx-auto max-w-2xl space-y-6">
      <div>
        <Link href="/products" className="text-sm text-brand-600 hover:underline">
          ← Voltar para produtos
        </Link>
      </div>

      {/* Edit form */}
      <div className="rounded-2xl border bg-white p-6 shadow-sm">
        <h2 className="mb-6 text-lg font-semibold text-gray-800">Editar produto</h2>
        <ProductForm
          defaultValues={{
            name:        product.name,
            description: product.description,
            price:       product.price.amount,
            categoryId:  product.categoryId ?? '',
          }}
          onSubmit={handleSubmit}
          submitLabel="Salvar alterações"
        />
      </div>

      {/* Stock management */}
      <div className="rounded-2xl border bg-white p-6 shadow-sm">
        <h2 className="mb-1 text-base font-semibold text-gray-800">Estoque</h2>
        <p className="mb-4 text-sm text-gray-500">
          Atual: <strong>{product.stockQuantity}</strong> unidades
        </p>
        <div className="flex items-center gap-3">
          <input
            type="number"
            value={stockDelta}
            onChange={(e) => setStockDelta(e.target.value)}
            placeholder="Ex: +10 ou -5"
            className="w-32 rounded-lg border border-gray-300 px-3 py-2 text-sm outline-none
                       focus:border-brand-500 focus:ring-1 focus:ring-brand-500"
          />
          <Button
            size="sm"
            disabled={!stockDelta || isNaN(Number(stockDelta))}
            loading={stockMutation.isPending}
            onClick={() => stockMutation.mutate(Number(stockDelta))}
          >
            Ajustar estoque
          </Button>
        </div>
        {stockMutation.isError && (
          <p className="mt-2 text-sm text-red-600">Erro ao ajustar estoque.</p>
        )}
      </div>

      {/* Activate / deactivate */}
      <div className="rounded-2xl border bg-white p-6 shadow-sm">
        <h2 className="mb-1 text-base font-semibold text-gray-800">Visibilidade</h2>
        <div className="flex items-center gap-4">
          <Badge variant={product.active ? 'green' : 'gray'}>
            {product.active ? 'Ativo' : 'Inativo'}
          </Badge>
          {product.active ? (
            <Button
              variant="secondary"
              size="sm"
              loading={deactivateMutation.isPending}
              onClick={() => deactivateMutation.mutate()}
            >
              Desativar produto
            </Button>
          ) : (
            <Button
              variant="primary"
              size="sm"
              loading={activateMutation.isPending}
              onClick={() => activateMutation.mutate()}
            >
              Ativar produto
            </Button>
          )}
        </div>
      </div>
    </div>
  )
}
