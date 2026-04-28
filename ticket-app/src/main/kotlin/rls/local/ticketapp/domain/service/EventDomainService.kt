package rls.local.ticketapp.domain.service

import rls.local.ticketapp.domain.exception.InsufficientTicketsException
import rls.local.ticketapp.domain.exception.InvalidTicketOperationException
import rls.local.ticketapp.domain.model.Event
import rls.local.ticketapp.domain.model.Money

class EventDomainService {
    fun validateEventCapacity(
        event: Event,
        requestedQuantity: Int,
    ): Boolean = event.hasAvailableTickets(requestedQuantity)

    fun reserveTickets(
        event: Event,
        quantity: Int,
    ): Event {
        if (!validateEventCapacity(event, quantity)) {
            throw InsufficientTicketsException("Cannot reserve: insufficient tickets for event ${event.id.value}")
        }
        return event.reserveTickets(quantity)
    }

    fun releaseTickets(
        event: Event,
        quantity: Int,
    ): Event {
        if (quantity <= 0 || quantity > event.totalCapacity - event.availableTickets) {
            throw InvalidTicketOperationException("Invalid quantity to release for event ${event.id.value}")
        }
        return event.releaseTickets(quantity)
    }

    fun calculateRevenue(
        event: Event,
        ticketsSold: Int,
    ): Money {
        if (ticketsSold < 0) {
            throw InvalidTicketOperationException("Tickets sold cannot be negative")
        }
        return event.ticketPrice.multiply(ticketsSold)
    }

    fun isEventSoldOut(event: Event): Boolean = event.isSoldOut

    fun getAvailablePercentage(event: Event): Double {
        if (event.totalCapacity == 0) return 0.0
        return (event.availableTickets.toDouble() / event.totalCapacity) * 100.0
    }
}
