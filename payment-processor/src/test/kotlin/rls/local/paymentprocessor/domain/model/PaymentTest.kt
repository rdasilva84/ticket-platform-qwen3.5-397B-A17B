package rls.local.paymentprocessor.domain.model

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import java.math.BigDecimal
import java.time.LocalDateTime
import java.util.UUID

class PaymentTest {

    @Test
    fun `should create PaymentId from valid UUID string`() {
        val uuid = UUID.randomUUID()
        val paymentId = PaymentId.from(uuid.toString())
        assertThat(paymentId.value).isEqualTo(uuid)
    }

    @Test
    fun `should generate random PaymentId`() {
        val paymentId1 = PaymentId.generate()
        val paymentId2 = PaymentId.generate()
        assertThat(paymentId1.value).isNotEqualTo(paymentId2.value)
    }

    @Test
    fun `should create Money with positive value`() {
        val money = Money(BigDecimal("100.00"))
        assertThat(money.amount).isEqualByComparingTo(BigDecimal("100.00"))
    }

    @Test
    fun `should throw exception when creating Money with negative value`() {
        var exceptionThrown = false
        try {
            Money(BigDecimal("-1.00"))
        } catch (e: IllegalArgumentException) {
            exceptionThrown = true
        }
        assertThat(exceptionThrown).isTrue()
    }

    @Test
    fun `should create Payment with PENDING status`() {
        val payment = createTestPayment()
        assertThat(payment.status).isEqualTo(PaymentStatus.PENDING)
    }

    @Test
    fun `should approve payment successfully`() {
        val payment = createTestPayment().copy(status = PaymentStatus.PROCESSING)
        val approved = payment.approve("txn_123")
        assertThat(approved.status).isEqualTo(PaymentStatus.APPROVED)
        assertThat(approved.transactionId).isEqualTo("txn_123")
    }

    @Test
    fun `should reject payment successfully`() {
        val payment = createTestPayment().copy(status = PaymentStatus.PROCESSING)
        val rejected = payment.reject()
        assertThat(rejected.status).isEqualTo(PaymentStatus.REJECTED)
    }

    @Test
    fun `should refund payment successfully`() {
        val payment = createTestPayment().copy(status = PaymentStatus.APPROVED)
        val refunded = payment.refund()
        assertThat(refunded.status).isEqualTo(PaymentStatus.REFUNDED)
    }

    private fun createTestPayment(): Payment {
        return Payment(
            id = PaymentId.generate(),
            customerId = "usr_123",
            amount = Money(BigDecimal("100.00")),
            method = PaymentMethod.CREDIT_CARD,
            status = PaymentStatus.PENDING,
            transactionId = null,
            createdAt = LocalDateTime.now(),
            processedAt = null
        )
    }
}
