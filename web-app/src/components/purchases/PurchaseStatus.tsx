import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card'
import { BadgeCheck, Clock, XCircle } from 'lucide-react'
import { formatCurrency, formatDate } from '@/lib/utils'
import type { Purchase } from '@/types'

interface PurchaseStatusProps {
  purchase: Purchase
}

export function PurchaseStatus({ purchase }: PurchaseStatusProps) {
  const getStatusIcon = () => {
    switch (purchase.status) {
      case 'CONFIRMED':
        return <BadgeCheck className="w-6 h-6 text-green-600" />
      case 'PENDING':
        return <Clock className="w-6 h-6 text-yellow-600" />
      case 'CANCELLED':
        return <XCircle className="w-6 h-6 text-red-600" />
      default:
        return null
    }
  }

  const getStatusText = () => {
    switch (purchase.status) {
      case 'CONFIRMED':
        return 'Confirmado'
      case 'PENDING':
        return 'Pendente'
      case 'CANCELLED':
        return 'Cancelado'
      default:
        return purchase.status
    }
  }

  return (
    <Card>
      <CardHeader className="flex flex-row items-center justify-between">
        <CardTitle>Compra #{purchase.id.slice(0, 8)}</CardTitle>
        <div className="flex items-center gap-2">
          {getStatusIcon()}
          <span className="text-sm font-medium">{getStatusText()}</span>
        </div>
      </CardHeader>
      <CardContent className="space-y-2">
        <div className="flex justify-between">
          <span className="text-gray-600">Data da compra:</span>
          <span>{formatDate(purchase.purchaseDate)}</span>
        </div>
        <div className="flex justify-between">
          <span className="text-gray-600">Ingressos:</span>
          <span>{purchase.ticketCount}</span>
        </div>
        <div className="flex justify-between font-bold">
          <span className="text-gray-600">Total:</span>
          <span>{formatCurrency(purchase.totalAmount)}</span>
        </div>
      </CardContent>
    </Card>
  )
}
