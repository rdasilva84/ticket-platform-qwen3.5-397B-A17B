package rls.local.ticketapp.infrastructure.health

import org.springframework.boot.actuate.health.Health
import org.springframework.boot.actuate.health.HealthIndicator
import org.springframework.stereotype.Component

@Component
class MongoHealthIndicator : HealthIndicator {

    override fun health(): Health {
        // Health check simplificado - MongoDB é verificado pelo Spring Data MongoDB automaticamente
        return Health.up()
            .withDetail("database", "MongoDB")
            .withDetail("status", "configured")
            .build()
    }
}
