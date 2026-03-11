'use client'

import { useEffect } from 'react'
import { useForm } from 'react-hook-form'
import { zodResolver } from '@hookform/resolvers/zod'
import { z } from 'zod'
import { useQuery } from '@tanstack/react-query'
import api from '@/lib/api'
import type { ApiResponse, Category } from '@/types/api'
import Input from '@/components/ui/Input'
import Button from '@/components/ui/Button'

const schema = z.object({
  name:        z.string().min(1, 'Obrigatório').max(200),
  description: z.string().optional().default(''),
  price:       z.coerce.number().positive('Deve ser positivo'),
  categoryId:  z.string().uuid('Selecione uma categoria'),
})

export type ProductFormData = z.infer<typeof schema>

interface ProductFormProps {
  defaultValues?: Partial<ProductFormData>
  onSubmit: (data: ProductFormData) => Promise<void>
  submitLabel: string
}

export default function ProductForm({ defaultValues, onSubmit, submitLabel }: ProductFormProps) {
  const {
    register,
    handleSubmit,
    reset,
    formState: { errors, isSubmitting },
  } = useForm<ProductFormData>({
    resolver: zodResolver(schema),
    defaultValues: { description: '', ...defaultValues },
  })

  useEffect(() => {
    if (defaultValues) reset({ description: '', ...defaultValues })
  }, [defaultValues, reset])

  const { data: categories } = useQuery<Category[]>({
    queryKey: ['categories'],
    queryFn: async () => {
      const { data } = await api.get<ApiResponse<Category[]>>('/categories')
      return data.data
    },
  })

  return (
    <form onSubmit={handleSubmit(onSubmit)} className="space-y-4">
      <Input
        id="name"
        label="Nome"
        placeholder="Nome do produto"
        error={errors.name?.message}
        {...register('name')}
      />
      <div className="flex flex-col gap-1">
        <label htmlFor="description" className="text-sm font-medium text-gray-700">
          Descrição
        </label>
        <textarea
          id="description"
          rows={4}
          className="rounded-lg border border-gray-300 px-3 py-2 text-sm outline-none transition
                     placeholder:text-gray-400 focus:border-brand-500 focus:ring-1 focus:ring-brand-500"
          placeholder="Descrição do produto"
          {...register('description')}
        />
      </div>
      <Input
        id="price"
        label="Preço (R$)"
        type="number"
        step="0.01"
        placeholder="0.00"
        error={errors.price?.message}
        {...register('price')}
      />
      <div className="flex flex-col gap-1">
        <label htmlFor="categoryId" className="text-sm font-medium text-gray-700">
          Categoria <span className="text-red-500">*</span>
        </label>
        <select
          id="categoryId"
          className={[
            'rounded-lg border px-3 py-2 text-sm outline-none focus:border-brand-500 focus:ring-1 focus:ring-brand-500',
            errors.categoryId ? 'border-red-400' : 'border-gray-300',
          ].join(' ')}
          {...register('categoryId')}
        >
          <option value="">Selecione uma categoria…</option>
          {categories?.map((c) => (
            <option key={c.id} value={c.id}>{c.name}</option>
          ))}
        </select>
        {errors.categoryId && (
          <p className="text-xs text-red-600">{errors.categoryId.message}</p>
        )}
      </div>
      <div className="pt-2">
        <Button type="submit" size="lg" loading={isSubmitting}>
          {submitLabel}
        </Button>
      </div>
    </form>
  )
}
