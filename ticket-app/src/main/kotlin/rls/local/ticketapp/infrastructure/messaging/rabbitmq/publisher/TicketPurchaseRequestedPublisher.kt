package rls.local.ticketapp.infrastructure.messaging.rabbitmq.publisher

import org.springframework.amqp.rabbit.core.RabbitTemplate
import org.springframework.stereotype.Component
import rls.local.ticketapp.domain.event.DomainEvent
import rls.local.ticketapp.domain.event.TicketPurchaseRequestedData
import rls.local.ticketapp.infrastructure.messaging.rabbitmq.RabbitMQConfig

@Component
class TicketPurchaseRequestedPublisher(
    private val rabbitTemplate: RabbitTemplate,
) {
    fun publish(event: DomainEvent<TicketPurchaseRequestedData>) {
        rabbitTemplate.convertAndSend(
            RabbitMQConfig.PAYMENT_EXCHANGE,
            RabbitMQConfig.TICKET_PURCHASE_REQUESTED_ROUTING_KEY,
            event,
        )
    }
}
