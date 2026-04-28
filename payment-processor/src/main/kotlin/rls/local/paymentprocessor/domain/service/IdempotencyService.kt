package rls.local.paymentprocessor.domain.service

import rls.local.paymentprocessor.domain.repository.ProcessedEventRepository
import org.springframework.stereotype.Component
import java.time.LocalDateTime

@Component
class IdempotencyService(
    private val processedEventRepository: ProcessedEventRepository,
) {

    fun tryStartProcessing(eventId: String, correlationId: String, eventType: String): Boolean {
        val alreadyProcessed = processedEventRepository.isEventProcessed(eventId)
        if (alreadyProcessed) {
            return false
        }

        val timestamp = LocalDateTime.now().toString()
        return processedEventRepository.markAsProcessing(eventId, correlationId, eventType, timestamp)
    }

    fun completeProcessing(eventId: String) {
        processedEventRepository.markAsProcessed(eventId)
    }

    fun markAsFailed(eventId: String, reason: String?) {
        processedEventRepository.markAsFailed(eventId)
    }
}
