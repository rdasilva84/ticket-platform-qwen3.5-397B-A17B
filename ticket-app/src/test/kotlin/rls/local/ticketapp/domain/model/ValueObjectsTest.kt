package rls.local.ticketapp.domain.model

import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.Test
import java.math.BigDecimal
import java.util.UUID

class ValueObjectsTest {

    @Test
    fun `should create EventId from valid UUID string`() {
        val uuid = UUID.randomUUID()
        val eventId = EventId.from(uuid.toString())

        assertThat(eventId.value).isEqualTo(uuid)
    }

    @Test
    fun `should generate random EventId`() {
        val eventId1 = EventId.generate()
        val eventId2 = EventId.generate()

        assertThat(eventId1.value).isNotEqualTo(eventId2.value)
    }

    @Test
    fun `should create EventId from UUID`() {
        val uuid = UUID.randomUUID()
        val eventId = EventId(uuid)

        assertThat(eventId.value).isEqualTo(uuid)
    }

    @Test
    fun `should create TicketId from valid UUID string`() {
        val uuid = UUID.randomUUID()
        val ticketId = TicketId.from(uuid.toString())

        assertThat(ticketId.value).isEqualTo(uuid)
    }

    @Test
    fun `should generate random TicketId`() {
        val ticketId1 = TicketId.generate()
        val ticketId2 = TicketId.generate()

        assertThat(ticketId1.value).isNotEqualTo(ticketId2.value)
    }

    @Test
    fun `should create PurchaseId from valid UUID string`() {
        val uuid = UUID.randomUUID()
        val purchaseId = PurchaseId.from(uuid.toString())

        assertThat(purchaseId.value).isEqualTo(uuid)
    }

    @Test
    fun `should generate random PurchaseId`() {
        val purchaseId1 = PurchaseId.generate()
        val purchaseId2 = PurchaseId.generate()

        assertThat(purchaseId1.value).isNotEqualTo(purchaseId2.value)
    }

    @Test
    fun `should create Money with positive value`() {
        val money = Money(BigDecimal("100.00"))

        assertThat(money.amount).isEqualByComparingTo(BigDecimal("100.00"))
    }

    @Test
    fun `should create Money with zero value`() {
        val money = Money(BigDecimal("0.00"))

        assertThat(money.amount).isEqualByComparingTo(BigDecimal("0.00"))
    }

    @Test
    fun `should throw exception when creating Money with negative value`() {
        assertThatThrownBy { Money(BigDecimal("-1.00")) }
            .isInstanceOf(IllegalArgumentException::class.java)
            .hasMessageContaining("negative")
    }

    @Test
    fun `should add Money values correctly`() {
        val money1 = Money(BigDecimal("100.00"))
        val money2 = Money(BigDecimal("50.00"))

        val result = money1.add(money2)

        assertThat(result.amount).isEqualByComparingTo(BigDecimal("150.00"))
    }

    @Test
    fun `should multiply Money by quantity correctly`() {
        val money = Money(BigDecimal("10.00"))

        val result = money.multiply(5)

        assertThat(result.amount).isEqualByComparingTo(BigDecimal("50.00"))
    }

    @Test
    fun `should compare Money values correctly`() {
        val money1 = Money(BigDecimal("100.00"))
        val money2 = Money(BigDecimal("100.00"))
        val money3 = Money(BigDecimal("50.00"))

        assertThat(money1.amount).isEqualByComparingTo(money2.amount)
        assertThat(money1.amount).isGreaterThan(money3.amount)
    }

    @Test
    fun `should subtract Money values correctly`() {
        val money1 = Money(BigDecimal("100.00"))
        val money2 = Money(BigDecimal("40.00"))

        val result = money1.subtract(money2)

        assertThat(result.amount).isEqualByComparingTo(BigDecimal("60.00"))
    }

    @Test
    fun `should check if Money is zero`() {
        assertThat(Money(BigDecimal("0.00")).amount).isEqualByComparingTo(BigDecimal.ZERO)
        assertThat(Money(BigDecimal("10.00")).amount).isNotEqualByComparingTo(BigDecimal.ZERO)
    }
}
