package rls.local.paymentprocessor.infrastructure.messaging.rabbitmq.consumer

import org.springframework.amqp.rabbit.annotation.RabbitListener
import org.springframework.stereotype.Component
import rls.local.paymentprocessor.infrastructure.config.RabbitMQConfig

@Component
class ProcessPaymentConsumer {

    @RabbitListener(queues = [RabbitMQConfig.PROCESS_PAYMENT_QUEUE])
    fun consume(message: ProcessPaymentRequest) {
        // Processar solicitação de pagamento
        println("Processing payment: ${message.paymentId}")
    }
}

data class ProcessPaymentRequest(
    val paymentId: String,
    val customerId: String,
    val amount: java.math.BigDecimal,
)
