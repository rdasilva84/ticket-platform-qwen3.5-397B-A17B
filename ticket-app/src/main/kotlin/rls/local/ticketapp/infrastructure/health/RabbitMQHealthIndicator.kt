package rls.local.ticketapp.infrastructure.health

import org.springframework.amqp.rabbit.core.RabbitTemplate
import org.springframework.boot.actuate.health.Health
import org.springframework.boot.actuate.health.HealthIndicator
import org.springframework.stereotype.Component

@Component
class RabbitMQHealthIndicator(
    private val rabbitTemplate: RabbitTemplate,
) : HealthIndicator {

    override fun health(): Health {
        return try {
            rabbitTemplate.execute { _ ->
                Health.up()
                    .withDetail("broker", "RabbitMQ")
                    .withDetail("status", "connected")
                    .build()
            } ?: Health.down()
                .withDetail("broker", "RabbitMQ")
                .withDetail("error", "Connection failed")
                .build()
        } catch (e: Exception) {
            Health.down()
                .withDetail("broker", "RabbitMQ")
                .withDetail("error", e.message)
                .withException(e)
                .build()
        }
    }
}
