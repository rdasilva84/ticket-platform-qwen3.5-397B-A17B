package rls.local.ticketapp.application.dto

import java.math.BigDecimal
import java.time.LocalDateTime

data class EventResponse(
    val id: String,
    val name: String,
    val description: String,
    val venue: String,
    val eventDate: LocalDateTime,
    val totalCapacity: Int,
    val availableTickets: Int,
    val ticketPrice: BigDecimal,
    val isSoldOut: Boolean,
)
