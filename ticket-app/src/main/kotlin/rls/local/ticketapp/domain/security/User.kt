package rls.local.ticketapp.domain.security

data class User(
    val id: String,
    val username: String,
    val password: String,
    val roles: Set<Role>,
    val enabled: Boolean = true,
)

enum class Role {
    ROLE_USER,
    ROLE_ADMIN,
    ROLE_SELLER,
    ROLE_PAYMENT
}
