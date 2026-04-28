package rls.local.ticketapp.infrastructure.messaging.rabbitmq.consumer

import org.springframework.amqp.rabbit.annotation.RabbitListener
import org.springframework.stereotype.Component
import rls.local.ticketapp.infrastructure.messaging.rabbitmq.RabbitMQConfig

@Component
class PaymentProcessedConsumer {

    @RabbitListener(queues = [RabbitMQConfig.PAYMENT_PROCESSED_QUEUE])
    fun consume(message: PaymentProcessedEvent) {
        // Processar confirmação de pagamento recebido
        println("Payment processed: ${message.paymentId}")
    }
}

data class PaymentProcessedEvent(
    val paymentId: String,
    val purchaseId: String,
    val status: String,
)
