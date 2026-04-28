package rls.local.ticketapp.application.dto

data class AuthenticationResponse(
    val accessToken: String,
    val refreshToken: String?,
    val expiresIn: Long,
    val tokenType: String = "Bearer",
)
