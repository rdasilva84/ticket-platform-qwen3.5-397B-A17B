package rls.local.ticketapp.infrastructure.health

import org.springframework.boot.actuate.health.Health
import org.springframework.boot.actuate.health.HealthIndicator
import org.springframework.data.redis.core.RedisTemplate
import org.springframework.stereotype.Component

@Component
class RedisHealthIndicator(
    private val redisTemplate: RedisTemplate<String, Any>,
) : HealthIndicator {

    override fun health(): Health {
        return try {
            redisTemplate.connectionFactory?.connection?.ping()
            Health.up()
                .withDetail("cache", "Redis")
                .withDetail("status", "connected")
                .build()
        } catch (e: Exception) {
            Health.down()
                .withDetail("cache", "Redis")
                .withDetail("error", e.message)
                .withException(e)
                .build()
        }
    }
}
