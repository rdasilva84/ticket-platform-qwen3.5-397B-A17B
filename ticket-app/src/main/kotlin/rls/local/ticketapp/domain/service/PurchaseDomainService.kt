package rls.local.ticketapp.domain.service

import org.springframework.stereotype.Component
import rls.local.ticketapp.domain.exception.InvalidTicketOperationException
import rls.local.ticketapp.domain.model.EventId
import rls.local.ticketapp.domain.model.Money
import rls.local.ticketapp.domain.model.Purchase
import rls.local.ticketapp.domain.model.PurchaseId
import rls.local.ticketapp.domain.model.PurchaseStatus
import rls.local.ticketapp.domain.model.Ticket
import java.time.LocalDateTime

@Component
class PurchaseDomainService {
    fun createPurchase(
        eventId: EventId,
        customerId: String,
        tickets: List<Ticket>,
        purchaseDate: LocalDateTime,
    ): Purchase {
        require(tickets.isNotEmpty()) { "Purchase must have at least one ticket" }
        require(tickets.all { it.eventId == eventId }) { "All tickets must belong to the same event" }
        require(tickets.all { it.purchaserId == customerId }) { "All tickets must have the same purchaser" }

        val totalAmount: Money =
            tickets.fold(Money.ZERO) { acc, ticket ->
                acc.add(ticket.totalPrice)
            }

        return Purchase(
            id = PurchaseId.generate(),
            eventId = eventId,
            customerId = customerId,
            tickets = tickets,
            totalAmount = totalAmount,
            purchaseDate = purchaseDate,
            status = PurchaseStatus.PENDING,
        )
    }

    fun confirmPurchase(purchase: Purchase): Purchase {
        if (purchase.status != PurchaseStatus.PENDING) {
            throw InvalidTicketOperationException("Cannot confirm purchase with status: ${purchase.status}")
        }
        return purchase.confirm()
    }

    fun cancelPurchase(purchase: Purchase): Purchase {
        if (purchase.status != PurchaseStatus.PENDING && purchase.status != PurchaseStatus.CONFIRMED) {
            throw InvalidTicketOperationException("Cannot cancel purchase with status: ${purchase.status}")
        }
        return purchase.cancel()
    }

    fun refundPurchase(purchase: Purchase): Purchase {
        if (purchase.status != PurchaseStatus.CONFIRMED && purchase.status != PurchaseStatus.CANCELLED) {
            throw InvalidTicketOperationException("Cannot refund purchase with status: ${purchase.status}")
        }
        return purchase.refund()
    }

    fun calculateRefundAmount(purchase: Purchase): Money =
        when (purchase.status) {
            PurchaseStatus.PENDING, PurchaseStatus.CONFIRMED -> purchase.totalAmount
            PurchaseStatus.CANCELLED -> Money.ZERO
            PurchaseStatus.REFUNDED -> Money.ZERO
        }
}
