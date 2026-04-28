'use client'

import { useQuery } from '@tanstack/react-query'
import { PurchaseStatus } from '@/components/purchases/PurchaseStatus'
import { Spinner } from '@/components/ui/spinner'
import { Button } from '@/components/ui/button'
import { ArrowLeft } from 'lucide-react'
import type { Purchase } from '@/types'

export default function PurchasesPage() {
  // Simula lista de compras (backend precisa de endpoint)
  const { data: purchases, isLoading } = useQuery<Purchase[]>({
    queryKey: ['purchases'],
    queryFn: async () => {
      // Mock de compras para demonstração
      return []
    },
  })

  return (
    <div className="min-h-screen bg-gray-50">
      <header className="bg-white shadow">
        <div className="max-w-7xl mx-auto px-4 py-6 flex items-center gap-4">
          <Button
            variant="outline"
            onClick={() => (window.location.href = '/events')}
          >
            <ArrowLeft className="w-4 h-4 mr-2" />
            Voltar
          </Button>
          <h1 className="text-3xl font-bold text-gray-900">Meus Ingressos</h1>
        </div>
      </header>

      <main className="max-w-7xl mx-auto px-4 py-8">
        {isLoading ? (
          <div className="flex justify-center py-12">
            <Spinner className="w-12 h-12" />
          </div>
        ) : purchases?.length ? (
          <div className="grid gap-6">
            {purchases.map((purchase) => (
              <PurchaseStatus key={purchase.id} purchase={purchase} />
            ))}
          </div>
        ) : (
          <div className="text-center py-12">
            <p className="text-gray-600 mb-4">Nenhuma compra encontrada</p>
            <Button onClick={() => (window.location.href = '/events')}>
              Comprar Ingressos
            </Button>
          </div>
        )}
      </main>
    </div>
  )
}
