package rls.local.ticketapp.infrastructure.persistence.mongo.document

import org.springframework.data.annotation.Id
import org.springframework.data.mongodb.core.mapping.Document
import java.math.BigDecimal
import java.time.LocalDateTime
import java.util.UUID

@Document(collection = "purchases")
data class PurchaseDocument(
    @Id
    val id: String,
    val eventId: String,
    val customerId: String,
    val totalAmount: BigDecimal,
    val purchaseDate: LocalDateTime,
    val status: String,
) {
    companion object {
        fun fromDomain(domain: rls.local.ticketapp.domain.model.Purchase): PurchaseDocument {
            return PurchaseDocument(
                id = domain.id.value.toString(),
                eventId = domain.eventId.value.toString(),
                customerId = domain.customerId,
                totalAmount = domain.totalAmount.amount,
                purchaseDate = domain.purchaseDate,
                status = domain.status.name,
            )
        }
    }

    fun toDomain(): rls.local.ticketapp.domain.model.Purchase {
        return rls.local.ticketapp.domain.model.Purchase(
            id = rls.local.ticketapp.domain.model.PurchaseId(UUID.fromString(id)),
            eventId = rls.local.ticketapp.domain.model.EventId(UUID.fromString(eventId)),
            customerId = customerId,
            tickets = emptyList(),
            totalAmount = rls.local.ticketapp.domain.model.Money(totalAmount),
            purchaseDate = purchaseDate,
            status = rls.local.ticketapp.domain.model.PurchaseStatus.valueOf(status),
        )
    }
}
