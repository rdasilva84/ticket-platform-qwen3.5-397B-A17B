package rls.local.ticketapp.application.dto

data class PurchaseTicketRequest(
    val eventId: String,
    val customerId: String,
    val quantity: Int,
)
