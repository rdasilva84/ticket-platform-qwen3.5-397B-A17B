package rls.local.ticketapp.domain.repository

import rls.local.ticketapp.domain.model.Purchase
import rls.local.ticketapp.domain.model.PurchaseId
import rls.local.ticketapp.domain.model.PurchaseStatus

interface PurchaseRepository {
    fun findById(id: PurchaseId): Purchase?

    fun findByCustomerId(customerId: String): List<Purchase>

    fun findByEventId(eventId: rls.local.ticketapp.domain.model.EventId): List<Purchase>

    fun save(purchase: Purchase): Purchase

    fun update(purchase: Purchase): Purchase

    fun delete(id: PurchaseId): Boolean

    fun existsById(id: PurchaseId): Boolean

    fun findAll(): List<Purchase>

    fun findByStatus(status: PurchaseStatus): List<Purchase>
}
