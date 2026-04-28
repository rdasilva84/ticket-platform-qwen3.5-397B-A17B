package rls.local.ticketapp.domain.event

import java.math.BigDecimal

data class TicketPurchaseRequestedData(
    val purchaseId: String,
    val eventId: String,
    val customerId: String,
    val amount: BigDecimal,
    val ticketCount: Int,
)

data class TicketPurchasedData(
    val purchaseId: String,
    val eventId: String,
    val customerId: String,
    val ticketCount: Int,
    val status: String,
)

data class TicketPurchaseCancelledData(
    val purchaseId: String,
    val eventId: String,
    val customerId: String,
    val reason: String,
    val status: String,
)
