'use client'

import { useState, useRef, useEffect } from 'react'
import { useRouter } from 'next/navigation'
import Script from 'next/script'
import { useForm } from 'react-hook-form'
import { zodResolver } from '@hookform/resolvers/zod'
import { z } from 'zod'
import api from '@/lib/api'
import { useCart } from '@/hooks/useCart'
import Input from '@/components/ui/Input'
import Button from '@/components/ui/Button'

declare global {
  interface Window {
    // eslint-disable-next-line @typescript-eslint/no-explicit-any
    Stripe?: (key: string) => any
  }
}

const schema = z.object({
  street:     z.string().min(1, 'Obrigatório'),
  number:     z.string().min(1, 'Obrigatório'),
  complement: z.string().optional(),
  city:       z.string().min(1, 'Obrigatório'),
  state:      z.string().min(2, 'Obrigatório'),
  zipCode:    z.string().regex(/^\d{5}-?\d{3}$/, 'CEP inválido'),
  country:    z.string().default('BR'),
})

type FormData = z.infer<typeof schema>

export default function CheckoutPage() {
  const router         = useRouter()
  const { cart, clearCart } = useCart()
  const [step, setStep] = useState<'address' | 'payment'>('address')
  const [orderId, setOrderId] = useState<string | null>(null)
  const [clientSecret, setClientSecret] = useState<string | null>(null)
  const [orderError, setOrderError] = useState('')
  const [cardError, setCardError] = useState('')
  const [paying, setPaying] = useState(false)
  const cardRef = useRef<HTMLDivElement>(null)
  // eslint-disable-next-line @typescript-eslint/no-explicit-any
  const stripeRef = useRef<any>(null)
  // eslint-disable-next-line @typescript-eslint/no-explicit-any
  const cardElementRef = useRef<any>(null)

  const { register, handleSubmit, formState: { errors, isSubmitting } } = useForm<FormData>({
    resolver: zodResolver(schema),
    defaultValues: { country: 'BR' },
  })

  async function onAddressSubmit(data: FormData) {
    setOrderError('')
    try {
      const { data: orderData } = await api.post('/orders', { shippingAddress: data })
      const id = orderData.data.id
      setOrderId(id)

      const { data: paymentData } = await api.post(`/payments/orders/${id}`)
      setClientSecret(paymentData.data.clientSecret)
      setStep('payment')
    } catch (err: any) {
      const code    = err.response?.data?.code
      const message = err.response?.data?.message
      if (code === 'CART_EMPTY') {
        cart && clearCart.mutate()          // invalida o cache e força re-fetch
        setOrderError('Seu carrinho está vazio. Adicione produtos antes de finalizar a compra.')
      } else {
        setOrderError(message ?? 'Erro ao criar pedido. Tente novamente.')
      }
    }
  }

  useEffect(() => {
    if (step !== 'payment' || !clientSecret || !window.Stripe) return
    const stripe = window.Stripe(process.env.NEXT_PUBLIC_STRIPE_PUBLISHABLE_KEY!)
    stripeRef.current = stripe
    const elements = stripe.elements({ clientSecret })
    const card = elements.create('card', { style: { base: { fontSize: '16px' } } })
    if (cardRef.current) {
      card.mount(cardRef.current)
      cardElementRef.current = card
    }
    return () => card.unmount()
  }, [step, clientSecret])

  async function handlePayment() {
    if (!stripeRef.current || !cardElementRef.current || !clientSecret) return
    setPaying(true)
    setCardError('')
    const { error } = await stripeRef.current.confirmCardPayment(clientSecret, {
      payment_method: { card: cardElementRef.current },
    })
    if (error) {
      setCardError(error.message ?? 'Erro no pagamento.')
      setPaying(false)
    } else {
      await clearCart.mutateAsync()
      router.push(`/orders/${orderId}`)
    }
  }

  if (!cart || cart.items.length === 0) {
    return (
      <div className="mx-auto max-w-lg px-4 py-16 text-center text-gray-500">
        Carrinho vazio. <a href="/" className="text-brand-600">Ver produtos.</a>
      </div>
    )
  }

  return (
    <>
      <Script src="https://js.stripe.com/v3/" strategy="lazyOnload" />

      <div className="mx-auto max-w-lg px-4 py-10">
        <h1 className="mb-8 text-2xl font-bold text-gray-900">Finalizar compra</h1>

        {/* ── Endereço ──────────────────────────────── */}
        {step === 'address' && (
          <form onSubmit={handleSubmit(onAddressSubmit)} className="flex flex-col gap-4 rounded-2xl border bg-white p-6 shadow-sm">
            <h2 className="text-lg font-semibold text-gray-800">Endereço de entrega</h2>
            <Input id="street" label="Rua" error={errors.street?.message} {...register('street')} />
            <div className="grid grid-cols-2 gap-4">
              <Input id="number" label="Número" error={errors.number?.message} {...register('number')} />
              <Input id="complement" label="Complemento" error={errors.complement?.message} {...register('complement')} />
            </div>
            <Input id="city" label="Cidade" error={errors.city?.message} {...register('city')} />
            <div className="grid grid-cols-2 gap-4">
              <Input id="state" label="Estado" error={errors.state?.message} {...register('state')} />
              <Input id="zipCode" label="CEP" placeholder="00000-000" error={errors.zipCode?.message} {...register('zipCode')} />
            </div>
            {orderError && (
              <p className="text-sm text-red-600">{orderError}</p>
            )}
            <Button type="submit" size="lg" loading={isSubmitting} className="mt-2">
              Continuar para pagamento
            </Button>
          </form>
        )}

        {/* ── Pagamento ─────────────────────────────── */}
        {step === 'payment' && (
          <div className="flex flex-col gap-4 rounded-2xl border bg-white p-6 shadow-sm">
            <h2 className="text-lg font-semibold text-gray-800">Dados do cartão</h2>
            <div ref={cardRef} className="rounded-lg border border-gray-300 px-4 py-3" />
            {cardError && (
              <p className="text-sm text-red-600">{cardError}</p>
            )}
            <Button size="lg" onClick={handlePayment} loading={paying}>
              Pagar {new Intl.NumberFormat('pt-BR', { style: 'currency', currency: 'BRL' }).format(cart.total)}
            </Button>
          </div>
        )}
      </div>
    </>
  )
}
