package rls.local.ticketapp.config

import org.springframework.context.annotation.Configuration
import org.springframework.context.annotation.Profile
import org.springframework.data.mongodb.config.AbstractMongoClientConfiguration

@Profile("test")
@Configuration
class EmbeddedMongoConfig : AbstractMongoClientConfiguration() {

    override fun getDatabaseName(): String {
        return "test"
    }
}
