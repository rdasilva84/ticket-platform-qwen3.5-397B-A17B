package rls.local.ticketapp.infrastructure.messaging.rabbitmq.consumer

import org.slf4j.LoggerFactory
import org.springframework.amqp.rabbit.annotation.RabbitListener
import org.springframework.stereotype.Component
import rls.local.ticketapp.application.usecase.HandlePaymentFailedUseCase
import rls.local.ticketapp.domain.event.DomainEvent
import rls.local.ticketapp.domain.event.PaymentFailedData
import rls.local.ticketapp.domain.service.IdempotencyService
import rls.local.ticketapp.infrastructure.messaging.rabbitmq.RabbitMQConfig

@Component
class PaymentFailedConsumer(
    private val handlePaymentFailedUseCase: HandlePaymentFailedUseCase,
    private val idempotencyService: IdempotencyService,
) {
    private val log = LoggerFactory.getLogger(javaClass)

    @RabbitListener(queues = [RabbitMQConfig.PAYMENT_FAILED_QUEUE])
    fun consume(event: DomainEvent<PaymentFailedData>) {
        // Verificar idempotência
        if (!idempotencyService.tryStartProcessing(event.eventId, event.correlationId, "PaymentFailed")) {
            log.warn("Event already processed, ignoring duplicate: eventId={}, correlationId={}", event.eventId, event.correlationId)
            return
        }

        try {
            handlePaymentFailedUseCase.execute(event.data, event.correlationId)
            idempotencyService.completeProcessing(event.eventId)
            log.info("Payment failed event processed successfully: eventId={}", event.eventId)
        } catch (e: Exception) {
            idempotencyService.markAsFailed(event.eventId, e.message)
            log.error("Failed to process payment failure: eventId={}, error={}", event.eventId, e.message)
            throw e
        }
    }
}
