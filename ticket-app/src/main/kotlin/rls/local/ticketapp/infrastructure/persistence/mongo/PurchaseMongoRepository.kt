package rls.local.ticketapp.infrastructure.persistence.mongo

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker
import io.github.resilience4j.retry.annotation.Retry
import org.springframework.data.mongodb.core.MongoTemplate
import org.springframework.data.mongodb.core.query.Criteria
import org.springframework.data.mongodb.core.query.Query
import org.springframework.stereotype.Repository
import rls.local.ticketapp.domain.model.EventId
import rls.local.ticketapp.domain.model.Purchase
import rls.local.ticketapp.domain.model.PurchaseId
import rls.local.ticketapp.domain.model.PurchaseStatus
import rls.local.ticketapp.domain.repository.PurchaseRepository
import rls.local.ticketapp.infrastructure.persistence.mongo.document.PurchaseDocument

@Repository
class PurchaseMongoRepository(
    private val mongoTemplate: MongoTemplate,
) : PurchaseRepository {

    @CircuitBreaker(name = "mongoRepository")
    @Retry(name = "mongoRepository")
    override fun findById(id: PurchaseId): Purchase? {
        val query = Query(Criteria.where("id").`is`(id.value.toString()))
        return mongoTemplate.findOne(query, PurchaseDocument::class.java)?.toDomain()
    }

    @CircuitBreaker(name = "mongoRepository")
    @Retry(name = "mongoRepository")
    override fun findByCustomerId(customerId: String): List<Purchase> {
        val query = Query(Criteria.where("customerId").`is`(customerId))
        return mongoTemplate.find(query, PurchaseDocument::class.java).map { it.toDomain() }
    }

    @CircuitBreaker(name = "mongoRepository")
    @Retry(name = "mongoRepository")
    override fun findByEventId(eventId: EventId): List<Purchase> {
        val query = Query(Criteria.where("eventId").`is`(eventId.value.toString()))
        return mongoTemplate.find(query, PurchaseDocument::class.java).map { it.toDomain() }
    }

    @CircuitBreaker(name = "mongoRepository")
    @Retry(name = "mongoRepository")
    override fun save(purchase: Purchase): Purchase {
        val document = PurchaseDocument.fromDomain(purchase)
        return mongoTemplate.save(document).toDomain()
    }

    @CircuitBreaker(name = "mongoRepository")
    @Retry(name = "mongoRepository")
    override fun update(purchase: Purchase): Purchase {
        val document = PurchaseDocument.fromDomain(purchase)
        val query = Query(Criteria.where("id").`is`(purchase.id.value.toString()))
        val update = org.springframework.data.mongodb.core.query.Update()
        update.set("eventId", document.eventId)
        update.set("customerId", document.customerId)
        update.set("totalAmount", document.totalAmount)
        update.set("purchaseDate", document.purchaseDate)
        update.set("status", document.status)
        mongoTemplate.upsert(query, update, PurchaseDocument::class.java)
        return purchase
    }

    @CircuitBreaker(name = "mongoRepository")
    @Retry(name = "mongoRepository")
    override fun delete(id: PurchaseId): Boolean {
        val query = Query(Criteria.where("id").`is`(id.value.toString()))
        val result = mongoTemplate.remove(query, PurchaseDocument::class.java)
        return result.deletedCount > 0
    }

    @CircuitBreaker(name = "mongoRepository")
    @Retry(name = "mongoRepository")
    override fun existsById(id: PurchaseId): Boolean {
        val query = Query(Criteria.where("id").`is`(id.value.toString()))
        return mongoTemplate.exists(query, PurchaseDocument::class.java)
    }

    @CircuitBreaker(name = "mongoRepository")
    @Retry(name = "mongoRepository")
    override fun findAll(): List<Purchase> {
        return mongoTemplate.findAll(PurchaseDocument::class.java).map { it.toDomain() }
    }

    @CircuitBreaker(name = "mongoRepository")
    @Retry(name = "mongoRepository")
    override fun findByStatus(status: PurchaseStatus): List<Purchase> {
        val query = Query(Criteria.where("status").`is`(status.name))
        return mongoTemplate.find(query, PurchaseDocument::class.java).map { it.toDomain() }
    }
}
