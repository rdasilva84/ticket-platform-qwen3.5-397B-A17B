package rls.local.ticketapp.infrastructure.persistence.mongo

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker
import io.github.resilience4j.retry.annotation.Retry
import org.springframework.data.mongodb.core.MongoTemplate
import org.springframework.data.mongodb.core.query.Criteria
import org.springframework.data.mongodb.core.query.Query
import org.springframework.stereotype.Repository
import rls.local.ticketapp.domain.model.EventId
import rls.local.ticketapp.domain.model.Ticket
import rls.local.ticketapp.domain.model.TicketId
import rls.local.ticketapp.domain.model.TicketStatus
import rls.local.ticketapp.domain.repository.TicketRepository
import rls.local.ticketapp.infrastructure.persistence.mongo.document.TicketDocument

@Repository
class TicketMongoRepository(
    private val mongoTemplate: MongoTemplate,
) : TicketRepository {

    @CircuitBreaker(name = "mongoRepository")
    @Retry(name = "mongoRepository")
    override fun findById(id: TicketId): Ticket? {
        val query = Query(Criteria.where("id").`is`(id.value.toString()))
        return mongoTemplate.findOne(query, TicketDocument::class.java)?.toDomain()
    }

    @CircuitBreaker(name = "mongoRepository")
    @Retry(name = "mongoRepository")
    override fun findByEventId(eventId: EventId): List<Ticket> {
        val query = Query(Criteria.where("eventId").`is`(eventId.value.toString()))
        return mongoTemplate.find(query, TicketDocument::class.java).map { it.toDomain() }
    }

    @CircuitBreaker(name = "mongoRepository")
    @Retry(name = "mongoRepository")
    override fun findByPurchaserId(purchaserId: String): List<Ticket> {
        val query = Query(Criteria.where("purchaserId").`is`(purchaserId))
        return mongoTemplate.find(query, TicketDocument::class.java).map { it.toDomain() }
    }

    @CircuitBreaker(name = "mongoRepository")
    @Retry(name = "mongoRepository")
    override fun save(ticket: Ticket): Ticket {
        val document = TicketDocument.fromDomain(ticket)
        return mongoTemplate.save(document).toDomain()
    }

    @CircuitBreaker(name = "mongoRepository")
    @Retry(name = "mongoRepository")
    override fun update(ticket: Ticket): Ticket {
        val document = TicketDocument.fromDomain(ticket)
        val query = Query(Criteria.where("id").`is`(ticket.id.value.toString()))
        val update = org.springframework.data.mongodb.core.query.Update()
        update.set("eventId", document.eventId)
        update.set("purchaserId", document.purchaserId)
        update.set("quantity", document.quantity)
        update.set("unitPrice", document.unitPrice)
        update.set("totalPrice", document.totalPrice)
        update.set("purchaseDate", document.purchaseDate)
        update.set("status", document.status)
        mongoTemplate.upsert(query, update, TicketDocument::class.java)
        return ticket
    }

    @CircuitBreaker(name = "mongoRepository")
    @Retry(name = "mongoRepository")
    override fun delete(id: TicketId): Boolean {
        val query = Query(Criteria.where("id").`is`(id.value.toString()))
        val result = mongoTemplate.remove(query, TicketDocument::class.java)
        return result.deletedCount > 0
    }

    @CircuitBreaker(name = "mongoRepository")
    @Retry(name = "mongoRepository")
    override fun existsById(id: TicketId): Boolean {
        val query = Query(Criteria.where("id").`is`(id.value.toString()))
        return mongoTemplate.exists(query, TicketDocument::class.java)
    }

    @CircuitBreaker(name = "mongoRepository")
    @Retry(name = "mongoRepository")
    override fun findAll(): List<Ticket> {
        return mongoTemplate.findAll(TicketDocument::class.java).map { it.toDomain() }
    }

    @CircuitBreaker(name = "mongoRepository")
    @Retry(name = "mongoRepository")
    override fun findByStatus(status: TicketStatus): List<Ticket> {
        val query = Query(Criteria.where("status").`is`(status.name))
        return mongoTemplate.find(query, TicketDocument::class.java).map { it.toDomain() }
    }
}
