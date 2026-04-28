package rls.local.paymentprocessor.infrastructure.persistence.mongo

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker
import io.github.resilience4j.retry.annotation.Retry
import org.springframework.data.mongodb.core.MongoTemplate
import org.springframework.data.mongodb.core.query.Criteria
import org.springframework.data.mongodb.core.query.Query
import org.springframework.stereotype.Repository
import rls.local.paymentprocessor.domain.model.Payment
import rls.local.paymentprocessor.domain.model.PaymentId
import rls.local.paymentprocessor.domain.model.PaymentStatus
import rls.local.paymentprocessor.domain.repository.PaymentRepository
import rls.local.paymentprocessor.infrastructure.persistence.mongo.document.PaymentDocument

@Repository
class PaymentMongoRepository(
    private val mongoTemplate: MongoTemplate,
) : PaymentRepository {

    @CircuitBreaker(name = "mongoRepository")
    @Retry(name = "mongoRepository")
    override fun findById(id: PaymentId): Payment? {
        val query = Query(Criteria.where("id").`is`(id.value.toString()))
        return mongoTemplate.findOne(query, PaymentDocument::class.java)?.toDomain()
    }

    @CircuitBreaker(name = "mongoRepository")
    @Retry(name = "mongoRepository")
    override fun findByCustomerId(customerId: String): List<Payment> {
        val query = Query(Criteria.where("customerId").`is`(customerId))
        return mongoTemplate.find(query, PaymentDocument::class.java).map { it.toDomain() }
    }

    @CircuitBreaker(name = "mongoRepository")
    @Retry(name = "mongoRepository")
    override fun findByStatus(status: PaymentStatus): List<Payment> {
        val query = Query(Criteria.where("status").`is`(status.name))
        return mongoTemplate.find(query, PaymentDocument::class.java).map { it.toDomain() }
    }

    @CircuitBreaker(name = "mongoRepository")
    @Retry(name = "mongoRepository")
    override fun save(payment: Payment): Payment {
        val document = PaymentDocument.fromDomain(payment)
        return mongoTemplate.save(document).toDomain()
    }

    @CircuitBreaker(name = "mongoRepository")
    @Retry(name = "mongoRepository")
    override fun update(payment: Payment): Payment {
        val document = PaymentDocument.fromDomain(payment)
        val query = Query(Criteria.where("id").`is`(payment.id.value.toString()))
        val update = org.springframework.data.mongodb.core.query.Update()
        update.set("customerId", document.customerId)
        update.set("amount", document.amount)
        update.set("method", document.method)
        update.set("status", document.status)
        update.set("transactionId", document.transactionId)
        update.set("createdAt", document.createdAt)
        update.set("processedAt", document.processedAt)
        mongoTemplate.upsert(query, update, PaymentDocument::class.java)
        return payment
    }

    @CircuitBreaker(name = "mongoRepository")
    @Retry(name = "mongoRepository")
    override fun delete(id: PaymentId): Boolean {
        val query = Query(Criteria.where("id").`is`(id.value.toString()))
        val result = mongoTemplate.remove(query, PaymentDocument::class.java)
        return result.deletedCount > 0
    }

    @CircuitBreaker(name = "mongoRepository")
    @Retry(name = "mongoRepository")
    override fun existsById(id: PaymentId): Boolean {
        val query = Query(Criteria.where("id").`is`(id.value.toString()))
        return mongoTemplate.exists(query, PaymentDocument::class.java)
    }

    @CircuitBreaker(name = "mongoRepository")
    @Retry(name = "mongoRepository")
    override fun findAll(): List<Payment> {
        return mongoTemplate.findAll(PaymentDocument::class.java).map { it.toDomain() }
    }
}
