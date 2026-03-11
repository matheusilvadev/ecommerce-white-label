'use client'

import { useEffect, useState } from 'react'
import { useSearchParams } from 'next/navigation'
import Link from 'next/link'
import axios from 'axios'
import Spinner from '@/components/ui/Spinner'

export default function VerifyEmailPage() {
  const params = useSearchParams()
  const token  = params.get('token')

  const [status, setStatus] = useState<'loading' | 'success' | 'error'>('loading')

  useEffect(() => {
    if (!token) { setStatus('error'); return }

    const base = process.env.NEXT_PUBLIC_API_URL ?? 'http://localhost:8080'
    axios
      .post(`${base}/users/verify-email`, { token })
      .then(() => setStatus('success'))
      .catch(() => setStatus('error'))
  }, [token])

  return (
    <div className="flex min-h-[calc(100vh-8rem)] items-center justify-center px-4">
      <div className="w-full max-w-md rounded-2xl border bg-white p-8 shadow-sm text-center">
        {status === 'loading' && (
          <>
            <Spinner className="mx-auto mb-4" />
            <p className="text-gray-600">Verificando seu e-mail…</p>
          </>
        )}

        {status === 'success' && (
          <>
            <div className="mb-4 text-4xl">✅</div>
            <h2 className="mb-2 text-xl font-bold text-gray-900">E-mail verificado!</h2>
            <p className="mb-6 text-gray-600">Sua conta está ativa. Você já pode fazer login.</p>
            <Link
              href="/auth/login"
              className="inline-block rounded-lg bg-brand-600 px-6 py-2.5 text-sm font-medium text-white hover:bg-brand-700"
            >
              Entrar
            </Link>
          </>
        )}

        {status === 'error' && (
          <>
            <div className="mb-4 text-4xl">❌</div>
            <h2 className="mb-2 text-xl font-bold text-gray-900">Link inválido</h2>
            <p className="mb-6 text-gray-600">
              O link de verificação é inválido ou já expirou. Faça login e solicite um novo.
            </p>
            <Link
              href="/auth/login"
              className="inline-block text-brand-600 hover:underline"
            >
              Ir para o login
            </Link>
          </>
        )}
      </div>
    </div>
  )
}
