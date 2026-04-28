package rls.local.paymentprocessor.application.usecase

import rls.local.paymentprocessor.domain.event.DomainEvent
import rls.local.paymentprocessor.domain.event.PaymentApprovedData
import rls.local.paymentprocessor.domain.event.PaymentFailedData
import rls.local.paymentprocessor.domain.event.TicketPurchaseRequestedData
import rls.local.paymentprocessor.domain.model.Payment
import rls.local.paymentprocessor.domain.model.PaymentId
import rls.local.paymentprocessor.domain.model.PaymentMethod
import rls.local.paymentprocessor.domain.model.PaymentStatus
import rls.local.paymentprocessor.domain.repository.PaymentRepository
import rls.local.paymentprocessor.domain.service.PaymentDomainService
import rls.local.paymentprocessor.infrastructure.messaging.rabbitmq.publisher.PaymentApprovedPublisher
import rls.local.paymentprocessor.infrastructure.messaging.rabbitmq.publisher.PaymentFailedPublisher
import org.springframework.stereotype.Component
import java.time.LocalDateTime

@Component
class HandleTicketPurchaseRequestedUseCase(
    private val paymentRepository: PaymentRepository,
    private val paymentDomainService: PaymentDomainService,
    private val paymentApprovedPublisher: PaymentApprovedPublisher,
    private val paymentFailedPublisher: PaymentFailedPublisher,
) {

    fun execute(data: TicketPurchaseRequestedData, correlationId: String) {
        try {
            // Criar pagamento em estado PENDING
            val payment = Payment(
                id = PaymentId.generate(),
                customerId = data.customerId,
                amount = rls.local.paymentprocessor.domain.model.Money(data.amount),
                method = PaymentMethod.CREDIT_CARD,
                status = PaymentStatus.PENDING,
                transactionId = null,
                createdAt = LocalDateTime.now(),
                processedAt = null,
            )

            val savedPayment = paymentRepository.save(payment)

            // Processar pagamento (simulação)
            val paymentApproved = processPayment(savedPayment, data)

            if (paymentApproved) {
                // Publicar PaymentApproved
                val approvedData = PaymentApprovedData(
                    purchaseId = data.purchaseId,
                    paymentId = savedPayment.id.value.toString(),
                    transactionId = "TXN-${System.currentTimeMillis()}",
                    amount = data.amount,
                    status = "APPROVED",
                )

                val event = DomainEvent.create(
                    type = "PaymentApproved",
                    data = approvedData,
                    correlationId = correlationId,
                )

                paymentApprovedPublisher.publish(event)
            } else {
                // Publicar PaymentFailed
                val failedData = PaymentFailedData(
                    purchaseId = data.purchaseId,
                    paymentId = savedPayment.id.value.toString(),
                    reason = "PAYMENT_DECLINED",
                    amount = data.amount,
                    status = "FAILED",
                )

                val event = DomainEvent.create(
                    type = "PaymentFailed",
                    data = failedData,
                    correlationId = correlationId,
                )

                paymentFailedPublisher.publish(event)
            }
        } catch (e: Exception) {
            // Publicar PaymentFailed em caso de erro
            val failedData = PaymentFailedData(
                purchaseId = data.purchaseId,
                paymentId = "UNKNOWN",
                reason = "PROCESSING_ERROR: ${e.message}",
                amount = data.amount,
                status = "FAILED",
            )

            val event = DomainEvent.create(
                type = "PaymentFailed",
                data = failedData,
                correlationId = correlationId,
            )

            paymentFailedPublisher.publish(event)
        }
    }

    private fun processPayment(payment: Payment, data: TicketPurchaseRequestedData): Boolean {
        // Simular processamento de pagamento
        // Na prática, aqui seria integrada com gateway de pagamento externo
        return paymentDomainService.canProcess(payment)
    }
}
