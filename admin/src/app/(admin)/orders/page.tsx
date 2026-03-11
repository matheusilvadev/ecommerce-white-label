'use client'

import { useState } from 'react'
import { useQuery } from '@tanstack/react-query'
import Link from 'next/link'
import api from '@/lib/api'
import type { PageResponse, Order, OrderStatus } from '@/types/api'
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

const ALL_STATUSES: OrderStatus[] = ['PENDING', 'PAID', 'PROCESSING', 'SHIPPED', 'DELIVERED', 'CANCELLED']

export default function OrdersPage() {
  const [page, setPage]           = useState(0)
  const [status, setStatus]       = useState<OrderStatus | ''>('')

  const { data, isLoading } = useQuery<PageResponse<Order>['data']>({
    queryKey: ['admin-orders', page, status],
    queryFn: async () => {
      const params: Record<string, unknown> = { page, size: 20 }
      if (status) params.status = status
      const { data } = await api.get<PageResponse<Order>>('/orders/all', { params })
      return data.data
    },
  })

  if (isLoading) {
    return (
      <div className="flex h-64 items-center justify-center">
        <Spinner size={10} />
      </div>
    )
  }

  const orders = data?.content ?? []

  return (
    <>
      {/* Filter */}
      <div className="mb-6 flex items-center gap-3 flex-wrap">
        <span className="text-sm text-gray-500">Filtrar por status:</span>
        <button
          onClick={() => { setStatus(''); setPage(0) }}
          className={[
            'rounded-full px-3 py-1 text-xs font-medium transition',
            status === '' ? 'bg-brand-600 text-white' : 'bg-gray-100 text-gray-600 hover:bg-gray-200',
          ].join(' ')}
        >
          Todos
        </button>
        {ALL_STATUSES.map((s) => (
          <button
            key={s}
            onClick={() => { setStatus(s); setPage(0) }}
            className={[
              'rounded-full px-3 py-1 text-xs font-medium transition',
              status === s ? 'bg-brand-600 text-white' : 'bg-gray-100 text-gray-600 hover:bg-gray-200',
            ].join(' ')}
          >
            {STATUS_LABEL[s]}
          </button>
        ))}
      </div>

      <div className="overflow-hidden rounded-2xl border bg-white shadow-sm">
        <table className="w-full text-sm">
          <thead className="border-b bg-gray-50 text-left text-xs font-semibold uppercase tracking-wide text-gray-500">
            <tr>
              <th className="px-6 py-3">Pedido</th>
              <th className="px-6 py-3">Data</th>
              <th className="px-6 py-3">Itens</th>
              <th className="px-6 py-3">Total</th>
              <th className="px-6 py-3">Status</th>
              <th className="px-6 py-3" />
            </tr>
          </thead>
          <tbody className="divide-y">
            {orders.length === 0 && (
              <tr>
                <td colSpan={6} className="px-6 py-8 text-center text-gray-500">
                  Nenhum pedido encontrado.
                </td>
              </tr>
            )}
            {orders.map((o) => (
              <tr key={o.id} className="hover:bg-gray-50">
                <td className="px-6 py-4 font-mono text-xs text-gray-500">
                  #{o.id.slice(0, 8).toUpperCase()}
                </td>
                <td className="px-6 py-4 text-gray-600">{formatDate(o.createdAt)}</td>
                <td className="px-6 py-4 text-gray-600">{o.items.length}</td>
                <td className="px-6 py-4 font-semibold text-gray-900">{formatCurrency(o.total)}</td>
                <td className="px-6 py-4">
                  <Badge variant={STATUS_VARIANT[o.status] ?? 'gray'}>
                    {STATUS_LABEL[o.status] ?? o.status}
                  </Badge>
                </td>
                <td className="px-6 py-4 text-right">
                  <Link href={`/orders/${o.id}`} className="text-xs text-brand-600 hover:underline">
                    Ver detalhes
                  </Link>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>

      {data && data.totalPages > 1 && (
        <div className="mt-4 flex items-center justify-center gap-2">
          <Button variant="secondary" size="sm" disabled={page === 0} onClick={() => setPage(p => p - 1)}>
            Anterior
          </Button>
          <span className="text-sm text-gray-500">
            {page + 1} / {data.totalPages}
          </span>
          <Button
            variant="secondary"
            size="sm"
            disabled={page >= data.totalPages - 1}
            onClick={() => setPage(p => p + 1)}
          >
            Próxima
          </Button>
        </div>
      )}
    </>
  )
}
