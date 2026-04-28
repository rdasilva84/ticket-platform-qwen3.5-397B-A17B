package rls.local.ticketapp.domain.service

import rls.local.ticketapp.domain.security.JwtToken
import rls.local.ticketapp.domain.security.Role

interface JwtTokenProvider {
    fun generateToken(username: String, roles: Set<Role>): JwtToken
    fun validateToken(token: String): Boolean
    fun getUsernameFromToken(token: String): String
    fun getRolesFromToken(token: String): Set<Role>
    fun isTokenExpired(token: String): Boolean
}
