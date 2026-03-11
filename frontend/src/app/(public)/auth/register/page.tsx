'use client'

import { useState } from 'react'
import Link from 'next/link'
import { useForm } from 'react-hook-form'
import { zodResolver } from '@hookform/resolvers/zod'
import { z } from 'zod'
import axios from 'axios'
import Input from '@/components/ui/Input'
import Button from '@/components/ui/Button'

const schema = z
  .object({
    email:    z.string().email('E-mail inválido'),
    password: z
      .string()
      .min(8, 'Mínimo 8 caracteres')
      .regex(/[A-Z]/, 'Precisa de pelo menos uma letra maiúscula')
      .regex(/[0-9]/, 'Precisa de pelo menos um número')
      .regex(/[^A-Za-z0-9]/, 'Precisa de pelo menos um caractere especial'),
    confirm: z.string(),
  })
  .refine((d) => d.password === d.confirm, {
    message: 'As senhas não coincidem',
    path: ['confirm'],
  })

type FormData = z.infer<typeof schema>

export default function RegisterPage() {
  const [success, setSuccess] = useState(false)
  const [error, setError]     = useState('')

  const { register, handleSubmit, formState: { errors, isSubmitting } } = useForm<FormData>({
    resolver: zodResolver(schema),
  })

  async function onSubmit(data: FormData) {
    setError('')
    try {
      const base = process.env.NEXT_PUBLIC_API_URL ?? 'http://localhost:8080'
      await axios.post(`${base}/auth/register`, {
        email: data.email,
        password: data.password,
      })
      setSuccess(true)
    } catch (err: any) {
      const msg = err?.response?.data?.message ?? 'Erro ao criar conta.'
      setError(msg)
    }
  }

  if (success) {
    return (
      <div className="flex min-h-[calc(100vh-8rem)] items-center justify-center px-4">
        <div className="w-full max-w-md rounded-2xl border bg-white p-8 shadow-sm text-center">
          <div className="mb-4 text-4xl">✉️</div>
          <h2 className="mb-2 text-xl font-bold text-gray-900">Verifique seu e-mail</h2>
          <p className="text-gray-600">
            Enviamos um link de verificação para o seu e-mail. Clique nele para ativar sua conta.
          </p>
          <Link href="/auth/login" className="mt-6 inline-block text-brand-600 hover:underline">
            Voltar para o login
          </Link>
        </div>
      </div>
    )
  }

  return (
    <div className="flex min-h-[calc(100vh-8rem)] items-center justify-center px-4">
      <div className="w-full max-w-md rounded-2xl border bg-white p-8 shadow-sm">
        <h1 className="mb-6 text-2xl font-bold text-gray-900">Criar conta</h1>

        <form onSubmit={handleSubmit(onSubmit)} className="flex flex-col gap-4">
          <Input
            id="email"
            label="E-mail"
            type="email"
            placeholder="seu@email.com"
            error={errors.email?.message}
            {...register('email')}
          />
          <Input
            id="password"
            label="Senha"
            type="password"
            placeholder="••••••••"
            error={errors.password?.message}
            {...register('password')}
          />
          <Input
            id="confirm"
            label="Confirmar senha"
            type="password"
            placeholder="••••••••"
            error={errors.confirm?.message}
            {...register('confirm')}
          />

          {error && (
            <p className="rounded-lg bg-red-50 px-4 py-2 text-sm text-red-600">{error}</p>
          )}

          <Button type="submit" size="lg" loading={isSubmitting} className="mt-2">
            Criar conta
          </Button>
        </form>

        <p className="mt-6 text-center text-sm text-gray-500">
          Já tem conta?{' '}
          <Link href="/auth/login" className="text-brand-600 hover:underline">
            Entrar
          </Link>
        </p>
      </div>
    </div>
  )
}
