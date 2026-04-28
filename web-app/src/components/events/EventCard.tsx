import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card'
import { Button } from '@/components/ui/button'
import type { Event } from '@/types'
import { formatCurrency, formatDate } from '@/lib/utils'
import { Calendar, MapPin, Ticket } from 'lucide-react'

interface EventCardProps {
  event: Event
  onBuy: (event: Event) => void
}

export function EventCard({ event, onBuy }: EventCardProps) {
  const isSoldOut = event.availableTickets === 0

  return (
    <Card className="hover:shadow-lg transition-shadow">
      <CardHeader>
        <CardTitle className="text-xl">{event.name}</CardTitle>
        <p className="text-sm text-gray-500">{event.description}</p>
      </CardHeader>
      <CardContent className="space-y-4">
        <div className="flex items-center gap-2 text-sm text-gray-600">
          <Calendar className="w-4 h-4" />
          <span>{formatDate(event.eventDate)}</span>
        </div>
        <div className="flex items-center gap-2 text-sm text-gray-600">
          <MapPin className="w-4 h-4" />
          <span>{event.venue}</span>
        </div>
        <div className="flex items-center gap-2 text-sm text-gray-600">
          <Ticket className="w-4 h-4" />
          <span>{event.availableTickets} ingressos disponíveis</span>
        </div>
        <div className="text-2xl font-bold text-blue-600">
          {formatCurrency(event.ticketPrice)}
        </div>
        <Button
          className="w-full"
          onClick={() => onBuy(event)}
          disabled={isSoldOut}
        >
          {isSoldOut ? 'Esgotado' : 'Comprar Ingresso'}
        </Button>
      </CardContent>
    </Card>
  )
}
