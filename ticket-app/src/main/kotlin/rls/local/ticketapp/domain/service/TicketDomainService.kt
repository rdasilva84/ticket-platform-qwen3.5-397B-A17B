package rls.local.ticketapp.domain.service

import org.springframework.stereotype.Component
import rls.local.ticketapp.domain.exception.InsufficientTicketsException
import rls.local.ticketapp.domain.exception.InvalidTicketOperationException
import rls.local.ticketapp.domain.model.Event
import rls.local.ticketapp.domain.model.Money
import rls.local.ticketapp.domain.model.Ticket
import rls.local.ticketapp.domain.model.TicketId
import rls.local.ticketapp.domain.model.TicketStatus

@Component
class TicketDomainService {
    fun validateTicketAvailability(
        event: Event,
        quantity: Int,
    ): Boolean = event.hasAvailableTickets(quantity)

    fun calculateTicketTotal(
        event: Event,
        quantity: Int,
    ): Money {
        if (!validateTicketAvailability(event, quantity)) {
            throw InsufficientTicketsException("Not enough tickets available for event: ${event.id.value}")
        }
        return event.calculateTotalPrice(quantity)
    }

    fun createTickets(
        event: Event,
        purchaserId: String,
        quantity: Int,
    ): List<Ticket> {
        if (!validateTicketAvailability(event, quantity)) {
            throw InsufficientTicketsException("Cannot create tickets: insufficient availability")
        }

        val tickets = mutableListOf<Ticket>()
        val unitPrice = event.ticketPrice

        repeat(quantity) {
            tickets.add(
                Ticket(
                    id = TicketId.generate(),
                    eventId = event.id,
                    purchaserId = purchaserId,
                    quantity = 1,
                    unitPrice = unitPrice,
                    totalPrice = unitPrice,
                    purchaseDate = java.time.LocalDateTime.now(),
                    status = TicketStatus.ACTIVE,
                ),
            )
        }

        return tickets
    }

    fun cancelTicket(ticket: Ticket): Ticket {
        if (ticket.status != TicketStatus.ACTIVE) {
            throw InvalidTicketOperationException("Cannot cancel ticket with status: ${ticket.status}")
        }
        return ticket.cancel()
    }

    fun validateTicket(ticket: Ticket): Ticket {
        if (ticket.status != TicketStatus.ACTIVE) {
            throw InvalidTicketOperationException("Cannot validate ticket with status: ${ticket.status}")
        }
        return ticket.validate()
    }
}
