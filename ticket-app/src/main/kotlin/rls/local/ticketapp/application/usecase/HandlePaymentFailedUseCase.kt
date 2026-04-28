package rls.local.ticketapp.application.usecase
import org.springframework.stereotype.Component



import rls.local.ticketapp.domain.event.PaymentFailedData
import rls.local.ticketapp.domain.event.TicketPurchaseCancelledData
import rls.local.ticketapp.domain.exception.PurchaseNotFoundException
import rls.local.ticketapp.domain.model.PurchaseId
import rls.local.ticketapp.domain.model.PurchaseStatus
import rls.local.ticketapp.domain.repository.PurchaseRepository
import rls.local.ticketapp.infrastructure.messaging.rabbitmq.publisher.TicketPurchaseCancelledPublisher
import rls.local.ticketapp.domain.event.DomainEvent

@Component
class HandlePaymentFailedUseCase(
    private val purchaseRepository: PurchaseRepository,
    private val ticketPurchaseCancelledPublisher: TicketPurchaseCancelledPublisher,
) {

    fun execute(data: PaymentFailedData, correlationId: String) {
        val purchaseId = PurchaseId.from(data.purchaseId)
        val purchase = purchaseRepository.findById(purchaseId)
            ?: throw PurchaseNotFoundException("Purchase not found: ${data.purchaseId}")

        // Atualizar purchase para CANCELLED
        val cancelledPurchase = purchase.copy(status = PurchaseStatus.CANCELLED)
        purchaseRepository.update(cancelledPurchase)

        // Publicar evento TicketPurchaseCancelled
        val cancelledData = TicketPurchaseCancelledData(
            purchaseId = data.purchaseId,
            eventId = purchase.eventId.value.toString(),
            customerId = purchase.customerId,
            reason = data.reason,
            status = "CANCELLED",
        )

        val event = DomainEvent.create(
            type = "TicketPurchaseCancelled",
            data = cancelledData,
            correlationId = correlationId,
        )

        ticketPurchaseCancelledPublisher.publish(event)
    }
}
