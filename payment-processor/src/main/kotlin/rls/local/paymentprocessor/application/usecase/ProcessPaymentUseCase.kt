package rls.local.paymentprocessor.application.usecase
import org.springframework.stereotype.Component


import rls.local.paymentprocessor.application.dto.PaymentResponse
import rls.local.paymentprocessor.application.dto.ProcessPaymentRequest
import rls.local.paymentprocessor.domain.model.Payment
import rls.local.paymentprocessor.domain.model.PaymentId
import rls.local.paymentprocessor.domain.model.PaymentStatus
import rls.local.paymentprocessor.domain.repository.PaymentRepository
import rls.local.paymentprocessor.domain.service.PaymentDomainService
import java.time.LocalDateTime

@Component
class ProcessPaymentUseCase(
    private val paymentRepository: PaymentRepository,
    private val paymentDomainService: PaymentDomainService,
) {
    fun execute(request: ProcessPaymentRequest): PaymentResponse {
        val payment =
            Payment(
                id = PaymentId.generate(),
                customerId = request.customerId,
                amount =
                    rls.local.paymentprocessor.domain.model
                        .Money(request.amount),
                method = request.method,
                status = PaymentStatus.PENDING,
                transactionId = null,
                createdAt = LocalDateTime.now(),
                processedAt = null,
            )

        paymentDomainService.validatePayment(payment)

        val savedPayment = paymentRepository.save(payment)

        val processingPayment = savedPayment.copy(status = PaymentStatus.PROCESSING)
        val updatedPayment = paymentRepository.update(processingPayment)

        return mapToResponse(updatedPayment)
    }

    private fun mapToResponse(payment: Payment): PaymentResponse =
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
