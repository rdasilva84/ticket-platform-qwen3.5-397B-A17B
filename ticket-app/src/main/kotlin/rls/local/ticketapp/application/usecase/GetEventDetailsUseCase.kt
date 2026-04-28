package rls.local.ticketapp.application.usecase

import org.springframework.stereotype.Component
import rls.local.ticketapp.application.dto.EventResponse
import rls.local.ticketapp.domain.exception.EventNotFoundException
import rls.local.ticketapp.domain.model.EventId
import rls.local.ticketapp.domain.repository.EventRepository

@Component
class GetEventDetailsUseCase(
    private val eventRepository: EventRepository,
) {
    fun execute(eventId: String): EventResponse {
        val event = eventRepository.findById(EventId.from(eventId))
            ?: throw EventNotFoundException("Event not found: $eventId")

        return EventResponse(
            id = event.id.value.toString(),
            name = event.name,
            description = event.description,
            venue = event.venue,
            eventDate = event.eventDate,
            totalCapacity = event.totalCapacity,
            availableTickets = event.availableTickets,
            ticketPrice = event.ticketPrice.amount,
            isSoldOut = event.isSoldOut,
        )
    }
}
