package rls.local.paymentprocessor.application.dto

import rls.local.paymentprocessor.domain.model.PaymentMethod
import rls.local.paymentprocessor.domain.model.PaymentStatus
import java.math.BigDecimal
import java.time.LocalDateTime

data class PaymentResponse(
    val id: String,
    val customerId: String,
    val amount: BigDecimal,
    val method: PaymentMethod,
    val status: PaymentStatus,
    val transactionId: String?,
    val createdAt: LocalDateTime,
    val processedAt: LocalDateTime?,
)
