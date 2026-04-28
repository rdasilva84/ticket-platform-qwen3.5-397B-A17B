package rls.local.ticketapp.application.usecase
import org.springframework.stereotype.Component



import rls.local.ticketapp.application.dto.PurchaseResponse
import rls.local.ticketapp.domain.exception.PurchaseNotFoundException
import rls.local.ticketapp.domain.model.PurchaseId
import rls.local.ticketapp.domain.repository.PurchaseRepository
import rls.local.ticketapp.domain.service.PurchaseDomainService

@Component
class ConfirmPurchaseUseCase(
    private val purchaseRepository: PurchaseRepository,
    private val purchaseDomainService: PurchaseDomainService,
) {
    fun execute(purchaseId: String): PurchaseResponse {
        val purchase = purchaseRepository.findById(PurchaseId.from(purchaseId))
            ?: throw PurchaseNotFoundException("Purchase not found: $purchaseId")

        val confirmedPurchase = purchaseDomainService.confirmPurchase(purchase)
        return PurchaseResponse(
            id = confirmedPurchase.id.value.toString(),
            eventId = confirmedPurchase.eventId.value.toString(),
            customerId = confirmedPurchase.customerId,
            ticketCount = confirmedPurchase.tickets.size,
            totalAmount = confirmedPurchase.totalAmount.amount,
            status = confirmedPurchase.status.name,
            purchaseDate = confirmedPurchase.purchaseDate,
        )
    }
}
