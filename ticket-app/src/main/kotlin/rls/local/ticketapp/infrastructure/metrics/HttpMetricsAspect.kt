package rls.local.ticketapp.infrastructure.metrics

import io.micrometer.core.instrument.Counter
import io.micrometer.core.instrument.MeterRegistry
import io.micrometer.core.instrument.Timer
import org.aspectj.lang.ProceedingJoinPoint
import org.aspectj.lang.annotation.Around
import org.aspectj.lang.annotation.Aspect
import org.springframework.stereotype.Component
import java.util.concurrent.TimeUnit

@Aspect
@Component
class HttpMetricsAspect(
    private val meterRegistry: MeterRegistry,
) {

    @Around("@annotation(org.springframework.web.bind.annotation.RestController)")
    fun measureHttpRequests(joinPoint: ProceedingJoinPoint): Any? {
        val startTime = System.currentTimeMillis()
        val status = "200"

        return try {
            val result = joinPoint.proceed()
            Counter.builder("http.requests.total")
                .description("Total de requisições HTTP")
                .tag("application", "ticket-app")
                .tag("status", status)
                .register(meterRegistry)
                .increment()
            result
        } catch (e: Exception) {
            Counter.builder("http.errors.total")
                .description("Total de erros HTTP")
                .tag("application", "ticket-app")
                .tag("exception", e.javaClass.simpleName)
                .register(meterRegistry)
                .increment()
            throw e
        } finally {
            val duration = System.currentTimeMillis() - startTime
            Timer.builder("http.response.time")
                .description("Tempo de resposta HTTP")
                .tag("application", "ticket-app")
                .tag("method", "POST")
                .tag("status", status)
                .register(meterRegistry)
                .record(duration, TimeUnit.MILLISECONDS)
        }
    }
}
