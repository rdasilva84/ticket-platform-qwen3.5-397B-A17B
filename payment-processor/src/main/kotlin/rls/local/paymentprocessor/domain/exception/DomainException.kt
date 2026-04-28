package rls.local.paymentprocessor.domain.exception

sealed class DomainException(
    message: String,
) : RuntimeException(message)

class PaymentNotFoundException(
    message: String,
) : DomainException(message)

class InvalidPaymentException(
    message: String,
) : DomainException(message)

class PaymentProcessingException(
    message: String,
) : DomainException(message)
