package rls.local.paymentprocessor.application.dto

data class ErrorResponse(
    val message: String,
    val code: String,
    val timestamp: java.time.LocalDateTime = java.time.LocalDateTime.now(),
)
