package rls.local.paymentprocessor.domain.service

import org.springframework.stereotype.Component
import rls.local.paymentprocessor.domain.exception.InvalidPaymentException
import rls.local.paymentprocessor.domain.model.Payment
import rls.local.paymentprocessor.domain.model.PaymentStatus

@Component
class PaymentDomainService {
    fun canProcess(payment: Payment): Boolean = payment.status == PaymentStatus.PENDING

    fun canRefund(payment: Payment): Boolean = payment.status == PaymentStatus.APPROVED

    fun canCancel(payment: Payment): Boolean = payment.status == PaymentStatus.PENDING || payment.status == PaymentStatus.PROCESSING

    fun validatePayment(payment: Payment) {
        if (payment.customerId.isBlank()) {
            throw InvalidPaymentException("Customer ID cannot be empty")
        }
        if (payment.amount.amount.compareTo(java.math.BigDecimal.ZERO) <= 0) {
            throw InvalidPaymentException("Amount must be positive")
        }
    }
}
