'use client'

import { useState } from 'react'
import { Button } from '@/components/ui/button'
import { Input } from '@/components/ui/input'
import { Alert } from '@/components/ui/alert'
import { Spinner } from '@/components/ui/spinner'
import type { Event } from '@/types'
import { purchasesService } from '@/services/purchases'

interface PurchaseModalProps {
  event: Event
  onClose: () => void
  onSuccess: () => void
}

export function PurchaseModal({ event, onClose, onSuccess }: PurchaseModalProps) {
  const [quantity, setQuantity] = useState(1)
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')

  const handleBuy = async (e: React.FormEvent) => {
    e.preventDefault()
    setLoading(true)
    setError('')

    try {
      await purchasesService.create({
        eventId: event.id,
        customerId: 'usr_' + Date.now(),
        quantity,
      })
      onSuccess()
    } catch {
      setError('Erro ao comprar ingresso')
    } finally {
      setLoading(false)
    }
  }

  const total = event.ticketPrice * quantity

  return (
    <div className="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center p-4">
      <div className="bg-white rounded-lg max-w-md w-full p-6">
        <h2 className="text-2xl font-bold mb-4">Comprar Ingresso</h2>
        <p className="text-gray-600 mb-4">{event.name}</p>

        <form onSubmit={handleBuy} className="space-y-4">
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">
              Quantidade
            </label>
            <Input
              type="number"
              min="1"
              max={event.availableTickets}
              value={quantity}
              onChange={(e) => setQuantity(parseInt(e.target.value) || 1)}
              required
            />
          </div>

          <div className="text-lg font-bold">
            Total: {total.toLocaleString('pt-BR', { style: 'currency', currency: 'BRL' })}
          </div>

          {error && <Alert variant="destructive">{error}</Alert>}

          <div className="flex gap-2">
            <Button
              type="button"
              variant="outline"
              onClick={onClose}
              className="flex-1"
            >
              Cancelar
            </Button>
            <Button
              type="submit"
              disabled={loading}
              className="flex-1"
            >
              {loading ? <Spinner /> : 'Confirmar'}
            </Button>
          </div>
        </form>
      </div>
    </div>
  )
}
