package rls.local.ticketapp.infrastructure.security

import org.springframework.security.core.userdetails.User
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.security.core.userdetails.UserDetailsService
import org.springframework.security.core.userdetails.UsernameNotFoundException
import org.springframework.stereotype.Component
import rls.local.ticketapp.domain.repository.UserRepository

@Component
class CustomUserDetailsService(
    private val userRepository: UserRepository,
) : UserDetailsService {

    override fun loadUserByUsername(username: String): UserDetails {
        val user = userRepository.findByUsername(username)
            ?: throw UsernameNotFoundException("User not found with username: $username")
        
        val authorities = user.roles.map { role -> 
            "ROLE_${role.name}" 
        }
        
        return User.builder()
            .username(user.username)
            .password(user.password)
            .roles(*authorities.map { it.removePrefix("ROLE_") }.toTypedArray())
            .disabled(!user.enabled)
            .build()
    }
}
