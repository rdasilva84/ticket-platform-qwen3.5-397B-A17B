package rls.local.ticketapp.domain.model

import java.time.LocalDateTime

data class Ticket(
    val id: TicketId,
    val eventId: EventId,
    val purchaserId: String,
    val quantity: Int,
    val unitPrice: Money,
    val totalPrice: Money,
    val purchaseDate: LocalDateTime,
    val status: TicketStatus,
) {
    init {
        require(quantity > 0) { "Quantity must be positive" }
        require(purchaserId.isNotBlank()) { "Purchaser ID cannot be empty" }
    }

    fun cancel(): Ticket {
        require(status == TicketStatus.ACTIVE) { "Only active tickets can be cancelled" }
        return copy(status = TicketStatus.CANCELLED)
    }

    fun validate(): Ticket {
        require(status == TicketStatus.ACTIVE) { "Only active tickets can be validated" }
        return copy(status = TicketStatus.USED)
    }
}

enum class TicketStatus {
    ACTIVE,
    CANCELLED,
    USED,
    REFUNDED,
}
