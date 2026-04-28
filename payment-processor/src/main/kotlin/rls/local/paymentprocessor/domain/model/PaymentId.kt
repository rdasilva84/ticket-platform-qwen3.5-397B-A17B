package rls.local.paymentprocessor.domain.model

import java.util.UUID

data class PaymentId(
    val value: UUID,
) {
    companion object {
        fun generate(): PaymentId = PaymentId(UUID.randomUUID())

        fun from(value: String): PaymentId = PaymentId(UUID.fromString(value))
    }
}
