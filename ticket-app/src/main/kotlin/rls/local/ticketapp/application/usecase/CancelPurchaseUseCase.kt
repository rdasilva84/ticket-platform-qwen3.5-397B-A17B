package rls.local.ticketapp.application.usecase
import org.springframework.stereotype.Component


import rls.local.ticketapp.application.dto.PurchaseResponse
import rls.local.ticketapp.domain.exception.PurchaseNotFoundException
import rls.local.ticketapp.domain.model.PurchaseId
import rls.local.ticketapp.domain.repository.PurchaseRepository

@Component
class CancelPurchaseUseCase(
    private val purchaseRepository: PurchaseRepository,
) {
    fun execute(purchaseId: String): PurchaseResponse {
        val purchase = purchaseRepository.findById(PurchaseId.from(purchaseId))
            ?: throw PurchaseNotFoundException("Purchase not found: $purchaseId")

        val cancelledPurchase = purchase.copy(status = rls.local.ticketapp.domain.model.PurchaseStatus.CANCELLED)
        purchaseRepository.save(cancelledPurchase)

        return PurchaseResponse(
            id = cancelledPurchase.id.value.toString(),
            eventId = cancelledPurchase.eventId.value.toString(),
            customerId = cancelledPurchase.customerId,
            ticketCount = cancelledPurchase.tickets.size,
            totalAmount = cancelledPurchase.totalAmount.amount,
            status = cancelledPurchase.status.name,
            purchaseDate = cancelledPurchase.purchaseDate,
        )
    }
}
