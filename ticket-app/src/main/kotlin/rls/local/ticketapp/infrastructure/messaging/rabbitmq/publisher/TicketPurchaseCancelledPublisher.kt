package rls.local.ticketapp.infrastructure.messaging.rabbitmq.publisher

import org.springframework.amqp.rabbit.core.RabbitTemplate
import org.springframework.stereotype.Component
import rls.local.ticketapp.domain.event.DomainEvent
import rls.local.ticketapp.domain.event.TicketPurchaseCancelledData

@Component
class TicketPurchaseCancelledPublisher(
    private val rabbitTemplate: RabbitTemplate,
) {
    fun publish(event: DomainEvent<TicketPurchaseCancelledData>) {
        rabbitTemplate.convertAndSend(
            "ticket.purchase.cancelled.exchange",
            "ticket.purchase.cancelled.routingkey",
            event,
        )
    }
}
