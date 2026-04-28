package rls.local.ticketapp.infrastructure.persistence.mongo.document

import org.springframework.data.annotation.Id
import org.springframework.data.mongodb.core.mapping.Document
import java.time.LocalDateTime

@Document(collection = "users")
data class UserDocument(
    @Id
    val id: String,
    val username: String,
    val password: String,
    val roles: List<String>,
    val enabled: Boolean = true,
    val createdAt: LocalDateTime = LocalDateTime.now(),
)
