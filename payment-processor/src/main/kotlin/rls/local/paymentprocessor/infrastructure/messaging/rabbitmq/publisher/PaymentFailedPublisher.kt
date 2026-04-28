package rls.local.paymentprocessor.infrastructure.messaging.rabbitmq.publisher

import org.springframework.amqp.rabbit.core.RabbitTemplate
import org.springframework.stereotype.Component
import rls.local.paymentprocessor.domain.event.DomainEvent
import rls.local.paymentprocessor.domain.event.PaymentFailedData

@Component
class PaymentFailedPublisher(
    private val rabbitTemplate: RabbitTemplate,
) {
    fun publish(event: DomainEvent<PaymentFailedData>) {
        rabbitTemplate.convertAndSend(
            "payment.failed.exchange",
            "payment.failed.routingkey",
            event,
        )
    }
}
