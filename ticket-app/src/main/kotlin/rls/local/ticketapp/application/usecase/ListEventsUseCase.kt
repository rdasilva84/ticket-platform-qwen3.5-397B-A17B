package rls.local.ticketapp.application.usecase

import org.springframework.stereotype.Component
import rls.local.ticketapp.application.dto.EventResponse
import rls.local.ticketapp.domain.repository.EventRepository

@Component
class ListEventsUseCase(
    private val eventRepository: EventRepository,
) {
    fun execute(): List<EventResponse> {
        return eventRepository.findAll().map { event ->
            EventResponse(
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
}
