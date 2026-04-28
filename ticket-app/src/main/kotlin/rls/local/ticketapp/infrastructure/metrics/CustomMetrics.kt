package rls.local.ticketapp.infrastructure.metrics

import io.micrometer.core.instrument.Counter
import io.micrometer.core.instrument.MeterRegistry
import io.micrometer.core.instrument.Timer
import org.springframework.stereotype.Component
import java.util.concurrent.TimeUnit

@Component
class CustomMetrics(
    private val meterRegistry: MeterRegistry,
) {
    private val ticketPurchasedCounter: Counter = Counter.builder("ticket.purchased")
        .description("Total de ingressos comprados")
        .tag("application", "ticket-app")
        .register(meterRegistry)

    private val purchaseFailedCounter: Counter = Counter.builder("purchase.failed")
        .description("Total de compras falhas")
        .tag("application", "ticket-app")
        .register(meterRegistry)

    private val eventProcessingTimer: Timer = Timer.builder("event.processing.time")
        .description("Tempo de processamento de eventos")
        .tag("application", "ticket-app")
        .register(meterRegistry)

    fun incrementTicketPurchased() {
        ticketPurchasedCounter.increment()
    }

    fun incrementPurchaseFailed(reason: String) {
        Counter.builder("purchase.failed")
            .description("Total de compras falhas")
            .tag("application", "ticket-app")
            .tag("reason", reason)
            .register(meterRegistry)
            .increment()
    }

    fun recordEventProcessed(eventType: String, success: Boolean, duration: Long) {
        Counter.builder("events.processed.total")
            .description("Total de eventos processados")
            .tag("application", "ticket-app")
            .tag("type", eventType)
            .tag("success", success.toString())
            .register(meterRegistry)
            .increment()

        Timer.builder("events.processing.duration")
            .description("Duração do processamento de eventos")
            .tag("application", "ticket-app")
            .tag("type", eventType)
            .register(meterRegistry)
            .record(duration, TimeUnit.MILLISECONDS)
    }
}
