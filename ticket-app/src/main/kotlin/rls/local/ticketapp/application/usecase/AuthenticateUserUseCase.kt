package rls.local.ticketapp.application.usecase

import org.springframework.security.authentication.BadCredentialsException
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Component
import rls.local.ticketapp.domain.repository.UserRepository
import rls.local.ticketapp.domain.security.JwtToken
import rls.local.ticketapp.domain.security.Role
import rls.local.ticketapp.domain.security.User
import rls.local.ticketapp.domain.service.JwtTokenProvider
import java.util.UUID

@Component
class AuthenticateUserUseCase(
    private val userRepository: UserRepository,
    private val jwtTokenProvider: JwtTokenProvider,
    private val passwordEncoder: PasswordEncoder,
) {

    fun execute(username: String, password: String): JwtToken {
        val user = userRepository.findByUsername(username)
            ?: throw BadCredentialsException("Invalid credentials")

        if (!passwordEncoder.matches(password, user.password)) {
            throw BadCredentialsException("Invalid credentials")
        }

        if (!user.enabled) {
            throw IllegalStateException("User account is disabled")
        }

        return jwtTokenProvider.generateToken(user.username, user.roles)
    }

    fun register(username: String, password: String, email: String): JwtToken {
        if (userRepository.existsByUsername(username)) {
            throw IllegalStateException("Username already exists: $username")
        }

        val encodedPassword = passwordEncoder.encode(password)
        val user = User(
            id = UUID.randomUUID().toString(),
            username = username,
            password = encodedPassword,
            roles = setOf(Role.ROLE_USER),
            enabled = true,
        )

        userRepository.save(user)
        return jwtTokenProvider.generateToken(username, setOf(Role.ROLE_USER))
    }
}
