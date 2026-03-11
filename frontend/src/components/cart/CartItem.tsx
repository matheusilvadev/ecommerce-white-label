import { Trash2 } from 'lucide-react'
import type { CartItem as CartItemType } from '@/types/api'
import { formatCurrency } from '@/lib/utils'

interface Props {
  item: CartItemType
  onUpdate: (productId: string, qty: number) => void
  onRemove: (productId: string) => void
}

export default function CartItem({ item, onUpdate, onRemove }: Props) {
  return (
    <div className="flex items-center gap-4 border-b py-4 last:border-0">
      <div className="h-16 w-16 shrink-0 rounded-lg bg-gray-100" />

      <div className="flex-1">
        <p className="font-medium text-gray-800">{item.productName}</p>
        <p className="text-sm text-gray-500">
          {formatCurrency(item.unitPrice)} × {item.quantity}
        </p>
      </div>

      <div className="flex items-center gap-2">
        <button
          onClick={() => item.quantity > 1 && onUpdate(item.productId, item.quantity - 1)}
          className="flex h-7 w-7 items-center justify-center rounded border text-gray-600 hover:bg-gray-100"
        >
          −
        </button>
        <span className="w-6 text-center text-sm font-medium">{item.quantity}</span>
        <button
          onClick={() => onUpdate(item.productId, item.quantity + 1)}
          className="flex h-7 w-7 items-center justify-center rounded border text-gray-600 hover:bg-gray-100"
        >
          +
        </button>
      </div>

      <p className="w-24 text-right font-semibold text-gray-800">
        {formatCurrency(item.subtotal)}
      </p>

      <button
        onClick={() => onRemove(item.productId)}
        className="text-gray-400 hover:text-red-500"
      >
        <Trash2 className="h-4 w-4" />
      </button>
    </div>
  )
}
