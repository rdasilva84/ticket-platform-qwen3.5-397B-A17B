package rls.local.paymentprocessor.infrastructure.messaging.rabbitmq.consumer

import org.springframework.amqp.rabbit.annotation.RabbitListener
import org.springframework.stereotype.Component

@Component
class RefundPaymentConsumer {

    @RabbitListener(queues = ["refund.payment.queue"])
    fun consume(message: RefundPaymentRequest) {
        // Processar estorno de pagamento
        println("Refunding payment: ${message.paymentId}")
    }
}

data class RefundPaymentRequest(
    val paymentId: String,
    val reason: String,
)
