package rls.local.ticketapp.infrastructure.persistence.mongo.document

import org.springframework.data.annotation.Id
import org.springframework.data.mongodb.core.mapping.Document
import java.math.BigDecimal
import java.time.LocalDateTime
import java.util.UUID

@Document(collection = "events")
data class EventDocument(
    @Id
    val id: String,
    val name: String,
    val description: String,
    val venue: String,
    val eventDate: LocalDateTime,
    val totalCapacity: Int,
    val ticketPrice: BigDecimal,
    val ticketsSold: Int,
) {
    companion object {
        fun fromDomain(domain: rls.local.ticketapp.domain.model.Event): EventDocument {
            return EventDocument(
                id = domain.id.value.toString(),
                name = domain.name,
                description = domain.description,
                venue = domain.venue,
                eventDate = domain.eventDate,
                totalCapacity = domain.totalCapacity,
                ticketPrice = domain.ticketPrice.amount,
                ticketsSold = 0,
            )
        }
    }

    fun toDomain(): rls.local.ticketapp.domain.model.Event {
        return rls.local.ticketapp.domain.model.Event(
            id = rls.local.ticketapp.domain.model.EventId(UUID.fromString(id)),
            name = name,
            description = description,
            venue = venue,
            eventDate = eventDate,
            totalCapacity = totalCapacity,
            ticketPrice = rls.local.ticketapp.domain.model.Money(ticketPrice),
            ticketsSold = ticketsSold,
        )
    }
}
