package rls.local.ticketapp.domain.security

data class JwtToken(
    val token: String,
    val expiresIn: Long,
    val refreshToken: String? = null,
)
