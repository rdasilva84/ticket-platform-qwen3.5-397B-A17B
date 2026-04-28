package rls.local.ticketapp.infrastructure.messaging.rabbitmq.publisher

import org.springframework.amqp.rabbit.core.RabbitTemplate
import org.springframework.stereotype.Component
import rls.local.ticketapp.domain.model.Purchase

@Component
class PurchaseCancelledPublisher(
    private val rabbitTemplate: RabbitTemplate,
) {
    fun publish(purchase: Purchase) {
        rabbitTemplate.convertAndSend(
            "purchase.cancelled.exchange",
            "purchase.cancelled.routingkey",
            PurchaseCancelledEvent(
                purchaseId = purchase.id.value.toString(),
                eventId = purchase.eventId.value.toString(),
                customerId = purchase.customerId,
                cancelledAt = java.time.LocalDateTime.now(),
            )
        )
    }
}

data class PurchaseCancelledEvent(
    val purchaseId: String,
    val eventId: String,
    val customerId: String,
    val cancelledAt: java.time.LocalDateTime,
)
