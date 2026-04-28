package rls.local.paymentprocessor.infrastructure.persistence.mongo

import org.springframework.data.mongodb.core.MongoTemplate
import org.springframework.data.mongodb.core.query.Criteria
import org.springframework.data.mongodb.core.query.Query
import org.springframework.stereotype.Repository
import rls.local.paymentprocessor.domain.model.EventStatus
import rls.local.paymentprocessor.domain.model.ProcessedEvent
import rls.local.paymentprocessor.domain.repository.ProcessedEventRepository
import rls.local.paymentprocessor.infrastructure.persistence.mongo.document.ProcessedEventDocument
import java.util.Date

@Repository
class ProcessedEventMongoRepository(
    private val mongoTemplate: MongoTemplate,
) : ProcessedEventRepository {

    override fun isEventProcessed(eventId: String): Boolean {
        val query = Query(Criteria.where("id").`is`(eventId))
        return mongoTemplate.exists(query, ProcessedEventDocument::class.java)
    }

    override fun markAsProcessing(eventId: String, correlationId: String, eventType: String, processedAt: String): Boolean {
        try {
            val document = ProcessedEventDocument(
                id = eventId,
                correlationId = correlationId,
                eventType = eventType,
                processedAt = processedAt,
                status = EventStatus.PROCESSING.name,
                expiresAt = Date(System.currentTimeMillis() + 86400000),
            )
            mongoTemplate.insert(document)
            return true
        } catch (e: org.springframework.dao.DuplicateKeyException) {
            return false
        }
    }

    override fun markAsProcessed(eventId: String) {
        val query = Query(Criteria.where("id").`is`(eventId))
        val update = org.springframework.data.mongodb.core.query.Update()
        update.set("status", EventStatus.PROCESSED.name)
        mongoTemplate.updateFirst(query, update, ProcessedEventDocument::class.java)
    }

    override fun markAsFailed(eventId: String) {
        val query = Query(Criteria.where("id").`is`(eventId))
        val update = org.springframework.data.mongodb.core.query.Update()
        update.set("status", EventStatus.FAILED.name)
        mongoTemplate.updateFirst(query, update, ProcessedEventDocument::class.java)
    }

    override fun getEvent(eventId: String): ProcessedEvent? {
        val query = Query(Criteria.where("id").`is`(eventId))
        val document = mongoTemplate.findOne(query, ProcessedEventDocument::class.java)
        return document?.let {
            ProcessedEvent(
                eventId = it.id,
                correlationId = it.correlationId,
                eventType = it.eventType,
                processedAt = it.processedAt,
                status = EventStatus.valueOf(it.status),
            )
        }
    }
}
