package rls.local.ticketapp.application.usecase
import org.springframework.stereotype.Component



import rls.local.ticketapp.application.dto.PurchaseTicketRequest
import rls.local.ticketapp.application.dto.PurchaseTicketResponse
import rls.local.ticketapp.domain.event.DomainEvent
import rls.local.ticketapp.domain.event.TicketPurchaseRequestedData
import rls.local.ticketapp.domain.exception.EventNotFoundException
import rls.local.ticketapp.domain.model.EventId
import rls.local.ticketapp.domain.model.PurchaseStatus
import rls.local.ticketapp.domain.repository.EventRepository
import rls.local.ticketapp.domain.repository.PurchaseRepository
import rls.local.ticketapp.domain.repository.TicketRepository
import rls.local.ticketapp.domain.service.PurchaseDomainService
import rls.local.ticketapp.domain.service.TicketDomainService
import rls.local.ticketapp.infrastructure.messaging.rabbitmq.publisher.TicketPurchaseRequestedPublisher
import java.time.LocalDateTime

@Component
class PurchaseTicketUseCase(
    private val eventRepository: EventRepository,
    private val ticketRepository: TicketRepository,
    private val purchaseRepository: PurchaseRepository,
    private val ticketDomainService: TicketDomainService,
    private val purchaseDomainService: PurchaseDomainService,
    private val ticketPurchaseRequestedPublisher: TicketPurchaseRequestedPublisher,
) {

    fun execute(request: PurchaseTicketRequest): PurchaseTicketResponse {
        val eventId = EventId.from(request.eventId)
        val event = eventRepository.findById(eventId)
            ?: throw EventNotFoundException("Event not found: ${request.eventId}")

        // Criar tickets
        val tickets = ticketDomainService.createTickets(event, request.customerId, request.quantity)

        // Reservar tickets no evento
        val eventWithReservedTickets = event.reserveTickets(request.quantity)
        eventRepository.update(eventWithReservedTickets)

        // Salvar tickets
        tickets.forEach { ticketRepository.save(it) }

        // Criar purchase em estado PENDING
        val purchase = purchaseDomainService.createPurchase(
            eventId = event.id,
            customerId = request.customerId,
            tickets = tickets,
            purchaseDate = LocalDateTime.now(),
        )

        val savedPurchase = purchaseRepository.save(purchase)

        // Publicar evento TicketPurchaseRequested (inicia saga)
        val ticketPurchaseRequestedData = TicketPurchaseRequestedData(
            purchaseId = savedPurchase.id.value.toString(),
            eventId = request.eventId,
            customerId = request.customerId,
            amount = savedPurchase.totalAmount.amount,
            ticketCount = savedPurchase.ticketCount,
        )

        val domainEvent = DomainEvent.create(
            type = "TicketPurchaseRequested",
            data = ticketPurchaseRequestedData,
        )

        ticketPurchaseRequestedPublisher.publish(domainEvent)

        // Retornar resposta em estado PENDING
        return PurchaseTicketResponse(
            purchaseId = savedPurchase.id.value.toString(),
            eventId = savedPurchase.eventId.value.toString(),
            customerId = savedPurchase.customerId,
            ticketCount = savedPurchase.ticketCount,
            totalAmount = savedPurchase.totalAmount.amount,
            status = PurchaseStatus.PENDING.name,
            purchaseDate = savedPurchase.purchaseDate,
        )
    }
}
