package rls.local.ticketapp.infrastructure.persistence.mongo

import org.springframework.data.mongodb.core.MongoTemplate
import org.springframework.data.mongodb.core.query.Criteria
import org.springframework.data.mongodb.core.query.Query
import org.springframework.stereotype.Repository
import rls.local.ticketapp.domain.repository.UserRepository
import rls.local.ticketapp.domain.security.Role
import rls.local.ticketapp.domain.security.User
import rls.local.ticketapp.infrastructure.persistence.mongo.document.UserDocument

@Repository
class UserMongoRepository(
    private val mongoTemplate: MongoTemplate,
) : UserRepository {

    override fun findByUsername(username: String): User? {
        val query = Query(Criteria.where("username").`is`(username))
        val document = mongoTemplate.findOne(query, UserDocument::class.java)
        return document?.toDomain()
    }

    override fun save(user: User): User {
        val document = UserDocument(
            id = user.id,
            username = user.username,
            password = user.password,
            roles = user.roles.map { it.name },
            enabled = user.enabled,
        )
        return mongoTemplate.save(document).toDomain()
    }

    override fun existsByUsername(username: String): Boolean {
        val query = Query(Criteria.where("username").`is`(username))
        return mongoTemplate.exists(query, UserDocument::class.java)
    }

    override fun findById(id: String): User? {
        val query = Query(Criteria.where("id").`is`(id))
        val document = mongoTemplate.findOne(query, UserDocument::class.java)
        return document?.toDomain()
    }

    private fun UserDocument.toDomain(): User {
        return User(
            id = this.id,
            username = this.username,
            password = this.password,
            roles = this.roles.map { Role.valueOf(it) }.toSet(),
            enabled = this.enabled,
        )
    }
}
