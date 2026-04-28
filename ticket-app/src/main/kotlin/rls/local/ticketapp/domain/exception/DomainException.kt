package rls.local.ticketapp.domain.exception

sealed class DomainException(
    message: String,
) : RuntimeException(message)

class EventNotFoundException(
    message: String,
) : DomainException(message)

class TicketNotFoundException(
    message: String,
) : DomainException(message)

class PurchaseNotFoundException(
    message: String,
) : DomainException(message)

class InsufficientTicketsException(
    message: String,
) : DomainException(message)

class InvalidTicketOperationException(
    message: String,
) : DomainException(message)
