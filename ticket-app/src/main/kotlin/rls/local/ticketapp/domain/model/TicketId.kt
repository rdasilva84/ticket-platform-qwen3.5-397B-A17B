package rls.local.ticketapp.domain.model

import java.util.UUID

data class TicketId(
    val value: UUID,
) {
    companion object {
        fun generate(): TicketId = TicketId(UUID.randomUUID())

        fun from(value: String): TicketId = TicketId(UUID.fromString(value))
    }
}
