package rls.local.ticketapp.domain.model

data class ProcessedEvent(
    val eventId: String,
    val correlationId: String,
    val eventType: String,
    val processedAt: String,
    val status: EventStatus,
)

enum class EventStatus {
    PROCESSED,
    PROCESSING,
    FAILED
}
