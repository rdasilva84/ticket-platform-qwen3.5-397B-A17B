package rls.local.paymentprocessor.infrastructure.messaging.rabbitmq.publisher

import org.springframework.amqp.rabbit.core.RabbitTemplate
import org.springframework.stereotype.Component
import rls.local.paymentprocessor.domain.event.DomainEvent
import rls.local.paymentprocessor.domain.event.PaymentApprovedData

@Component
class PaymentApprovedPublisher(
    private val rabbitTemplate: RabbitTemplate,
) {
    fun publish(event: DomainEvent<PaymentApprovedData>) {
        rabbitTemplate.convertAndSend(
            "payment.approved.exchange",
            "payment.approved.routingkey",
            event,
        )
    }
}
