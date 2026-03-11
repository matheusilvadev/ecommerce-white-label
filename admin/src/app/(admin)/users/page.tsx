'use client'

import { useState } from 'react'
import { useQuery } from '@tanstack/react-query'
import api from '@/lib/api'
import type { PageResponse, UserSummary } from '@/types/api'
import { formatDate } from '@/lib/utils'
import Badge from '@/components/ui/Badge'
import Button from '@/components/ui/Button'
import Spinner from '@/components/ui/Spinner'

export default function UsersPage() {
  const [page, setPage] = useState(0)

  const { data, isLoading } = useQuery<PageResponse<UserSummary>['data']>({
    queryKey: ['admin-users', page],
    queryFn: async () => {
      const { data } = await api.get<PageResponse<UserSummary>>('/users', {
        params: { page, size: 20 },
      })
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

  const users = data?.content ?? []

  return (
    <>
      <div className="mb-6">
        <p className="text-sm text-gray-500">{data?.totalElements ?? 0} usuários</p>
      </div>

      <div className="overflow-hidden rounded-2xl border bg-white shadow-sm">
        <table className="w-full text-sm">
          <thead className="border-b bg-gray-50 text-left text-xs font-semibold uppercase tracking-wide text-gray-500">
            <tr>
              <th className="px-6 py-3">E-mail</th>
              <th className="px-6 py-3">Nome</th>
              <th className="px-6 py-3">Role</th>
              <th className="px-6 py-3">Verificado</th>
              <th className="px-6 py-3">Cadastro</th>
            </tr>
          </thead>
          <tbody className="divide-y">
            {users.length === 0 && (
              <tr>
                <td colSpan={5} className="px-6 py-8 text-center text-gray-500">
                  Nenhum usuário encontrado.
                </td>
              </tr>
            )}
            {users.map((u) => (
              <tr key={u.id} className="hover:bg-gray-50">
                <td className="px-6 py-4 text-gray-900">{u.email}</td>
                <td className="px-6 py-4 text-gray-600">{u.name ?? '—'}</td>
                <td className="px-6 py-4">
                  <Badge variant={u.role === 'ADMIN' ? 'purple' : 'blue'}>
                    {u.role}
                  </Badge>
                </td>
                <td className="px-6 py-4">
                  <Badge variant={u.emailVerified ? 'green' : 'yellow'}>
                    {u.emailVerified ? 'Verificado' : 'Pendente'}
                  </Badge>
                </td>
                <td className="px-6 py-4 text-gray-500">{formatDate(u.createdAt)}</td>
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
