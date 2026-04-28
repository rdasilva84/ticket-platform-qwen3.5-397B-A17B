package rls.local.paymentprocessor.domain.event

import java.time.LocalDateTime
import java.util.UUID

data class DomainEvent<T>(
    val eventId: String,
    val correlationId: String,
    val version: String,
    val timestamp: String,
    val type: String,
    val data: T,
) {
    companion object {
        fun <T> create(
            type: String,
            data: T,
            correlationId: String? = null,
        ): DomainEvent<T> {
            return DomainEvent(
                eventId = UUID.randomUUID().toString(),
                correlationId = correlationId ?: UUID.randomUUID().toString(),
                version = "1.0",
                timestamp = LocalDateTime.now().toString(),
                type = type,
                data = data,
            )
        }
    }
}
