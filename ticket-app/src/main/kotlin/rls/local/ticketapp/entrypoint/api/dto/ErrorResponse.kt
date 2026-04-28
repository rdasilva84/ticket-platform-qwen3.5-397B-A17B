package rls.local.ticketapp.entrypoint.api.dto

import java.time.Instant

data class ErrorResponse(
    val timestamp: String = Instant.now().toString(),
    val status: Int,
    val error: String,
    val message: String,
    val path: String? = null,
    val details: Map<String, String>? = null
)
