'use client'

import { useState } from 'react'
import { useQuery } from '@tanstack/react-query'
import { EventCard } from '@/components/events/EventCard'
import { PurchaseModal } from '@/components/purchases/PurchaseModal'
import { Spinner } from '@/components/ui/spinner'
import { eventsService } from '@/services/events'
import { Button } from '@/components/ui/button'
import { LogOut, Ticket } from 'lucide-react'
import type { Event } from '@/types'

export default function EventsPage() {
  const [selectedEvent, setSelectedEvent] = useState<Event | null>(null)

  const { data: events, isLoading, error } = useQuery({
    queryKey: ['events'],
    queryFn: eventsService.list,
  })

  const handleLogout = () => {
    localStorage.removeItem('token')
    window.location.href = '/login'
  }

  const handleBuySuccess = () => {
    setSelectedEvent(null)
    window.location.href = '/purchases'
  }

  return (
    <div className="min-h-screen bg-gray-50">
      <header className="bg-white shadow">
        <div className="max-w-7xl mx-auto px-4 py-6 flex justify-between items-center">
          <h1 className="text-3xl font-bold text-gray-900">Eventos</h1>
          <div className="flex gap-2">
            <Button
              variant="outline"
              onClick={() => (window.location.href = '/purchases')}
            >
              <Ticket className="w-4 h-4 mr-2" />
              Meus Ingressos
            </Button>
            <Button variant="outline" onClick={handleLogout}>
              <LogOut className="w-4 h-4 mr-2" />
              Sair
            </Button>
          </div>
        </div>
      </header>

      <main className="max-w-7xl mx-auto px-4 py-8">
        {isLoading && (
          <div className="flex justify-center py-12">
            <Spinner className="w-12 h-12" />
          </div>
        )}

        {error && (
          <div className="text-center py-12">
            <p className="text-red-600">Erro ao carregar eventos</p>
          </div>
        )}

        {!events?.length && !isLoading && (
          <div className="text-center py-12">
            <p className="text-gray-600">Nenhum evento encontrado</p>
          </div>
        )}

        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
          {events?.map((event) => (
            <EventCard
              key={event.id}
              event={event}
              onBuy={setSelectedEvent}
            />
          ))}
        </div>
      </main>

      {selectedEvent && (
        <PurchaseModal
          event={selectedEvent}
          onClose={() => setSelectedEvent(null)}
          onSuccess={handleBuySuccess}
        />
      )}
    </div>
  )
}
