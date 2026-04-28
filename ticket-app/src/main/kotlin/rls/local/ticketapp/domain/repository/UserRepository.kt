package rls.local.ticketapp.domain.repository

import rls.local.ticketapp.domain.security.User

interface UserRepository {
    fun findByUsername(username: String): User?
    fun save(user: User): User
    fun existsByUsername(username: String): Boolean
    fun findById(id: String): User?
}
