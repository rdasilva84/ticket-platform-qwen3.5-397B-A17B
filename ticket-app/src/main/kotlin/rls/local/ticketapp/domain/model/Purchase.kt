package rls.local.ticketapp.domain.model

import java.time.LocalDateTime

data class Purchase(
    val id: PurchaseId,
    val eventId: EventId,
    val customerId: String,
    val tickets: List<Ticket>,
    val totalAmount: Money,
    val purchaseDate: LocalDateTime,
    val status: PurchaseStatus,
) {
    init {
        require(tickets.isNotEmpty()) { "Purchase must have at least one ticket" }
        require(customerId.isNotBlank()) { "Customer ID cannot be empty" }
    }

    val ticketCount: Int
        get() = tickets.sumOf { it.quantity }

    fun cancel(): Purchase {
        require(status == PurchaseStatus.PENDING || status == PurchaseStatus.CONFIRMED) {
            "Only pending or confirmed purchases can be cancelled"
        }
        return copy(status = PurchaseStatus.CANCELLED)
    }

    fun confirm(): Purchase {
        require(status == PurchaseStatus.PENDING) {
            "Only pending purchases can be confirmed"
        }
        return copy(status = PurchaseStatus.CONFIRMED)
    }

    fun refund(): Purchase {
        require(status == PurchaseStatus.CONFIRMED || status == PurchaseStatus.CANCELLED) {
            "Only confirmed or cancelled purchases can be refunded"
        }
        return copy(status = PurchaseStatus.REFUNDED)
    }
}

enum class PurchaseStatus {
    PENDING,
    CONFIRMED,
    CANCELLED,
    REFUNDED,
}
