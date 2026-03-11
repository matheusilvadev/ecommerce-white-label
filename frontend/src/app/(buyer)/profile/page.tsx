'use client'

import { useEffect, useState } from 'react'
import { useForm } from 'react-hook-form'
import { zodResolver } from '@hookform/resolvers/zod'
import { z } from 'zod'
import { useAuth } from '@/providers/AuthProvider'
import api from '@/lib/api'
import Input from '@/components/ui/Input'
import Button from '@/components/ui/Button'

const schema = z.object({
  name:  z.string().min(1, 'Nome obrigatório').max(150),
  phone: z.string().optional(),
})

type FormData = z.infer<typeof schema>

export default function ProfilePage() {
  const { user, refresh } = useAuth()
  const [saved, setSaved]  = useState(false)
  const [error, setError]  = useState('')

  const { register, handleSubmit, reset, formState: { errors, isSubmitting, isDirty } } = useForm<FormData>({
    resolver: zodResolver(schema),
  })

  useEffect(() => {
    if (user) reset({ name: user.name ?? '', phone: user.phone ?? '' })
  }, [user, reset])

  async function onSubmit(data: FormData) {
    setError('')
    try {
      await api.put('/users/me', data)
      await refresh()
      setSaved(true)
      setTimeout(() => setSaved(false), 3000)
    } catch {
      setError('Erro ao salvar. Tente novamente.')
    }
  }

  return (
    <div className="mx-auto max-w-lg px-4 py-10">
      <h1 className="mb-8 text-2xl font-bold text-gray-900">Meu perfil</h1>

      <div className="rounded-2xl border bg-white p-6 shadow-sm">
        <div className="mb-6 text-sm text-gray-500">
          <p><strong>E-mail:</strong> {user?.email}</p>
          <p className="mt-1">
            <strong>Verificação:</strong>{' '}
            {user?.emailVerified ? (
              <span className="text-green-600">✓ verificado</span>
            ) : (
              <span className="text-yellow-600">pendente</span>
            )}
          </p>
        </div>

        <form onSubmit={handleSubmit(onSubmit)} className="flex flex-col gap-4">
          <Input
            id="name"
            label="Nome completo"
            placeholder="Seu nome"
            error={errors.name?.message}
            {...register('name')}
          />
          <Input
            id="phone"
            label="Telefone"
            placeholder="(11) 99999-9999"
            error={errors.phone?.message}
            {...register('phone')}
          />

          {error && (
            <p className="text-sm text-red-600">{error}</p>
          )}

          {saved && (
            <p className="text-sm text-green-600">✓ Dados salvos com sucesso!</p>
          )}

          <Button type="submit" loading={isSubmitting} disabled={!isDirty}>
            Salvar alterações
          </Button>
        </form>
      </div>
    </div>
  )
}
