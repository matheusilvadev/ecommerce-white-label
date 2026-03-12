import Link from 'next/link'
import { CheckCircle, XCircle } from 'lucide-react'

interface Props {
  searchParams: { token?: string }
}

async function callVerifyEndpoint(
  token: string,
): Promise<{ ok: boolean; message: string }> {
  try {
    const base = process.env.NEXT_PUBLIC_API_URL ?? 'http://localhost:8080'
    const res  = await fetch(
      `${base}/users/verify-email?token=${encodeURIComponent(token)}`,
      { cache: 'no-store' },
    )

    if (res.ok) {
      return { ok: true, message: 'Seu e-mail foi verificado com sucesso!' }
    }

    const json = await res.json().catch(() => ({}))
    const msg  = json?.message ?? 'Token inválido ou expirado.'
    return { ok: false, message: msg }
  } catch {
    return { ok: false, message: 'Não foi possível conectar ao servidor. Tente novamente.' }
  }
}

export default async function VerifyEmailPage({ searchParams }: Props) {
  const { token } = searchParams

  if (!token) {
    return (
      <Result
        ok={false}
        message="Nenhum token de verificação encontrado na URL."
      />
    )
  }

  const { ok, message } = await callVerifyEndpoint(token)
  return <Result ok={ok} message={message} />
}

// ── Componente de resultado ───────────────────────────────────────────────────

function Result({ ok, message }: { ok: boolean; message: string }) {
  return (
    <div
      className="flex min-h-[calc(100vh-10rem)] items-center justify-center px-4"
      style={{ backgroundColor: '#F8F9FA' }}
    >
      <div className="w-full max-w-md rounded-2xl border border-gray-100 bg-white p-10 text-center shadow-md">

        {/* Ícone */}
        <div className="mb-6 flex justify-center">
          {ok ? (
            <div className="flex h-20 w-20 items-center justify-center rounded-full bg-brand-50">
              <CheckCircle className="h-10 w-10 text-brand-500" strokeWidth={1.5} />
            </div>
          ) : (
            <div className="flex h-20 w-20 items-center justify-center rounded-full bg-red-50">
              <XCircle className="h-10 w-10 text-red-400" strokeWidth={1.5} />
            </div>
          )}
        </div>

        {/* Título */}
        <h1 className="mb-3 text-2xl font-bold text-[#2D3748]">
          {ok ? 'E-mail verificado!' : 'Verificação falhou'}
        </h1>

        {/* Mensagem */}
        <p className="mb-8 text-sm leading-relaxed text-gray-500">{message}</p>

        {/* Ação */}
        {ok ? (
          <Link
            href="/auth/login"
            className="inline-block rounded-xl bg-brand-500 px-8 py-3 text-sm font-semibold
                       text-white transition-colors hover:bg-brand-600"
          >
            Ir para o login
          </Link>
        ) : (
          <div className="flex flex-col items-center gap-3">
            <p className="text-xs text-gray-400">
              O link pode ter expirado ou já foi utilizado.
            </p>
            <Link
              href="/auth/login"
              className="text-sm font-medium text-brand-500 hover:underline"
            >
              Voltar para o login
            </Link>
          </div>
        )}
      </div>
    </div>
  )
}
