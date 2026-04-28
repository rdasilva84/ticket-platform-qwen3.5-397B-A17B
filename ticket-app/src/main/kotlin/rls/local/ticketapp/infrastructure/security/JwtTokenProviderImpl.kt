package rls.local.ticketapp.infrastructure.security

import io.jsonwebtoken.Claims
import io.jsonwebtoken.Jwts
import io.jsonwebtoken.security.Keys
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component
import rls.local.ticketapp.domain.security.JwtToken
import rls.local.ticketapp.domain.security.Role
import rls.local.ticketapp.domain.service.JwtTokenProvider
import java.util.Date
import javax.crypto.SecretKey

@Component
class JwtTokenProviderImpl(
    @Value("\${app.jwt.secret:defaultSecretKeyForJWTTokenGenerationMustBeLongEnough}")
    private val secret: String,
    @Value("\${app.jwt.expiration:86400000}")
    private val expiration: Long,
) : JwtTokenProvider {

    private val key: SecretKey by lazy {
        Keys.hmacShaKeyFor(secret.toByteArray())
    }

    override fun generateToken(username: String, roles: Set<Role>): JwtToken {
        val now = Date()
        val expiryDate = Date(now.time + expiration)

        val token = Jwts.builder()
            .subject(username)
            .issuedAt(now)
            .expiration(expiryDate)
            .claim("roles", roles.map { it.name })
            .signWith(key)
            .compact()

        return JwtToken(token = token, expiresIn = expiration)
    }

    override fun validateToken(token: String): Boolean {
        return try {
            Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
            true
        } catch (e: Exception) {
            false
        }
    }

    override fun getUsernameFromToken(token: String): String {
        val claims = Jwts.parser()
            .verifyWith(key)
            .build()
            .parseSignedClaims(token)
            .payload
        return claims.subject
    }

    override fun getRolesFromToken(token: String): Set<Role> {
        val claims = Jwts.parser()
            .verifyWith(key)
            .build()
            .parseSignedClaims(token)
            .payload
        val roles = claims.get("roles", List::class.java)
        return roles?.map { Role.valueOf(it.toString()) }?.toSet() ?: emptySet()
    }

    override fun isTokenExpired(token: String): Boolean {
        val claims = Jwts.parser()
            .verifyWith(key)
            .build()
            .parseSignedClaims(token)
            .payload
        return claims.expiration.before(Date())
    }
}
