'use client'

import { useQuery } from '@tanstack/react-query'
import { useParams } from 'next/navigation'
import Link from 'next/link'
import api from '@/lib/api'
import type { Order, ApiResponse } from '@/types/api'
import { formatCurrency, formatDate } from '@/lib/utils'
import Spinner from '@/components/ui/Spinner'

const STATUS_LABEL: Record<string, string> = {
  PENDING:    'Pendente',
  PAID:       'Pago',
  PROCESSING: 'Em processamento',
  SHIPPED:    'Enviado',
  DELIVERED:  'Entregue',
  CANCELLED:  'Cancelado',
}

export default function OrderDetailPage() {
  const { id } = useParams<{ id: string }>()

  const { data: order, isLoading } = useQuery<Order>({
    queryKey: ['order', id],
    queryFn: async () => {
      const { data } = await api.get<ApiResponse<Order>>(`/orders/${id}`)
      return data.data
    },
  })

  if (isLoading) {
    return (
      <div className="flex min-h-[calc(100vh-8rem)] items-center justify-center">
        <Spinner />
      </div>
    )
  }

  if (!order) return null

  return (
    <div className="mx-auto max-w-3xl px-4 py-10">
      <div className="mb-6 flex items-center justify-between">
        <div>
          <p className="font-mono text-sm text-gray-400">
            Pedido #{order.id.slice(0, 8).toUpperCase()}
          </p>
          <h1 className="text-2xl font-bold text-gray-900">
            {STATUS_LABEL[order.status] ?? order.status}
          </h1>
          <p className="text-sm text-gray-500">{formatDate(order.createdAt)}</p>
        </div>
        <Link href="/orders" className="text-sm text-brand-600 hover:underline">
          ← Meus pedidos
        </Link>
      </div>

      {/* Itens */}
      <div className="mb-6 rounded-2xl border bg-white p-6 shadow-sm">
        <h2 className="mb-4 text-lg font-semibold text-gray-800">Itens do pedido</h2>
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

      {/* Endereço */}
      <div className="rounded-2xl border bg-white p-6 shadow-sm">
        <h2 className="mb-3 text-lg font-semibold text-gray-800">Endereço de entrega</h2>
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
