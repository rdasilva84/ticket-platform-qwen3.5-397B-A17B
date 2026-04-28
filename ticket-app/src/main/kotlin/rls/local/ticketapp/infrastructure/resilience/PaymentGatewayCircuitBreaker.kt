package rls.local.ticketapp.infrastructure.resilience

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker
import org.springframework.stereotype.Component

@Component
class PaymentGatewayCircuitBreaker {

    @CircuitBreaker(name = "paymentGateway")
    fun processPayment(paymentId: String): Boolean {
        // Simula chamada ao gateway de pagamento
        return true
    }
}
