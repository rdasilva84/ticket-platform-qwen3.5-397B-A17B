package rls.local.ticketapp.infrastructure.messaging.rabbitmq.publisher

import org.springframework.amqp.rabbit.core.RabbitTemplate
import org.springframework.stereotype.Component
import rls.local.ticketapp.domain.model.Purchase

@Component
class PurchaseConfirmedPublisher(
    private val rabbitTemplate: RabbitTemplate,
) {
    fun publish(purchase: Purchase) {
        rabbitTemplate.convertAndSend(
            "purchase.confirmed.exchange",
            "purchase.confirmed.routingkey",
            PurchaseConfirmedEvent(
                purchaseId = purchase.id.value.toString(),
                eventId = purchase.eventId.value.toString(),
                customerId = purchase.customerId,
                confirmedAt = java.time.LocalDateTime.now(),
            )
        )
    }
}

data class PurchaseConfirmedEvent(
    val purchaseId: String,
    val eventId: String,
    val customerId: String,
    val confirmedAt: java.time.LocalDateTime,
)
