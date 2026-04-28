package rls.local.paymentprocessor.application.usecase
import org.springframework.stereotype.Component


import rls.local.paymentprocessor.application.dto.PaymentResponse
import rls.local.paymentprocessor.domain.exception.InvalidPaymentException
import rls.local.paymentprocessor.domain.exception.PaymentNotFoundException
import rls.local.paymentprocessor.domain.model.PaymentId
import rls.local.paymentprocessor.domain.repository.PaymentRepository
import rls.local.paymentprocessor.domain.service.PaymentDomainService

@Component
class RefundPaymentUseCase(
    private val paymentRepository: PaymentRepository,
    private val paymentDomainService: PaymentDomainService,
) {
    fun execute(paymentId: String): PaymentResponse {
        val id = PaymentId.from(paymentId)
        val payment =
            paymentRepository.findById(id)
                ?: throw PaymentNotFoundException("Payment not found: $paymentId")

        if (!paymentDomainService.canRefund(payment)) {
            throw InvalidPaymentException("Payment cannot be refunded: ${payment.status}")
        }

        val refundedPayment = payment.refund()
        val updatedPayment = paymentRepository.update(refundedPayment)

        return PaymentResponse(
            id = updatedPayment.id.value.toString(),
            customerId = updatedPayment.customerId,
            amount = updatedPayment.amount.amount,
            method = updatedPayment.method,
            status = updatedPayment.status,
            transactionId = updatedPayment.transactionId,
            createdAt = updatedPayment.createdAt,
            processedAt = updatedPayment.processedAt,
        )
    }
}
