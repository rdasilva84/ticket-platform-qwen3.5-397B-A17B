package rls.local.paymentprocessor.infrastructure.persistence.mongo.document

import org.springframework.data.annotation.Id
import org.springframework.data.mongodb.core.index.Indexed
import org.springframework.data.mongodb.core.mapping.Document
import java.util.Date

@Document(collection = "processed_events")
data class ProcessedEventDocument(
    @Id
    val id: String,
    @Indexed
    val correlationId: String,
    val eventType: String,
    val processedAt: String,
    val status: String,
    val expiresAt: Date,
)
