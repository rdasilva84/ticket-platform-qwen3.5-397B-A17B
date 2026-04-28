package rls.local.ticketapp.domain.model

import java.time.LocalDateTime

data class Event(
    val id: EventId,
    val name: String,
    val description: String,
    val venue: String,
    val eventDate: LocalDateTime,
    val totalCapacity: Int,
    val ticketPrice: Money,
    private var ticketsSold: Int = 0,
) {
    init {
        require(name.isNotBlank()) { "Event name cannot be empty" }
        require(venue.isNotBlank()) { "Venue cannot be empty" }
        require(totalCapacity > 0) { "Capacity must be greater than zero" }
        require(eventDate.isAfter(LocalDateTime.now())) { "Event date must be in the future" }
    }

    val availableTickets: Int
        get() = totalCapacity - ticketsSold

    val isSoldOut: Boolean
        get() = availableTickets == 0

    fun hasAvailableTickets(quantity: Int): Boolean {
        require(quantity > 0) { "Quantity must be positive" }
        return availableTickets >= quantity
    }

    fun reserveTickets(quantity: Int): Event {
        require(hasAvailableTickets(quantity)) { "Not enough tickets available" }
        return copy(ticketsSold = ticketsSold + quantity)
    }

    fun releaseTickets(quantity: Int): Event {
        require(quantity > 0 && quantity <= ticketsSold) { "Invalid quantity to release" }
        return copy(ticketsSold = ticketsSold - quantity)
    }

    fun calculateTotalPrice(quantity: Int): Money {
        require(quantity > 0) { "Quantity must be positive" }
        return ticketPrice.multiply(quantity)
    }
}
