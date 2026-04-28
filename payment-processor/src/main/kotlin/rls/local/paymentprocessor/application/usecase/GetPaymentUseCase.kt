package rls.local.paymentprocessor.application.usecase
import org.springframework.stereotype.Component


import rls.local.paymentprocessor.application.dto.PaymentResponse
import rls.local.paymentprocessor.domain.exception.PaymentNotFoundException
import rls.local.paymentprocessor.domain.model.PaymentId
import rls.local.paymentprocessor.domain.repository.PaymentRepository

@Component
class GetPaymentUseCase(
    private val paymentRepository: PaymentRepository,
) {
    fun execute(paymentId: String): PaymentResponse {
        val id = PaymentId.from(paymentId)
        val payment =
            paymentRepository.findById(id)
                ?: throw PaymentNotFoundException("Payment not found: $paymentId")

        return PaymentResponse(
            id = payment.id.value.toString(),
            customerId = payment.customerId,
            amount = payment.amount.amount,
            method = payment.method,
            status = payment.status,
            transactionId = payment.transactionId,
            createdAt = payment.createdAt,
            processedAt = payment.processedAt,
        )
    }
}
