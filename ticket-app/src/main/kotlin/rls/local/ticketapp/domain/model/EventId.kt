package rls.local.ticketapp.domain.model

import java.util.UUID

data class EventId(
    val value: UUID,
) {
    companion object {
        fun generate(): EventId = EventId(UUID.randomUUID())

        fun from(value: String): EventId = EventId(UUID.fromString(value))
    }
}
