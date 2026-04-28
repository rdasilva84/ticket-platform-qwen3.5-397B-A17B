package rls.local.paymentprocessor.domain.model

import java.math.BigDecimal

data class Money(
    val amount: BigDecimal,
) {
    init {
        require(amount.compareTo(BigDecimal.ZERO) >= 0) { "Amount cannot be negative" }
    }

    fun add(other: Money): Money = Money(amount.add(other.amount))

    fun subtract(other: Money): Money = Money(amount.subtract(other.amount))

    fun multiply(quantity: Int): Money = Money(amount.multiply(BigDecimal.valueOf(quantity.toLong())))

    companion object {
        val ZERO = Money(BigDecimal.ZERO)
    }
}
