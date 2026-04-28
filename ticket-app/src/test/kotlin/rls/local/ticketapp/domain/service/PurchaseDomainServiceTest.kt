package rls.local.ticketapp.domain.service

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import rls.local.ticketapp.domain.model.*
import java.math.BigDecimal
import java.time.LocalDateTime

class PurchaseDomainServiceTest {

    private lateinit var purchaseDomainService: PurchaseDomainService

    @BeforeEach
    fun setUp() {
        purchaseDomainService = PurchaseDomainService()
    }

    @Test
    fun `should create purchase successfully`() {
        val eventId = EventId.generate()
        val customerId = "usr_123"
        val tickets = listOf(
            createTestTicket(eventId, "usr_123"),
            createTestTicket(eventId, "usr_123")
        )
        val purchaseDate = LocalDateTime.now()

        val purchase = purchaseDomainService.createPurchase(eventId, customerId, tickets, purchaseDate)

        assertThat(purchase).isNotNull
        assertThat(purchase.eventId).isEqualTo(eventId)
        assertThat(purchase.customerId).isEqualTo(customerId)
        assertThat(purchase.tickets).containsExactlyElementsOf(tickets)
        assertThat(purchase.purchaseDate).isEqualTo(purchaseDate)
        assertThat(purchase.status).isEqualTo(PurchaseStatus.PENDING)
        assertThat(purchase.totalAmount).isEqualTo(Money(BigDecimal("200.00")))
    }

    @Test
    fun `should create purchase with correct total amount`() {
        val eventId = EventId.generate()
        val customerId = "usr_123"
        val tickets = listOf(
            createTestTicket(eventId, "usr_123", "50.00"),
            createTestTicket(eventId, "usr_123", "75.00")
        )

        val purchase = purchaseDomainService.createPurchase(eventId, customerId, tickets, LocalDateTime.now())

        assertThat(purchase.totalAmount).isEqualTo(Money(BigDecimal("125.00")))
    }

    private fun createTestTicket(eventId: EventId, purchaserId: String, price: String = "100.00"): Ticket {
        val amount = BigDecimal(price)
        return Ticket(
            id = TicketId.generate(),
            eventId = eventId,
            purchaserId = purchaserId,
            quantity = 1,
            unitPrice = Money(amount),
            totalPrice = Money(amount),
            purchaseDate = LocalDateTime.now(),
            status = TicketStatus.ACTIVE
        )
    }
}
