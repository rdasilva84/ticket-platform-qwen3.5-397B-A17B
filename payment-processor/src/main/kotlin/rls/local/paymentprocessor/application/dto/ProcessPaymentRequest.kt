package rls.local.paymentprocessor.application.dto

import rls.local.paymentprocessor.domain.model.PaymentMethod
import java.math.BigDecimal

data class ProcessPaymentRequest(
    val customerId: String,
    val amount: BigDecimal,
    val method: PaymentMethod,
)
