package rls.local.paymentprocessor.domain.service

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import rls.local.paymentprocessor.domain.model.*
import java.math.BigDecimal
import java.time.LocalDateTime

class PaymentDomainServiceTest {

    private lateinit var paymentDomainService: PaymentDomainService

    @BeforeEach
    fun setUp() {
        paymentDomainService = PaymentDomainService()
    }

    @Test
    fun `should validate payment successfully`() {
        val payment = createTestPayment()
        paymentDomainService.validatePayment(payment)
    }

    @Test
    fun `should create payment with valid customer`() {
        val payment = createTestPayment()
        assertThat(payment.customerId).isEqualTo("usr_123")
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
