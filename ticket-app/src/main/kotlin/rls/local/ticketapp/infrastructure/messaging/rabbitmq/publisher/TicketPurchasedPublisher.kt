package rls.local.ticketapp.infrastructure.messaging.rabbitmq.publisher

import org.springframework.amqp.rabbit.core.RabbitTemplate
import org.springframework.stereotype.Component
import rls.local.ticketapp.domain.event.DomainEvent
import rls.local.ticketapp.domain.event.TicketPurchasedData

@Component
class TicketPurchasedPublisher(
    private val rabbitTemplate: RabbitTemplate,
) {
    fun publish(event: DomainEvent<TicketPurchasedData>) {
        rabbitTemplate.convertAndSend(
            "ticket.purchased.exchange",
            "ticket.purchased.routingkey",
            event,
        )
    }
}
