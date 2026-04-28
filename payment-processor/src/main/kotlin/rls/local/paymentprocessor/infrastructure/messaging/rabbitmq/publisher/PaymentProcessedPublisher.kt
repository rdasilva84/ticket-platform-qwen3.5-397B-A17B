package rls.local.paymentprocessor.infrastructure.messaging.rabbitmq.publisher

import org.springframework.amqp.rabbit.core.RabbitTemplate
import org.springframework.stereotype.Component
import rls.local.paymentprocessor.domain.model.Payment

@Component
class PaymentProcessedPublisher(
    private val rabbitTemplate: RabbitTemplate,
) {
    fun publish(payment: Payment) {
        rabbitTemplate.convertAndSend(
            "payment.processed.exchange",
            "payment.processed.routingkey",
            PaymentProcessedEvent(
                paymentId = payment.id.value.toString(),
                customerId = payment.customerId,
                amount = payment.amount.amount,
                status = payment.status.name,
                processedAt = payment.processedAt,
            )
        )
    }
}

data class PaymentProcessedEvent(
    val paymentId: String,
    val customerId: String,
    val amount: java.math.BigDecimal,
    val status: String,
    val processedAt: java.time.LocalDateTime?,
)
