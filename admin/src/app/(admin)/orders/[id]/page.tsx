'use client'

import { useState } from 'react'
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query'
import { useParams } from 'next/navigation'
import Link from 'next/link'
import api from '@/lib/api'
import type { ApiResponse, Order, OrderStatus } from '@/types/api'
import { formatCurrency, formatDate } from '@/lib/utils'
import Badge from '@/components/ui/Badge'
import Button from '@/components/ui/Button'
import Spinner from '@/components/ui/Spinner'

const STATUS_LABEL: Record<string, string> = {
  PENDING:    'Pendente',
  PAID:       'Pago',
  PROCESSING: 'Em processamento',
  SHIPPED:    'Enviado',
  DELIVERED:  'Entregue',
  CANCELLED:  'Cancelado',
}

const STATUS_VARIANT: Record<string, 'yellow' | 'blue' | 'purple' | 'indigo' | 'green' | 'red' | 'gray'> = {
  PENDING:    'yellow',
  PAID:       'blue',
  PROCESSING: 'purple',
  SHIPPED:    'indigo',
  DELIVERED:  'green',
  CANCELLED:  'red',
}

// Valid transitions for each status
const NEXT_STATUSES: Record<OrderStatus, OrderStatus[]> = {
  PENDING:    ['PROCESSING', 'CANCELLED'],
  PAID:       ['PROCESSING', 'CANCELLED'],
  PROCESSING: ['SHIPPED', 'CANCELLED'],
  SHIPPED:    ['DELIVERED'],
  DELIVERED:  [],
  CANCELLED:  [],
}

export default function OrderDetailPage() {
  const { id }       = useParams<{ id: string }>()
  const queryClient  = useQueryClient()
  const [newStatus, setNewStatus] = useState<OrderStatus | ''>('')

  const { data: order, isLoading } = useQuery<Order>({
    queryKey: ['admin-order', id],
    queryFn: async () => {
      const { data } = await api.get<ApiResponse<Order>>(`/orders/${id}`)
      return data.data
    },
  })

  const updateStatus = useMutation({
    mutationFn: (status: OrderStatus) =>
      api.put(`/orders/${id}/status`, { status }),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['admin-order', id] })
      queryClient.invalidateQueries({ queryKey: ['admin-orders'] })
      setNewStatus('')
    },
  })

  if (isLoading) {
    return (
      <div className="flex h-64 items-center justify-center">
        <Spinner size={10} />
      </div>
    )
  }

  if (!order) return null

  const nextOptions = NEXT_STATUSES[order.status] ?? []

  return (
    <div className="mx-auto max-w-3xl space-y-6">
      {/* Header */}
      <div className="flex items-start justify-between">
        <div>
          <p className="font-mono text-sm text-gray-400">
            Pedido #{order.id.slice(0, 8).toUpperCase()}
          </p>
          <p className="text-sm text-gray-500">{formatDate(order.createdAt)}</p>
          <div className="mt-2">
            <Badge variant={STATUS_VARIANT[order.status] ?? 'gray'}>
              {STATUS_LABEL[order.status] ?? order.status}
            </Badge>
          </div>
        </div>
        <Link href="/orders" className="text-sm text-brand-600 hover:underline">
          ← Pedidos
        </Link>
      </div>

      {/* Change status */}
      {nextOptions.length > 0 && (
        <div className="rounded-2xl border bg-white p-6 shadow-sm">
          <h2 className="mb-4 text-base font-semibold text-gray-800">Atualizar status</h2>
          <div className="flex items-center gap-3">
            <select
              className="flex-1 rounded-lg border border-gray-300 px-3 py-2 text-sm outline-none
                         focus:border-brand-500 focus:ring-1 focus:ring-brand-500"
              value={newStatus}
              onChange={(e) => setNewStatus(e.target.value as OrderStatus)}
            >
              <option value="">Selecione o novo status…</option>
              {nextOptions.map((s) => (
                <option key={s} value={s}>{STATUS_LABEL[s]}</option>
              ))}
            </select>
            <Button
              disabled={!newStatus}
              loading={updateStatus.isPending}
              onClick={() => newStatus && updateStatus.mutate(newStatus as OrderStatus)}
            >
              Confirmar
            </Button>
          </div>
          {updateStatus.isError && (
            <p className="mt-2 text-sm text-red-600">Erro ao atualizar status.</p>
          )}
        </div>
      )}

      {/* Items */}
      <div className="rounded-2xl border bg-white p-6 shadow-sm">
        <h2 className="mb-4 text-base font-semibold text-gray-800">Itens</h2>
        <div className="divide-y">
          {order.items.map((item) => (
            <div key={item.productId} className="flex justify-between py-3">
              <div>
                <p className="font-medium text-gray-800">{item.productName}</p>
                <p className="text-sm text-gray-500">
                  {formatCurrency(item.unitPrice)} × {item.quantity}
                </p>
              </div>
              <p className="font-semibold text-gray-900">{formatCurrency(item.subtotal)}</p>
            </div>
          ))}
        </div>
        <div className="mt-4 flex justify-between border-t pt-4 text-base font-bold">
          <span>Total</span>
          <span className="text-brand-600">{formatCurrency(order.total)}</span>
        </div>
      </div>

      {/* Shipping address */}
      <div className="rounded-2xl border bg-white p-6 shadow-sm">
        <h2 className="mb-3 text-base font-semibold text-gray-800">Endereço de entrega</h2>
        <address className="not-italic text-sm text-gray-600 leading-6">
          {order.shippingAddress.street}, {order.shippingAddress.number}
          {order.shippingAddress.complement && ` — ${order.shippingAddress.complement}`}
          <br />
          {order.shippingAddress.city} — {order.shippingAddress.state}
          <br />
          CEP {order.shippingAddress.zipCode} · {order.shippingAddress.country}
        </address>
      </div>
    </div>
  )
}
