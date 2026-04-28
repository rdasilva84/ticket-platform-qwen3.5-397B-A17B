package rls.local.ticketapp.application.dto

import java.math.BigDecimal
import java.time.LocalDateTime

data class PurchaseTicketResponse(
    val purchaseId: String,
    val eventId: String,
    val customerId: String,
    val ticketCount: Int,
    val totalAmount: BigDecimal,
    val status: String,
    val purchaseDate: LocalDateTime,
)
