package rls.local.paymentprocessor.infrastructure.persistence.mongo.document

import org.springframework.data.annotation.Id
import org.springframework.data.mongodb.core.mapping.Document
import java.math.BigDecimal
import java.time.LocalDateTime
import java.util.UUID

@Document(collection = "payments")
data class PaymentDocument(
    @Id
    val id: String,
    val customerId: String,
    val amount: BigDecimal,
    val method: String,
    val status: String,
    val transactionId: String?,
    val createdAt: LocalDateTime,
    val processedAt: LocalDateTime?,
) {
    companion object {
        fun fromDomain(domain: rls.local.paymentprocessor.domain.model.Payment): PaymentDocument {
            return PaymentDocument(
                id = domain.id.value.toString(),
                customerId = domain.customerId,
                amount = domain.amount.amount,
                method = domain.method.name,
                status = domain.status.name,
                transactionId = domain.transactionId,
                createdAt = domain.createdAt,
                processedAt = domain.processedAt,
            )
        }
    }

    fun toDomain(): rls.local.paymentprocessor.domain.model.Payment {
        return rls.local.paymentprocessor.domain.model.Payment(
            id = rls.local.paymentprocessor.domain.model.PaymentId(UUID.fromString(id)),
            customerId = customerId,
            amount = rls.local.paymentprocessor.domain.model.Money(amount),
            method = rls.local.paymentprocessor.domain.model.PaymentMethod.valueOf(method),
            status = rls.local.paymentprocessor.domain.model.PaymentStatus.valueOf(status),
            transactionId = transactionId,
            createdAt = createdAt,
            processedAt = processedAt,
        )
    }
}
