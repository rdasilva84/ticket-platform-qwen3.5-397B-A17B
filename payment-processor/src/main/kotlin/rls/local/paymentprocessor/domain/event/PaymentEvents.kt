package rls.local.paymentprocessor.domain.event

import java.math.BigDecimal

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
