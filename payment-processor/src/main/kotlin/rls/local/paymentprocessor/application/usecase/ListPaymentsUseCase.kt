package rls.local.paymentprocessor.application.usecase
import org.springframework.stereotype.Component


import rls.local.paymentprocessor.application.dto.PaymentResponse
import rls.local.paymentprocessor.domain.repository.PaymentRepository

@Component
class ListPaymentsUseCase(
    private val paymentRepository: PaymentRepository,
) {
    fun execute(): List<PaymentResponse> =
        paymentRepository.findAll().map { payment ->
            PaymentResponse(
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
