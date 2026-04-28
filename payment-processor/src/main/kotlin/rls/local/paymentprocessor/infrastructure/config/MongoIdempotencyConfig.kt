package rls.local.paymentprocessor.infrastructure.config

import org.springframework.boot.context.event.ApplicationReadyEvent
import org.springframework.context.annotation.Configuration
import org.springframework.context.event.EventListener
import org.springframework.data.mongodb.core.MongoTemplate

@Configuration
class MongoIdempotencyConfig(
    private val mongoTemplate: MongoTemplate,
) {

    @EventListener(ApplicationReadyEvent::class)
    fun createIndexes() {
        // TTL index é criado automaticamente pelo Spring Data MongoDB com @Indexed
        // Esta configuração é apenas para referência futura
    }
}
