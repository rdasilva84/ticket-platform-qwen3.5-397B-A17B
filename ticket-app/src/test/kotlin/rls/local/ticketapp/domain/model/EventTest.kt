package rls.local.ticketapp.domain.model

import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import java.math.BigDecimal
import java.time.LocalDateTime

class EventTest {

    private lateinit var event: Event

    @BeforeEach
    fun setUp() {
        event = Event(
            id = EventId.generate(),
            name = "Test Event",
            description = "Test Description",
            venue = "Test Venue",
            eventDate = LocalDateTime.now().plusDays(30),
            totalCapacity = 100,
            ticketPrice = Money(BigDecimal("100.00"))
        )
    }

    @Test
    fun `should reserve tickets successfully`() {
        val quantityToReserve = 5
        val updatedEvent = event.reserveTickets(quantityToReserve)
        assertThat(updatedEvent.availableTickets).isEqualTo(95)
    }

    @Test
    fun `should release tickets successfully`() {
        event = event.reserveTickets(5)
        val updatedEvent = event.releaseTickets(3)
        assertThat(updatedEvent.availableTickets).isEqualTo(98)
    }

    @Test
    fun `should check if event has available tickets`() {
        event = event.reserveTickets(95)
        assertThat(event.hasAvailableTickets(5)).isTrue()
        assertThat(event.hasAvailableTickets(6)).isFalse()
    }

    @Test
    fun `should calculate available tickets correctly`() {
        event = event.reserveTickets(30)
        assertThat(event.availableTickets).isEqualTo(70)
    }

    @Test
    fun `should create event with all tickets available by default`() {
        assertThat(event.availableTickets).isEqualTo(100)
    }

    @Test
    fun `should throw exception when reserving more tickets than available`() {
        assertThatThrownBy { event.reserveTickets(101) }
            .isInstanceOf(IllegalArgumentException::class.java)
    }

    @Test
    fun `should throw exception when releasing invalid quantity`() {
        event = event.reserveTickets(5)
        assertThatThrownBy { event.releaseTickets(10) }
            .isInstanceOf(IllegalArgumentException::class.java)
    }

    @Test
    fun `should calculate total price correctly`() {
        val totalPrice = event.calculateTotalPrice(3)
        assertThat(totalPrice).isEqualTo(Money(BigDecimal("300.00")))
    }

    @Test
    fun `should throw exception when calculating total price with invalid quantity`() {
        assertThatThrownBy { event.calculateTotalPrice(0) }
            .isInstanceOf(IllegalArgumentException::class.java)
    }

    @Test
    fun `should check if event is sold out`() {
        event = event.reserveTickets(100)
        assertThat(event.isSoldOut).isTrue()
    }

    @Test
    fun `should throw exception when event name is empty`() {
        assertThatThrownBy {
            Event(
                id = EventId.generate(),
                name = "",
                description = "Desc",
                venue = "Venue",
                eventDate = LocalDateTime.now().plusDays(30),
                totalCapacity = 100,
                ticketPrice = Money(BigDecimal("100.00"))
            )
        }.isInstanceOf(IllegalArgumentException::class.java)
    }

    @Test
    fun `should throw exception when venue is empty`() {
        assertThatThrownBy {
            Event(
                id = EventId.generate(),
                name = "Event",
                description = "Desc",
                venue = "",
                eventDate = LocalDateTime.now().plusDays(30),
                totalCapacity = 100,
                ticketPrice = Money(BigDecimal("100.00"))
            )
        }.isInstanceOf(IllegalArgumentException::class.java)
    }

    @Test
    fun `should throw exception when capacity is zero`() {
        assertThatThrownBy {
            Event(
                id = EventId.generate(),
                name = "Event",
                description = "Desc",
                venue = "Venue",
                eventDate = LocalDateTime.now().plusDays(30),
                totalCapacity = 0,
                ticketPrice = Money(BigDecimal("100.00"))
            )
        }.isInstanceOf(IllegalArgumentException::class.java)
    }

    @Test
    fun `should throw exception when event date is in the past`() {
        assertThatThrownBy {
            Event(
                id = EventId.generate(),
                name = "Event",
                description = "Desc",
                venue = "Venue",
                eventDate = LocalDateTime.now().minusDays(1),
                totalCapacity = 100,
                ticketPrice = Money(BigDecimal("100.00"))
            )
        }.isInstanceOf(IllegalArgumentException::class.java)
    }
}
