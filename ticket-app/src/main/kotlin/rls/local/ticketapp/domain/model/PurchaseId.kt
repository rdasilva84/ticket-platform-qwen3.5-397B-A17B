package rls.local.ticketapp.domain.model

import java.util.UUID

data class PurchaseId(
    val value: UUID,
) {
    companion object {
        fun generate(): PurchaseId = PurchaseId(UUID.randomUUID())

        fun from(value: String): PurchaseId = PurchaseId(UUID.fromString(value))
    }
}
