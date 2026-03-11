'use client'

import { useQuery } from '@tanstack/react-query'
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

const STATUS_COLOR: Record<string, string> = {
  PENDING:    'bg-yellow-100 text-yellow-700',
  PAID:       'bg-blue-100 text-blue-700',
  PROCESSING: 'bg-purple-100 text-purple-700',
  SHIPPED:    'bg-indigo-100 text-indigo-700',
  DELIVERED:  'bg-green-100 text-green-700',
  CANCELLED:  'bg-red-100 text-red-600',
}

export default function OrdersPage() {
  const { data: orders, isLoading } = useQuery<Order[]>({
    queryKey: ['orders'],
    queryFn: async () => {
      const { data } = await api.get<ApiResponse<Order[]>>('/orders')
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

  return (
    <div className="mx-auto max-w-3xl px-4 py-10">
      <h1 className="mb-8 text-2xl font-bold text-gray-900">Meus pedidos</h1>

      {!orders || orders.length === 0 ? (
        <div className="py-16 text-center text-gray-500">
          Nenhum pedido encontrado.
          <Link href="/" className="ml-1 text-brand-600 hover:underline">
            Ir às compras.
          </Link>
        </div>
      ) : (
        <div className="flex flex-col gap-4">
          {orders.map((order) => (
            <Link
              key={order.id}
              href={`/orders/${order.id}`}
              className="flex items-center justify-between rounded-xl border bg-white px-6 py-4
                         shadow-sm transition hover:shadow-md"
            >
              <div>
                <p className="text-sm font-mono text-gray-400">#{order.id.slice(0, 8).toUpperCase()}</p>
                <p className="font-medium text-gray-800">{order.items.length} produto(s)</p>
                <p className="text-sm text-gray-500">{formatDate(order.createdAt)}</p>
              </div>
              <div className="text-right">
                <p className="font-bold text-gray-900">{formatCurrency(order.total)}</p>
                <span className={`mt-1 inline-block rounded-full px-2.5 py-0.5 text-xs font-medium
                                   ${STATUS_COLOR[order.status] ?? 'bg-gray-100 text-gray-600'}`}>
                  {STATUS_LABEL[order.status] ?? order.status}
                </span>
              </div>
            </Link>
          ))}
        </div>
      )}
    </div>
  )
}
