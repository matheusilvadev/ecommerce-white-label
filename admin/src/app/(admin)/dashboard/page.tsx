'use client'

import { useQuery } from '@tanstack/react-query'
import api from '@/lib/api'
import type { ApiResponse, SalesReportData, OrdersByStatus } from '@/types/api'
import { formatCurrency } from '@/lib/utils'
import Spinner from '@/components/ui/Spinner'
import Badge from '@/components/ui/Badge'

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

function todayRange() {
  const now  = new Date()
  const from = new Date(now.getFullYear(), now.getMonth(), 1).toISOString().split('T')[0]
  const to   = now.toISOString().split('T')[0]
  return { from, to }
}

export default function DashboardPage() {
  const { from, to } = todayRange()

  const { data: sales, isLoading: loadingSales } = useQuery<SalesReportData>({
    queryKey: ['reports', 'sales', from, to],
    queryFn: async () => {
      const { data } = await api.get<ApiResponse<SalesReportData>>('/reports/sales', {
        params: { from, to },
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

  const isLoading = loadingSales || loadingStatus

  if (isLoading) {
    return (
      <div className="flex h-full items-center justify-center">
        <Spinner size={10} />
      </div>
    )
  }

  return (
    <div className="space-y-6">
      {/* KPI cards */}
      <div className="grid gap-4 sm:grid-cols-3">
        <KpiCard
          label="Receita (mês atual)"
          value={formatCurrency(sales?.totalRevenue ?? 0)}
          sub={`${sales?.totalOrders ?? 0} pedidos`}
        />
        <KpiCard
          label="Ticket médio"
          value={formatCurrency(sales?.averageOrderValue ?? 0)}
          sub="no período"
        />
        <KpiCard
          label="Pedidos totais"
          value={String(sales?.totalOrders ?? 0)}
          sub="mês atual"
        />
      </div>

      {/* Orders by status */}
      <div className="rounded-2xl border bg-white p-6 shadow-sm">
        <h2 className="mb-4 text-base font-semibold text-gray-800">Pedidos por status</h2>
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
    </div>
  )
}

function KpiCard({ label, value, sub }: { label: string; value: string; sub: string }) {
  return (
    <div className="rounded-2xl border bg-white p-6 shadow-sm">
      <p className="text-sm text-gray-500">{label}</p>
      <p className="mt-1 text-2xl font-bold text-gray-900">{value}</p>
      <p className="mt-1 text-xs text-gray-400">{sub}</p>
    </div>
  )
}
