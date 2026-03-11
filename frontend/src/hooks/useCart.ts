'use client'

import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import api from '@/lib/api'
import type { Cart } from '@/types/api'

export function useCart() {
  const qc = useQueryClient()

  const { data: cart, isLoading } = useQuery<Cart>({
    queryKey: ['cart'],
    queryFn: async () => {
      const { data } = await api.get<{ data: Cart }>('/cart')
      return data.data
    },
    retry: false,
  })

  const addItem = useMutation({
    mutationFn: (vars: { productId: string; quantity: number }) =>
      api.post('/cart/items', vars),
    onSuccess: () => qc.invalidateQueries({ queryKey: ['cart'] }),
  })

  const updateItem = useMutation({
    mutationFn: (vars: { productId: string; quantity: number }) =>
      api.put(`/cart/items/${vars.productId}`, { quantity: vars.quantity }),
    onSuccess: () => qc.invalidateQueries({ queryKey: ['cart'] }),
  })

  const removeItem = useMutation({
    mutationFn: (productId: string) => api.delete(`/cart/items/${productId}`),
    onSuccess: () => qc.invalidateQueries({ queryKey: ['cart'] }),
  })

  const clearCart = useMutation({
    mutationFn: () => api.delete('/cart'),
    onSuccess: () => qc.invalidateQueries({ queryKey: ['cart'] }),
  })

  return { cart, isLoading, addItem, updateItem, removeItem, clearCart }
}
