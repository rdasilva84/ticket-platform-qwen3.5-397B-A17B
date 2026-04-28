package rls.local.paymentprocessor.domain.repository

import rls.local.paymentprocessor.domain.model.Payment
import rls.local.paymentprocessor.domain.model.PaymentId
import rls.local.paymentprocessor.domain.model.PaymentStatus

interface PaymentRepository {
    fun findById(id: PaymentId): Payment?

    fun findByCustomerId(customerId: String): List<Payment>

    fun findByStatus(status: PaymentStatus): List<Payment>

    fun save(payment: Payment): Payment

    fun update(payment: Payment): Payment

    fun delete(id: PaymentId): Boolean

    fun existsById(id: PaymentId): Boolean

    fun findAll(): List<Payment>
}
