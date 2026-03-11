import Button from '@/components/ui/Button'
import { formatCurrency } from '@/lib/utils'

interface Props {
  total: number
  onCheckout: () => void
  loading?: boolean
}

export default function CartSummary({ total, onCheckout, loading }: Props) {
  return (
    <div className="rounded-xl border bg-white p-6 shadow-sm">
      <h2 className="mb-4 text-lg font-semibold text-gray-800">Resumo do pedido</h2>
      <div className="flex justify-between border-t pt-4 text-base font-bold">
        <span>Total</span>
        <span className="text-brand-600">{formatCurrency(total)}</span>
      </div>
      <Button
        className="mt-4 w-full"
        size="lg"
        onClick={onCheckout}
        loading={loading}
      >
        Finalizar compra
      </Button>
    </div>
  )
}
