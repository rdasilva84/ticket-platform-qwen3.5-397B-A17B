package rls.local.ticketapp.infrastructure.messaging.rabbitmq

import org.springframework.amqp.core.*
import org.springframework.amqp.rabbit.connection.ConnectionFactory
import org.springframework.amqp.rabbit.core.RabbitTemplate
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter
import org.springframework.amqp.support.converter.MessageConverter
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class RabbitMQConfig {

    companion object {
        // Exchange
        const val PAYMENT_EXCHANGE = "payment.exchange"
        
        // Queues
        const val PAYMENT_PROCESSED_QUEUE = "payment.processed.queue"
        const val PAYMENT_FAILED_QUEUE = "payment.failed.queue"
        const val TICKET_PURCHASE_REQUESTED_QUEUE = "ticket.purchase.requested.queue"
        
        // Routing Keys
        const val PAYMENT_PROCESSED_ROUTING_KEY = "payment.processed.routing.key"
        const val PAYMENT_FAILED_ROUTING_KEY = "payment.failed.routing.key"
        const val TICKET_PURCHASE_REQUESTED_ROUTING_KEY = "ticket.purchase.requested.routing.key"
    }

    @Bean
    fun paymentExchange(): DirectExchange {
        return ExchangeBuilder.directExchange(PAYMENT_EXCHANGE)
            .durable(true)
            .build()
    }

    @Bean
    fun paymentProcessedQueue(): Queue {
        return QueueBuilder.durable(PAYMENT_PROCESSED_QUEUE)
            .build()
    }

    @Bean
    fun paymentFailedQueue(): Queue {
        return QueueBuilder.durable(PAYMENT_FAILED_QUEUE)
            .build()
    }

    @Bean
    fun ticketPurchaseRequestedQueue(): Queue {
        return QueueBuilder.durable(TICKET_PURCHASE_REQUESTED_QUEUE)
            .build()
    }

    @Bean
    fun paymentProcessedBinding(
        paymentProcessedQueue: Queue,
        paymentExchange: DirectExchange
    ): Binding {
        return BindingBuilder.bind(paymentProcessedQueue)
            .to(paymentExchange)
            .with(PAYMENT_PROCESSED_ROUTING_KEY)
    }

    @Bean
    fun paymentFailedBinding(
        paymentFailedQueue: Queue,
        paymentExchange: DirectExchange
    ): Binding {
        return BindingBuilder.bind(paymentFailedQueue)
            .to(paymentExchange)
            .with(PAYMENT_FAILED_ROUTING_KEY)
    }

    @Bean
    fun ticketPurchaseRequestedBinding(
        ticketPurchaseRequestedQueue: Queue,
        paymentExchange: DirectExchange
    ): Binding {
        return BindingBuilder.bind(ticketPurchaseRequestedQueue)
            .to(paymentExchange)
            .with(TICKET_PURCHASE_REQUESTED_ROUTING_KEY)
    }

    @Bean
    fun messageConverter(): MessageConverter {
        return Jackson2JsonMessageConverter()
    }

    @Bean
    fun rabbitTemplate(connectionFactory: ConnectionFactory): RabbitTemplate {
        val rabbitTemplate = RabbitTemplate(connectionFactory)
        rabbitTemplate.messageConverter = messageConverter()
        return rabbitTemplate
    }
}
