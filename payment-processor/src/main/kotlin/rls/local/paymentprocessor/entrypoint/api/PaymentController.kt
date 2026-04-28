package rls.local.paymentprocessor.entrypoint.api

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import rls.local.paymentprocessor.application.dto.PaymentResponse
import rls.local.paymentprocessor.application.dto.ProcessPaymentRequest
import rls.local.paymentprocessor.application.usecase.GetPaymentUseCase
import rls.local.paymentprocessor.application.usecase.ListPaymentsUseCase
import rls.local.paymentprocessor.application.usecase.ProcessPaymentUseCase
import rls.local.paymentprocessor.application.usecase.RefundPaymentUseCase

@RestController
@RequestMapping("/api/payments")
class PaymentController(
    private val processPaymentUseCase: ProcessPaymentUseCase,
    private val refundPaymentUseCase: RefundPaymentUseCase,
    private val getPaymentUseCase: GetPaymentUseCase,
    private val listPaymentsUseCase: ListPaymentsUseCase,
) {
    @PostMapping
    fun processPayment(@RequestBody request: ProcessPaymentRequest): PaymentResponse {
        return processPaymentUseCase.execute(request)
    }

    @PostMapping("/{paymentId}/refund")
    fun refundPayment(@PathVariable paymentId: String): PaymentResponse {
        return refundPaymentUseCase.execute(paymentId)
    }

    @GetMapping("/{paymentId}")
    fun getPayment(@PathVariable paymentId: String): PaymentResponse {
        return getPaymentUseCase.execute(paymentId)
    }

    @GetMapping
    fun listPayments(): List<PaymentResponse> {
        return listPaymentsUseCase.execute()
    }
}
