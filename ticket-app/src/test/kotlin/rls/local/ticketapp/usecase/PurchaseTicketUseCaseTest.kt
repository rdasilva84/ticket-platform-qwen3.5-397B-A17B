package rls.local.ticketapp.usecase

import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import rls.local.ticketapp.application.dto.PurchaseTicketRequest
import rls.local.ticketapp.application.usecase.PurchaseTicketUseCase
import rls.local.ticketapp.domain.exception.EventNotFoundException
import rls.local.ticketapp.domain.model.*
import rls.local.ticketapp.domain.repository.EventRepository
import rls.local.ticketapp.domain.repository.PurchaseRepository
import rls.local.ticketapp.domain.repository.TicketRepository
import rls.local.ticketapp.domain.service.PurchaseDomainService
import rls.local.ticketapp.domain.service.TicketDomainService
import rls.local.ticketapp.infrastructure.messaging.rabbitmq.publisher.TicketPurchaseRequestedPublisher
import java.math.BigDecimal
import java.time.LocalDateTime
import java.util.UUID

class PurchaseTicketUseCaseTest {

    private lateinit var eventRepository: EventRepository
    private lateinit var ticketRepository: TicketRepository
    private lateinit var purchaseRepository: PurchaseRepository
    private lateinit var ticketDomainService: TicketDomainService
    private lateinit var purchaseDomainService: PurchaseDomainService
    private lateinit var ticketPurchaseRequestedPublisher: TicketPurchaseRequestedPublisher
    private lateinit var useCase: PurchaseTicketUseCase

    @BeforeEach
    fun setUp() {
        eventRepository = mockk()
        ticketRepository = mockk()
        purchaseRepository = mockk()
        ticketDomainService = mockk()
        purchaseDomainService = mockk()
        ticketPurchaseRequestedPublisher = mockk()

        useCase = PurchaseTicketUseCase(
            eventRepository,
            ticketRepository,
            purchaseRepository,
            ticketDomainService,
            purchaseDomainService,
            ticketPurchaseRequestedPublisher
        )
    }

    @Test
    fun `should purchase ticket successfully when event exists`() {
        val eventId = EventId.generate()
        val request = PurchaseTicketRequest(eventId.value.toString(), "usr_456", 2)
        val event = createTestEvent(eventId)
        val tickets = createTestTickets(eventId)
        val purchase = createTestPurchase(eventId)

        every { eventRepository.findById(any()) } returns event
        every { ticketDomainService.createTickets(any(), any(), any()) } returns tickets
        every { eventRepository.update(any()) } returns event
        every { ticketRepository.save(any()) } returns mockk()
        every { purchaseDomainService.createPurchase(any(), any(), any(), any()) } returns purchase
        every { purchaseRepository.save(any()) } returns purchase
        every { ticketPurchaseRequestedPublisher.publish(any()) } returns Unit

        val response = useCase.execute(request)

        assertThat(response).isNotNull
        assertThat(response.status).isEqualTo("PENDING")
        assertThat(response.ticketCount).isEqualTo(2)
        verify { eventRepository.findById(any()) }
        verify { ticketPurchaseRequestedPublisher.publish(any()) }
        verify { purchaseRepository.save(any()) }
    }

    @Test
    fun `should throw EventNotFoundException when event does not exist`() {
        // Use a valid UUID format that doesn't exist in the repository
        val nonExistentEventId = EventId(UUID.fromString("00000000-0000-0000-0000-000000000001"))
        val request = PurchaseTicketRequest(nonExistentEventId.value.toString(), "usr_456", 2)
        every { eventRepository.findById(any()) } returns null

        assertThatThrownBy { useCase.execute(request) }
            .isInstanceOf(EventNotFoundException::class.java)
            .hasMessageContaining("Event not found")
        
        verify { eventRepository.findById(any()) }
    }

    @Test
    fun `should update event with reserved tickets after purchase`() {
        val eventId = EventId.generate()
        val request = PurchaseTicketRequest(eventId.value.toString(), "usr_456", 2)
        val event = createTestEvent(eventId)
        val tickets = createTestTickets(eventId)
        val purchase = createTestPurchase(eventId)

        every { eventRepository.findById(any()) } returns event
        every { ticketDomainService.createTickets(any(), any(), any()) } returns tickets
        every { eventRepository.update(any()) } returns event
        every { ticketRepository.save(any()) } returns mockk()
        every { purchaseDomainService.createPurchase(any(), any(), any(), any()) } returns purchase
        every { purchaseRepository.save(any()) } returns purchase
        every { ticketPurchaseRequestedPublisher.publish(any()) } returns Unit

        useCase.execute(request)

        verify { eventRepository.update(any()) }
    }

    @Test
    fun `should publish TicketPurchaseRequested event after successful purchase`() {
        val eventId = EventId.generate()
        val request = PurchaseTicketRequest(eventId.value.toString(), "usr_456", 2)
        val event = createTestEvent(eventId)
        val tickets = createTestTickets(eventId)
        val purchase = createTestPurchase(eventId)

        every { eventRepository.findById(any()) } returns event
        every { ticketDomainService.createTickets(any(), any(), any()) } returns tickets
        every { eventRepository.update(any()) } returns event
        every { ticketRepository.save(any()) } returns mockk()
        every { purchaseDomainService.createPurchase(any(), any(), any(), any()) } returns purchase
        every { purchaseRepository.save(any()) } returns purchase
        every { ticketPurchaseRequestedPublisher.publish(any()) } returns Unit

        useCase.execute(request)

        verify { ticketPurchaseRequestedPublisher.publish(any()) }
    }

    private fun createTestEvent(id: EventId): Event {
        return Event(
            id = id,
            name = "Test Event",
            description = "Test Description",
            venue = "Test Venue",
            eventDate = LocalDateTime.now().plusDays(30),
            totalCapacity = 100,
            ticketPrice = Money(BigDecimal("100.00"))
        )
    }

    private fun createTestTickets(eventId: EventId): List<Ticket> {
        return listOf(
            Ticket(
                id = TicketId.generate(),
                eventId = eventId,
                purchaserId = "usr_456",
                quantity = 1,
                unitPrice = Money(BigDecimal("100.00")),
                totalPrice = Money(BigDecimal("100.00")),
                purchaseDate = LocalDateTime.now(),
                status = TicketStatus.ACTIVE
            ),
            Ticket(
                id = TicketId.generate(),
                eventId = eventId,
                purchaserId = "usr_456",
                quantity = 1,
                unitPrice = Money(BigDecimal("100.00")),
                totalPrice = Money(BigDecimal("100.00")),
                purchaseDate = LocalDateTime.now(),
                status = TicketStatus.ACTIVE
            )
        )
    }

    private fun createTestPurchase(eventId: EventId): Purchase {
        return Purchase(
            id = PurchaseId.generate(),
            eventId = eventId,
            customerId = "usr_456",
            tickets = createTestTickets(eventId),
            totalAmount = Money(BigDecimal("200.00")),
            purchaseDate = LocalDateTime.now(),
            status = PurchaseStatus.PENDING
        )
    }
}
