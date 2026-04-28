package rls.local.paymentprocessor.infrastructure.config

import org.springframework.amqp.core.*
import org.springframework.amqp.rabbit.connection.ConnectionFactory
import org.springframework.amqp.rabbit.core.RabbitTemplate
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class RabbitMQConfig {

    companion object {
        // Exchanges
        const val TICKET_PURCHASE_REQUESTED_EXCHANGE = "ticket.purchase.requested.exchange"
        const val PAYMENT_APPROVED_EXCHANGE = "payment.approved.exchange"
        const val PAYMENT_FAILED_EXCHANGE = "payment.failed.exchange"
        const val REFUND_PAYMENT_EXCHANGE = "refund.payment.exchange"
        const val PROCESS_PAYMENT_EXCHANGE = "process.payment.exchange"
        
        // Queues
        const val TICKET_PURCHASE_REQUESTED_QUEUE = "ticket.purchase.requested.queue"
        const val PAYMENT_APPROVED_QUEUE = "payment.approved.queue"
        const val PAYMENT_FAILED_QUEUE = "payment.failed.queue"
        const val REFUND_PAYMENT_QUEUE = "refund.payment.queue"
        const val PROCESS_PAYMENT_QUEUE = "process.payment.queue"
        
        // Routing Keys
        const val TICKET_PURCHASE_REQUESTED_ROUTING_KEY = "ticket.purchase.requested.routingkey"
        const val PAYMENT_APPROVED_ROUTING_KEY = "payment.approved.routingkey"
        const val PAYMENT_FAILED_ROUTING_KEY = "payment.failed.routingkey"
        const val REFUND_PAYMENT_ROUTING_KEY = "refund.payment.routingkey"
        const val PROCESS_PAYMENT_ROUTING_KEY = "process.payment.routingkey"
    }

    // Ticket Purchase Requested Exchange (para consumir do ticket-app)
    @Bean
    fun ticketPurchaseRequestedExchange(): DirectExchange {
        return ExchangeBuilder.directExchange(TICKET_PURCHASE_REQUESTED_EXCHANGE)
            .durable(true)
            .build()
    }

    @Bean
    fun ticketPurchaseRequestedQueue(): Queue {
        return QueueBuilder.durable(TICKET_PURCHASE_REQUESTED_QUEUE)
            .build()
    }

    @Bean
    fun ticketPurchaseRequestedBinding(
        ticketPurchaseRequestedQueue: Queue,
        ticketPurchaseRequestedExchange: DirectExchange,
    ): Binding {
        return BindingBuilder.bind(ticketPurchaseRequestedQueue)
            .to(ticketPurchaseRequestedExchange)
            .with(TICKET_PURCHASE_REQUESTED_ROUTING_KEY)
    }

    // Payment Approved Exchange
    @Bean
    fun paymentApprovedExchange(): DirectExchange {
        return ExchangeBuilder.directExchange(PAYMENT_APPROVED_EXCHANGE)
            .durable(true)
            .build()
    }

    @Bean
    fun paymentApprovedQueue(): Queue {
        return QueueBuilder.durable(PAYMENT_APPROVED_QUEUE)
            .build()
    }

    @Bean
    fun paymentApprovedBinding(
        paymentApprovedQueue: Queue,
        paymentApprovedExchange: DirectExchange,
    ): Binding {
        return BindingBuilder.bind(paymentApprovedQueue)
            .to(paymentApprovedExchange)
            .with(PAYMENT_APPROVED_ROUTING_KEY)
    }

    // Payment Failed Exchange
    @Bean
    fun paymentFailedExchange(): DirectExchange {
        return ExchangeBuilder.directExchange(PAYMENT_FAILED_EXCHANGE)
            .durable(true)
            .build()
    }

    @Bean
    fun paymentFailedQueue(): Queue {
        return QueueBuilder.durable(PAYMENT_FAILED_QUEUE)
            .build()
    }

    @Bean
    fun paymentFailedBinding(
        paymentFailedQueue: Queue,
        paymentFailedExchange: DirectExchange,
    ): Binding {
        return BindingBuilder.bind(paymentFailedQueue)
            .to(paymentFailedExchange)
            .with(PAYMENT_FAILED_ROUTING_KEY)
    }

    // Refund Payment Exchange
    @Bean
    fun refundPaymentExchange(): DirectExchange {
        return ExchangeBuilder.directExchange(REFUND_PAYMENT_EXCHANGE)
            .durable(true)
            .build()
    }

    @Bean
    fun refundPaymentQueue(): Queue {
        return QueueBuilder.durable(REFUND_PAYMENT_QUEUE)
            .build()
    }

    @Bean
    fun refundPaymentBinding(
        refundPaymentQueue: Queue,
        refundPaymentExchange: DirectExchange,
    ): Binding {
        return BindingBuilder.bind(refundPaymentQueue)
            .to(refundPaymentExchange)
            .with(REFUND_PAYMENT_ROUTING_KEY)
    }

    // Process Payment Exchange
    @Bean
    fun processPaymentExchange(): DirectExchange {
        return ExchangeBuilder.directExchange(PROCESS_PAYMENT_EXCHANGE)
            .durable(true)
            .build()
    }

    @Bean
    fun processPaymentQueue(): Queue {
        return QueueBuilder.durable(PROCESS_PAYMENT_QUEUE)
            .build()
    }

    @Bean
    fun processPaymentBinding(
        processPaymentQueue: Queue,
        processPaymentExchange: DirectExchange,
    ): Binding {
        return BindingBuilder.bind(processPaymentQueue)
            .to(processPaymentExchange)
            .with(PROCESS_PAYMENT_ROUTING_KEY)
    }

    @Bean
    fun jackson2JsonMessageConverter(): Jackson2JsonMessageConverter {
        return Jackson2JsonMessageConverter()
    }

    @Bean
    fun rabbitTemplate(connectionFactory: ConnectionFactory): RabbitTemplate {
        return RabbitTemplate(connectionFactory).apply {
            messageConverter = jackson2JsonMessageConverter()
        }
    }
}
