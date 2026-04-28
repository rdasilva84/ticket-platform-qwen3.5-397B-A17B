package rls.local.paymentprocessor.domain.model

import java.time.LocalDateTime

data class Payment(
    val id: PaymentId,
    val customerId: String,
    val amount: Money,
    val method: PaymentMethod,
    val status: PaymentStatus,
    val transactionId: String?,
    val createdAt: LocalDateTime,
    val processedAt: LocalDateTime?,
) {
    init {
        require(customerId.isNotBlank()) { "Customer ID cannot be empty" }
    }

    fun approve(transactionId: String): Payment {
        require(status == PaymentStatus.PROCESSING) { "Only processing payments can be approved" }
        return copy(
            status = PaymentStatus.APPROVED,
            transactionId = transactionId,
            processedAt = LocalDateTime.now(),
        )
    }

    fun reject(): Payment {
        require(status == PaymentStatus.PROCESSING) { "Only processing payments can be rejected" }
        return copy(
            status = PaymentStatus.REJECTED,
            processedAt = LocalDateTime.now(),
        )
    }

    fun refund(): Payment {
        require(status == PaymentStatus.APPROVED) { "Only approved payments can be refunded" }
        return copy(status = PaymentStatus.REFUNDED)
    }

    fun cancel(): Payment {
        require(status == PaymentStatus.PENDING || status == PaymentStatus.PROCESSING) {
            "Only pending or processing payments can be cancelled"
        }
        return copy(status = PaymentStatus.CANCELLED)
    }
}
