package rls.local.ticketapp.infrastructure.persistence.mongo.document

import org.springframework.data.annotation.Id
import org.springframework.data.mongodb.core.mapping.Document
import java.math.BigDecimal
import java.time.LocalDateTime
import java.util.UUID

@Document(collection = "tickets")
data class TicketDocument(
    @Id
    val id: String,
    val eventId: String,
    val purchaserId: String,
    val quantity: Int,
    val unitPrice: BigDecimal,
    val totalPrice: BigDecimal,
    val purchaseDate: LocalDateTime,
    val status: String,
) {
    companion object {
        fun fromDomain(domain: rls.local.ticketapp.domain.model.Ticket): TicketDocument {
            return TicketDocument(
                id = domain.id.value.toString(),
                eventId = domain.eventId.value.toString(),
                purchaserId = domain.purchaserId,
                quantity = domain.quantity,
                unitPrice = domain.unitPrice.amount,
                totalPrice = domain.totalPrice.amount,
                purchaseDate = domain.purchaseDate,
                status = domain.status.name,
            )
        }
    }

    fun toDomain(): rls.local.ticketapp.domain.model.Ticket {
        return rls.local.ticketapp.domain.model.Ticket(
            id = rls.local.ticketapp.domain.model.TicketId(UUID.fromString(id)),
            eventId = rls.local.ticketapp.domain.model.EventId(UUID.fromString(eventId)),
            purchaserId = purchaserId,
            quantity = quantity,
            unitPrice = rls.local.ticketapp.domain.model.Money(unitPrice),
            totalPrice = rls.local.ticketapp.domain.model.Money(totalPrice),
            purchaseDate = purchaseDate,
            status = rls.local.ticketapp.domain.model.TicketStatus.valueOf(status),
        )
    }
}
