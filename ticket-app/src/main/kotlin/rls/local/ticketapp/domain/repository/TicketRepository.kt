package rls.local.ticketapp.domain.repository

import rls.local.ticketapp.domain.model.Ticket
import rls.local.ticketapp.domain.model.TicketId
import rls.local.ticketapp.domain.model.TicketStatus

interface TicketRepository {
    fun findById(id: TicketId): Ticket?

    fun findByEventId(eventId: rls.local.ticketapp.domain.model.EventId): List<Ticket>

    fun findByPurchaserId(purchaserId: String): List<Ticket>

    fun save(ticket: Ticket): Ticket

    fun update(ticket: Ticket): Ticket

    fun delete(id: TicketId): Boolean

    fun existsById(id: TicketId): Boolean

    fun findAll(): List<Ticket>

    fun findByStatus(status: TicketStatus): List<Ticket>
}
