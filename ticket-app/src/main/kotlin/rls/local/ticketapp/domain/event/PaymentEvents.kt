package rls.local.ticketapp.domain.event

import java.math.BigDecimal
import java.time.LocalDateTime

data class PaymentApprovedData(
    val purchaseId: String,
    val paymentId: String,
    val transactionId: String,
    val amount: BigDecimal,
    val status: String,
)

data class PaymentFailedData(
    val purchaseId: String,
    val paymentId: String,
    val reason: String,
    val amount: BigDecimal,
    val status: String,
)
