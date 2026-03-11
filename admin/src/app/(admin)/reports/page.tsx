'use client'

import { useState } from 'react'
import { useQuery } from '@tanstack/react-query'
import api from '@/lib/api'
import type { ApiResponse, SalesReportData, TopProduct, OrdersByStatus } from '@/types/api'
import { formatCurrency } from '@/lib/utils'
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

function defaultRange() {
  const now  = new Date()
  const from = new Date(now.getFullYear(), now.getMonth(), 1).toISOString().split('T')[0]
  const to   = now.toISOString().split('T')[0]
  return { from, to }
}

export default function ReportsPage() {
  const { from: defaultFrom, to: defaultTo } = defaultRange()
  const [from, setFrom] = useState(defaultFrom)
  const [to, setTo]     = useState(defaultTo)
  const [applied, setApplied] = useState({ from: defaultFrom, to: defaultTo })

  const { data: sales, isLoading: loadingSales } = useQuery<SalesReportData>({
    queryKey: ['reports', 'sales', applied.from, applied.to],
    queryFn: async () => {
      const { data } = await api.get<ApiResponse<SalesReportData>>('/reports/sales', {
        params: { from: applied.from, to: applied.to },
      })
      return data.data
    },
  })

  const { data: topProducts, isLoading: loadingTop } = useQuery<TopProduct[]>({
    queryKey: ['reports', 'top-products'],
    queryFn: async () => {
      const { data } = await api.get<ApiResponse<TopProduct[]>>('/reports/top-products', {
        params: { limit: 10 },
      })
      return data.data
    },
  })

  const { data: byStatus, isLoading: loadingStatus } = useQuery<OrdersByStatus[]>({
    queryKey: ['reports', 'orders-by-status'],
    queryFn: async () => {
      const { data } = await api.get<ApiResponse<OrdersByStatus[]>>('/reports/orders-by-status')
      return data.data
    },
  })

  return (
    <div className="space-y-8">

      {/* ── Sales report ─────────────────────────────────── */}
      <section>
        <h2 className="mb-4 text-base font-semibold text-gray-800">Relatório de vendas</h2>

        {/* Period filter */}
        <div className="mb-4 flex items-end gap-3 flex-wrap">
          <div className="flex flex-col gap-1">
            <label className="text-xs font-medium text-gray-600">De</label>
            <input
              type="date"
              value={from}
              onChange={(e) => setFrom(e.target.value)}
              className="rounded-lg border border-gray-300 px-3 py-2 text-sm focus:border-brand-500 focus:ring-1 focus:ring-brand-500 outline-none"
            />
          </div>
          <div className="flex flex-col gap-1">
            <label className="text-xs font-medium text-gray-600">Até</label>
            <input
              type="date"
              value={to}
              onChange={(e) => setTo(e.target.value)}
              className="rounded-lg border border-gray-300 px-3 py-2 text-sm focus:border-brand-500 focus:ring-1 focus:ring-brand-500 outline-none"
            />
          </div>
          <Button size="sm" onClick={() => setApplied({ from, to })}>
            Aplicar
          </Button>
        </div>

        {loadingSales ? (
          <div className="flex h-32 items-center justify-center">
            <Spinner />
          </div>
        ) : (
          <div className="grid gap-4 sm:grid-cols-3">
            <KpiCard label="Receita total" value={formatCurrency(sales?.totalRevenue ?? 0)} />
            <KpiCard label="Total de pedidos" value={String(sales?.totalOrders ?? 0)} />
            <KpiCard label="Ticket médio" value={formatCurrency(sales?.averageOrderValue ?? 0)} />
          </div>
        )}
      </section>

      {/* ── Top products ─────────────────────────────────── */}
      <section>
        <h2 className="mb-4 text-base font-semibold text-gray-800">Top 10 produtos</h2>
        {loadingTop ? (
          <div className="flex h-32 items-center justify-center"><Spinner /></div>
        ) : (
          <div className="overflow-hidden rounded-2xl border bg-white shadow-sm">
            <table className="w-full text-sm">
              <thead className="border-b bg-gray-50 text-left text-xs font-semibold uppercase tracking-wide text-gray-500">
                <tr>
                  <th className="px-6 py-3">#</th>
                  <th className="px-6 py-3">Produto</th>
                  <th className="px-6 py-3">Qtd. vendida</th>
                  <th className="px-6 py-3">Receita</th>
                </tr>
              </thead>
              <tbody className="divide-y">
                {!topProducts || topProducts.length === 0 ? (
                  <tr>
                    <td colSpan={4} className="px-6 py-8 text-center text-gray-500">
                      Nenhum dado disponível.
                    </td>
                  </tr>
                ) : (
                  topProducts.map((p, i) => (
                    <tr key={p.productId} className="hover:bg-gray-50">
                      <td className="px-6 py-3 text-gray-400">{i + 1}</td>
                      <td className="px-6 py-3 font-medium text-gray-800">{p.productName}</td>
                      <td className="px-6 py-3 text-gray-600">{p.totalQuantitySold}</td>
                      <td className="px-6 py-3 font-semibold text-gray-900">
                        {formatCurrency(p.totalRevenue)}
                      </td>
                    </tr>
                  ))
                )}
              </tbody>
            </table>
          </div>
        )}
      </section>

      {/* ── Orders by status ─────────────────────────────── */}
      <section>
        <h2 className="mb-4 text-base font-semibold text-gray-800">Pedidos por status</h2>
        {loadingStatus ? (
          <div className="flex h-32 items-center justify-center"><Spinner /></div>
        ) : (
          <div className="rounded-2xl border bg-white p-6 shadow-sm">
            {!byStatus || byStatus.length === 0 ? (
              <p className="text-sm text-gray-500">Nenhum pedido encontrado.</p>
            ) : (
              <div className="divide-y">
                {byStatus.map((row) => (
                  <div key={row.status} className="flex items-center justify-between py-3">
                    <Badge variant={STATUS_VARIANT[row.status] ?? 'gray'}>
                      {STATUS_LABEL[row.status] ?? row.status}
                    </Badge>
                    <span className="font-semibold text-gray-900">{row.count}</span>
                  </div>
                ))}
              </div>
            )}
          </div>
        )}
      </section>
    </div>
  )
}

function KpiCard({ label, value }: { label: string; value: string }) {
  return (
    <div className="rounded-2xl border bg-white p-6 shadow-sm">
      <p className="text-sm text-gray-500">{label}</p>
      <p className="mt-1 text-2xl font-bold text-gray-900">{value}</p>
    </div>
  )
}
