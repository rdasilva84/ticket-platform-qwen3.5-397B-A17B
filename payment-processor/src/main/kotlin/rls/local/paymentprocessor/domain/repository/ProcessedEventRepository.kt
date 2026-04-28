package rls.local.paymentprocessor.domain.repository

import rls.local.paymentprocessor.domain.model.ProcessedEvent

interface ProcessedEventRepository {
    fun isEventProcessed(eventId: String): Boolean
    fun markAsProcessing(eventId: String, correlationId: String, eventType: String, processedAt: String): Boolean
    fun markAsProcessed(eventId: String)
    fun markAsFailed(eventId: String)
    fun getEvent(eventId: String): ProcessedEvent?
}
