package rls.local.ticketapp.domain.service

import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import rls.local.ticketapp.domain.exception.InsufficientTicketsException
import rls.local.ticketapp.domain.model.*
import java.math.BigDecimal
import java.time.LocalDateTime

class TicketDomainServiceTest {

    private lateinit var ticketDomainService: TicketDomainService

    @BeforeEach
    fun setUp() {
        ticketDomainService = TicketDomainService()
    }

    @Test
    fun `should create tickets successfully`() {
        val event = createTestEvent()
        val customerId = "usr_123"
        val quantity = 2

        val tickets = ticketDomainService.createTickets(event, customerId, quantity)

        assertThat(tickets).hasSize(quantity)
        assertThat(tickets.all { it.purchaserId == customerId }).isTrue()
        assertThat(tickets.all { it.status == TicketStatus.ACTIVE }).isTrue()
        assertThat(tickets.all { it.unitPrice == event.ticketPrice }).isTrue()
    }

    @Test
    fun `should throw exception when not enough tickets available`() {
        val event = createTestEventWithCapacity(1)
        
        assertThatThrownBy { ticketDomainService.createTickets(event, "usr_123", 2) }
            .isInstanceOf(InsufficientTicketsException::class.java)
            .hasMessageContaining("insufficient availability")
    }

    @Test
    fun `should calculate total correctly for tickets`() {
        val event = createTestEvent()
        val quantity = 3
        
        val tickets = ticketDomainService.createTickets(event, "usr_123", quantity)
        val total = tickets.sumOf { it.totalPrice.amount }
        
        assertThat(total).isEqualByComparingTo(event.ticketPrice.amount.multiply(java.math.BigDecimal.valueOf(quantity.toLong())))
    }

    @Test
    fun `should validate ticket availability`() {
        val event = createTestEvent()
        val isAvailable = ticketDomainService.validateTicketAvailability(event, 10)
        assertThat(isAvailable).isTrue()
    }

    @Test
    fun `should return false when tickets not available`() {
        val event = createTestEventWithCapacity(5)
        val isAvailable = ticketDomainService.validateTicketAvailability(event, 10)
        assertThat(isAvailable).isFalse()
    }

    @Test
    fun `should calculate ticket total`() {
        val event = createTestEvent()
        val total = ticketDomainService.calculateTicketTotal(event, 3)
        assertThat(total.amount).isEqualByComparingTo(java.math.BigDecimal("300.00"))
    }

    @Test
    fun `should throw exception when calculating total without availability`() {
        val event = createTestEventWithCapacity(1)
        assertThatThrownBy { ticketDomainService.calculateTicketTotal(event, 5) }
            .isInstanceOf(InsufficientTicketsException::class.java)
    }

    private fun createTestEvent(): Event {
        return Event(
            id = EventId.generate(),
            name = "Test Event",
            description = "Test Description",
            venue = "Test Venue",
            eventDate = LocalDateTime.now().plusDays(30),
            totalCapacity = 100,
            ticketPrice = Money(BigDecimal("100.00"))
        )
    }

    private fun createTestEventWithCapacity(capacity: Int): Event {
        return Event(
            id = EventId.generate(),
            name = "Test Event",
            description = "Test Description",
            venue = "Test Venue",
            eventDate = LocalDateTime.now().plusDays(30),
            totalCapacity = capacity,
            ticketPrice = Money(BigDecimal("100.00"))
        )
    }
}
