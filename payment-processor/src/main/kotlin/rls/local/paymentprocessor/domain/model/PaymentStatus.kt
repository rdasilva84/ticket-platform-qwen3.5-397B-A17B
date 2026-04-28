package rls.local.paymentprocessor.domain.model

enum class PaymentStatus {
    PENDING,
    PROCESSING,
    APPROVED,
    REJECTED,
    REFUNDED,
    CANCELLED,
}
