package rls.local.ticketapp.application.usecase
import org.springframework.stereotype.Component



import rls.local.ticketapp.domain.event.PaymentApprovedData
import rls.local.ticketapp.domain.event.TicketPurchasedData
import rls.local.ticketapp.domain.exception.PurchaseNotFoundException
import rls.local.ticketapp.domain.model.PurchaseId
import rls.local.ticketapp.domain.model.PurchaseStatus
import rls.local.ticketapp.domain.repository.PurchaseRepository
import rls.local.ticketapp.infrastructure.messaging.rabbitmq.publisher.TicketPurchasedPublisher
import rls.local.ticketapp.domain.event.DomainEvent

@Component
class HandlePaymentApprovedUseCase(
    private val purchaseRepository: PurchaseRepository,
    private val ticketPurchasedPublisher: TicketPurchasedPublisher,
) {

    fun execute(data: PaymentApprovedData, correlationId: String) {
        val purchaseId = PurchaseId.from(data.purchaseId)
        val purchase = purchaseRepository.findById(purchaseId)
            ?: throw PurchaseNotFoundException("Purchase not found: ${data.purchaseId}")

        // Atualizar purchase para CONFIRMED
        val confirmedPurchase = purchase.copy(status = PurchaseStatus.CONFIRMED)
        purchaseRepository.update(confirmedPurchase)

        // Publicar evento TicketPurchased
        val ticketPurchasedData = TicketPurchasedData(
            purchaseId = data.purchaseId,
            eventId = purchase.eventId.value.toString(),
            customerId = purchase.customerId,
            ticketCount = purchase.ticketCount,
            status = "CONFIRMED",
        )

        val event = DomainEvent.create(
            type = "TicketPurchased",
            data = ticketPurchasedData,
            correlationId = correlationId,
        )

        ticketPurchasedPublisher.publish(event)
    }
}
