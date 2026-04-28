package rls.local.paymentprocessor.infrastructure.messaging.rabbitmq.consumer

import org.slf4j.LoggerFactory
import org.springframework.amqp.rabbit.annotation.RabbitListener
import org.springframework.stereotype.Component
import rls.local.paymentprocessor.application.usecase.HandleTicketPurchaseRequestedUseCase
import rls.local.paymentprocessor.domain.event.DomainEvent
import rls.local.paymentprocessor.domain.event.TicketPurchaseRequestedData
import rls.local.paymentprocessor.domain.service.IdempotencyService

@Component
class TicketPurchaseRequestedConsumer(
    private val handleTicketPurchaseRequestedUseCase: HandleTicketPurchaseRequestedUseCase,
    private val idempotencyService: IdempotencyService,
) {
    private val log = LoggerFactory.getLogger(javaClass)

    @RabbitListener(queues = ["ticket.purchase.requested.queue"])
    fun consume(event: DomainEvent<TicketPurchaseRequestedData>) {
        // Verificar idempotência
        if (!idempotencyService.tryStartProcessing(event.eventId, event.correlationId, "TicketPurchaseRequested")) {
            log.warn("Event already processed, ignoring duplicate: eventId={}, correlationId={}", event.eventId, event.correlationId)
            return
        }

        try {
            handleTicketPurchaseRequestedUseCase.execute(event.data, event.correlationId)
            idempotencyService.completeProcessing(event.eventId)
            log.info("Ticket purchase request processed successfully: eventId={}", event.eventId)
        } catch (e: Exception) {
            idempotencyService.markAsFailed(event.eventId, e.message)
            log.error("Failed to process ticket purchase request: eventId={}, error={}", event.eventId, e.message)
            throw e
        }
    }
}
