package rls.local.ticketapp.infrastructure.persistence.mongo

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker
import io.github.resilience4j.retry.annotation.Retry
import org.springframework.data.mongodb.core.MongoTemplate
import org.springframework.data.mongodb.core.query.Criteria
import org.springframework.data.mongodb.core.query.Query
import org.springframework.stereotype.Repository
import rls.local.ticketapp.domain.model.Event
import rls.local.ticketapp.domain.model.EventId
import rls.local.ticketapp.domain.repository.EventRepository
import rls.local.ticketapp.infrastructure.persistence.mongo.document.EventDocument
import java.time.LocalDateTime

@Repository
class EventMongoRepository(
    private val mongoTemplate: MongoTemplate,
) : EventRepository {

    @CircuitBreaker(name = "mongoRepository")
    @Retry(name = "mongoRepository")
    override fun findById(id: EventId): Event? {
        val query = Query(Criteria.where("id").`is`(id.value.toString()))
        return mongoTemplate.findOne(query, EventDocument::class.java)?.toDomain()
    }

    @CircuitBreaker(name = "mongoRepository")
    @Retry(name = "mongoRepository")
    override fun findByName(name: String): Event? {
        val query = Query(Criteria.where("name").`is`(name))
        return mongoTemplate.findOne(query, EventDocument::class.java)?.toDomain()
    }

    @CircuitBreaker(name = "mongoRepository")
    @Retry(name = "mongoRepository")
    override fun save(event: Event): Event {
        val document = EventDocument.fromDomain(event)
        return mongoTemplate.save(document).toDomain()
    }

    @CircuitBreaker(name = "mongoRepository")
    @Retry(name = "mongoRepository")
    override fun update(event: Event): Event {
        val document = EventDocument.fromDomain(event)
        val query = Query(Criteria.where("id").`is`(event.id.value.toString()))
        val update = org.springframework.data.mongodb.core.query.Update()
        update.set("name", document.name)
        update.set("description", document.description)
        update.set("venue", document.venue)
        update.set("eventDate", document.eventDate)
        update.set("totalCapacity", document.totalCapacity)
        update.set("ticketPrice", document.ticketPrice)
        update.set("ticketsSold", document.ticketsSold)
        mongoTemplate.upsert(query, update, EventDocument::class.java)
        return event
    }

    @CircuitBreaker(name = "mongoRepository")
    @Retry(name = "mongoRepository")
    override fun delete(id: EventId): Boolean {
        val query = Query(Criteria.where("id").`is`(id.value.toString()))
        val result = mongoTemplate.remove(query, EventDocument::class.java)
        return result.deletedCount > 0
    }

    @CircuitBreaker(name = "mongoRepository")
    @Retry(name = "mongoRepository")
    override fun existsById(id: EventId): Boolean {
        val query = Query(Criteria.where("id").`is`(id.value.toString()))
        return mongoTemplate.exists(query, EventDocument::class.java)
    }

    @CircuitBreaker(name = "mongoRepository")
    @Retry(name = "mongoRepository")
    override fun findAll(): List<Event> {
        return mongoTemplate.findAll(EventDocument::class.java).map { it.toDomain() }
    }

    @CircuitBreaker(name = "mongoRepository")
    @Retry(name = "mongoRepository")
    override fun findByDateRange(startDate: LocalDateTime, endDate: LocalDateTime): List<Event> {
        val query = Query(Criteria.where("eventDate").gte(startDate).lte(endDate))
        return mongoTemplate.find(query, EventDocument::class.java).map { it.toDomain() }
    }
}
