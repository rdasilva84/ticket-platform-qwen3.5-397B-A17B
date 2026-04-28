package rls.local.ticketapp.domain.repository

import rls.local.ticketapp.domain.model.Event
import rls.local.ticketapp.domain.model.EventId

interface EventRepository {
    fun findById(id: EventId): Event?

    fun findByName(name: String): Event?

    fun save(event: Event): Event

    fun update(event: Event): Event

    fun delete(id: EventId): Boolean

    fun existsById(id: EventId): Boolean

    fun findAll(): List<Event>

    fun findByDateRange(
        startDate: java.time.LocalDateTime,
        endDate: java.time.LocalDateTime,
    ): List<Event>
}
