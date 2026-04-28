package rls.local.ticketapp.infrastructure.migration

import org.bson.Document
import org.slf4j.LoggerFactory
import org.springframework.boot.CommandLineRunner
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.context.annotation.Profile
import org.springframework.data.mongodb.core.MongoTemplate
import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.UUID

@Configuration
@Profile("docker")
class FakeDataMigration(
    private val mongoTemplate: MongoTemplate
) {

    private val log = LoggerFactory.getLogger(javaClass)

    @Bean
    @ConditionalOnProperty(name = ["app.migration.fake-data-enabled"], havingValue = "true", matchIfMissing = true)
    fun insertFakeData(): CommandLineRunner {
        return CommandLineRunner {
            log.info("🌱 Executando migration de dados fake...")
            
            try {
                val hasEvents = mongoTemplate.collectionExists("events")
                
                if (hasEvents) {
                    val count = mongoTemplate.getCollection("events").countDocuments()
                    if (count > 0) {
                        log.info("✅ Dados já existem no banco (${count} eventos). Migration ignorada.")
                        return@CommandLineRunner
                    }
                }
                
                val events = insertFakeEvents()
                insertFakeTickets(events)
                
                log.info("✅ Migration de dados fake concluída com sucesso!")
            } catch (e: Exception) {
                log.error("❌ Erro na migration de dados fake: ${e.message}", e)
                throw e
            }
        }
    }

    private fun insertFakeEvents(): List<Document> {
        log.info("📅 Inserindo eventos fake...")
        
        val events = listOf(
            createEvent(
                eventId = "evt-001",
                name = "Rock in Rio 2026",
                description = "O maior festival de música do mundo retorna ao Rio de Janeiro",
                category = "SHOW",
                eventDate = LocalDate.of(2026, 9, 15),
                venue = "Cidade do Rock - Rio de Janeiro",
                capacity = 100000,
                price = 450.00
            ),
            createEvent(
                eventId = "evt-002",
                name = "Lollapalooza Brasil 2026",
                description = "Festival internacional de música com artistas de todo o mundo",
                category = "SHOW",
                eventDate = LocalDate.of(2026, 10, 5),
                venue = "Autódromo de Interlagos - São Paulo",
                capacity = 85000,
                price = 380.00
            ),
            createEvent(
                eventId = "evt-003",
                name = "Flamengo vs Palmeiras",
                description = "Clássico brasileiro pelo Campeonato Brasileiro",
                category = "ESPORTE",
                eventDate = LocalDate.of(2026, 7, 20),
                venue = "Maracanã - Rio de Janeiro",
                capacity = 70000,
                price = 150.00
            ),
            createEvent(
                eventId = "evt-004",
                name = "Stand-up Comedy: João Silva",
                description = "Especial de stand-up com o comediante João Silva",
                category = "TEATRO",
                eventDate = LocalDate.of(2026, 8, 10),
                venue = "Teatro Vivo - São Paulo",
                capacity = 500,
                price = 120.00
            ),
            createEvent(
                eventId = "evt-005",
                name = "Museu do Amanhã - Exposição",
                description = "Exposição permanente sobre sustentabilidade e futuro",
                category = "CULTURA",
                eventDate = LocalDate.of(2026, 6, 1),
                venue = "Museu do Amanhã - Rio de Janeiro",
                capacity = 1000,
                price = 40.00
            ),
            createEvent(
                eventId = "evt-006",
                name = "Coldplay - Music of the Spheres Tour",
                description = "Turnê mundial da banda britânica Coldplay",
                category = "SHOW",
                eventDate = LocalDate.of(2026, 11, 20),
                venue = "Allianz Parque - São Paulo",
                capacity = 45000,
                price = 500.00
            ),
            createEvent(
                eventId = "evt-007",
                name = "Carnaval de Salvador 2027",
                description = "Abertura oficial do carnaval de Salvador",
                category = "FESTIVAL",
                eventDate = LocalDate.of(2027, 2, 5),
                venue = "Circuito Barra-Ondina - Salvador",
                capacity = 500000,
                price = 25.00
            ),
            createEvent(
                eventId = "evt-008",
                name = "NBA Global Games: Lakers vs Bulls",
                description = "Jogo da NBA em solo brasileiro",
                category = "ESPORTE",
                eventDate = LocalDate.of(2026, 10, 15),
                venue = "Jeunesse Arena - Rio de Janeiro",
                capacity = 18000,
                price = 350.00
            ),
            createEvent(
                eventId = "evt-009",
                name = "Ópera: O Fantasma da Ópera",
                description = "Apresentação especial da ópera clássica",
                category = "TEATRO",
                eventDate = LocalDate.of(2026, 9, 5),
                venue = "Theatro Municipal - Rio de Janeiro",
                capacity = 1500,
                price = 280.00
            ),
            createEvent(
                eventId = "evt-010",
                name = "Festival de Inverno de Bonito",
                description = "Festival de música sertaneja em Bonito",
                category = "FESTIVAL",
                eventDate = LocalDate.of(2026, 7, 10),
                venue = "Parque do Zoológico - Bonito/MS",
                capacity = 30000,
                price = 200.00
            )
        )
        
        val collection = mongoTemplate.getCollection("events")
        events.forEach { event ->
            collection.insertOne(event)
            log.info("  ✅ Evento inserido: ${event["name"]} (${event["eventId"]})")
        }
        
        log.info("📊 Total de eventos inseridos: ${events.size}")
        return events
    }

    private fun insertFakeTickets(events: List<Document>) {
        log.info("🎫 Inserindo tickets fake...")
        
        val ticketCollection = mongoTemplate.getCollection("tickets")
        var ticketCount = 0
        
        events.forEach { event ->
            val eventId = event["eventId"] as String
            val price = event["ticketPrice"] as BigDecimal
            val capacity = event["totalCapacity"] as Int
            
            // Criar 100 tickets por evento para testes
            val ticketsToCreate = minOf(100, capacity)
            
            for (i in 1..ticketsToCreate) {
                val ticket = createTicket(
                    eventId = eventId,
                    unitPrice = price,
                    purchaserId = "customer-${i % 10}", // 10 customers diferentes
                    quantity = 1
                )
                ticketCollection.insertOne(ticket)
                ticketCount++
            }
            
            log.info("  ✅ ${ticketsToCreate} tickets criados para evento: ${event["name"]}")
        }
        
        log.info("📊 Total de tickets inseridos: $ticketCount")
    }

    private fun createEvent(
        eventId: String,
        name: String,
        description: String,
        category: String,
        eventDate: LocalDate,
        venue: String,
        capacity: Int,
        price: Double
    ): Document {
        val localDateTime = eventDate.atStartOfDay()
        
        return Document()
            .append("_id", UUID.randomUUID().toString())
            .append("eventId", eventId)
            .append("name", name)
            .append("description", description)
            .append("category", category)
            .append("eventDate", localDateTime)
            .append("venue", venue)
            .append("totalCapacity", capacity)
            .append("ticketPrice", BigDecimal(price))
            .append("ticketsSold", 0)
            .append("status", "ACTIVE")
            .append("createdAt", Instant.now())
            .append("updatedAt", Instant.now())
            .append("organizerId", "org-001")
            .append("organizerName", "Fake Events Organization")
    }

    private fun createTicket(
        eventId: String,
        unitPrice: BigDecimal,
        purchaserId: String,
        quantity: Int
    ): Document {
        val now = Instant.now()
        val totalPrice = unitPrice.multiply(BigDecimal(quantity))
        
        return Document()
            .append("_id", UUID.randomUUID().toString())
            .append("eventId", eventId)
            .append("purchaserId", purchaserId)
            .append("quantity", quantity)
            .append("unitPrice", unitPrice)
            .append("totalPrice", totalPrice)
            .append("purchaseDate", now)
            .append("status", "ACTIVE")
            .append("createdAt", now)
            .append("updatedAt", now)
    }
}
