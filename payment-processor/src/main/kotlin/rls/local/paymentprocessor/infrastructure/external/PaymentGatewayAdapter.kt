package rls.local.paymentprocessor.infrastructure.external

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker
import io.github.resilience4j.retry.annotation.Retry
import org.springframework.stereotype.Component

@Component
class PaymentGatewayAdapter {

    @CircuitBreaker(name = "paymentGateway")
    @Retry(name = "paymentGateway")
    fun processPayment(paymentId: String, amount: java.math.BigDecimal): PaymentGatewayResponse {
        // Simula chamada ao gateway externo de pagamento
        return PaymentGatewayResponse(
            transactionId = "TXN-${System.currentTimeMillis()}",
            status = "APPROVED",
        )
    }

    @CircuitBreaker(name = "paymentGateway")
    @Retry(name = "paymentGateway")
    fun refundPayment(transactionId: String): PaymentGatewayResponse {
        // Simula estorno no gateway externo
        return PaymentGatewayResponse(
            transactionId = transactionId,
            status = "REFUNDED",
        )
    }
}

data class PaymentGatewayResponse(
    val transactionId: String,
    val status: String,
)
