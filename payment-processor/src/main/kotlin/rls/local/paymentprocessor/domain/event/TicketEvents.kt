package rls.local.paymentprocessor.domain.event

import java.math.BigDecimal

data class TicketPurchaseRequestedData(
    val purchaseId: String,
    val eventId: String,
    val customerId: String,
    val amount: BigDecimal,
    val ticketCount: Int,
)
