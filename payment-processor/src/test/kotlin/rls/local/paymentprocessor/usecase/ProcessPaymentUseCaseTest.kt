package rls.local.paymentprocessor.usecase

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import rls.local.paymentprocessor.application.dto.ProcessPaymentRequest
import rls.local.paymentprocessor.domain.model.*
import java.math.BigDecimal
import java.time.LocalDateTime

class ProcessPaymentUseCaseTest {

    @Test
    fun `should create payment request successfully`() {
        val request = ProcessPaymentRequest("usr_123", BigDecimal("100.00"), PaymentMethod.CREDIT_CARD)
        assertThat(request.customerId).isEqualTo("usr_123")
        assertThat(request.amount).isEqualByComparingTo(BigDecimal("100.00"))
        assertThat(request.method).isEqualTo(PaymentMethod.CREDIT_CARD)
    }

    @Test
    fun `should create PaymentId from string`() {
        val paymentId = PaymentId.generate()
        val fromString = PaymentId.from(paymentId.value.toString())
        assertThat(fromString.value).isEqualTo(paymentId.value)
    }

    @Test
    fun `should create Money with correct amount`() {
        val money = Money(BigDecimal("100.00"))
        assertThat(money.amount).isEqualByComparingTo(BigDecimal("100.00"))
    }

    @Test
    fun `should create Payment with all required fields`() {
        val payment = Payment(
            id = PaymentId.generate(),
            customerId = "usr_123",
            amount = Money(BigDecimal("100.00")),
            method = PaymentMethod.CREDIT_CARD,
            status = PaymentStatus.PENDING,
            transactionId = null,
            createdAt = LocalDateTime.now(),
            processedAt = null
        )
        assertThat(payment.customerId).isEqualTo("usr_123")
        assertThat(payment.amount.amount).isEqualByComparingTo(BigDecimal("100.00"))
        assertThat(payment.method).isEqualTo(PaymentMethod.CREDIT_CARD)
        assertThat(payment.status).isEqualTo(PaymentStatus.PENDING)
    }
}
