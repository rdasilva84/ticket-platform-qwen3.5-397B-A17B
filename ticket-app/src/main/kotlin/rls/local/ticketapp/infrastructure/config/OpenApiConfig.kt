package rls.local.ticketapp.infrastructure.config

import io.swagger.v3.oas.models.OpenAPI
import io.swagger.v3.oas.models.info.Contact
import io.swagger.v3.oas.models.info.Info
import io.swagger.v3.oas.models.info.License
import io.swagger.v3.oas.models.security.SecurityRequirement
import io.swagger.v3.oas.models.security.SecurityScheme
import io.swagger.v3.oas.models.servers.Server
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class OpenApiConfig {

    @Bean
    fun openApi(): OpenAPI {
        return OpenAPI()
            .info(
                Info()
                    .title("Ticket Platform API")
                    .description(
                        """
                        API para plataforma de venda de ingressos com autenticação JWT, 
                        gerenciamento de eventos e compras.
                        Implementa arquitetura DDD com Clean Architecture.
                        """.trimIndent()
                    )
                    .version("1.0.0")
                    .contact(
                        Contact()
                            .name("Support")
                    )
                    .license(
                        License()
                            .name("Apache 2.0")
                            .url("https://www.apache.org/licenses/LICENSE-2.0.html")
                    )
            )
            .addServersItem(
                Server()
                    .url("http://localhost:8080")
                    .description("Servidor de desenvolvimento")
            )
            .addServersItem(
                Server()
                    .url("https://api.ticket-platform.com")
                    .description("Servidor de produção")
            )
            .addSecurityItem(
                SecurityRequirement()
                    .addList("bearerAuth")
            )
            .schemaRequirement(
                "bearerAuth",
                SecurityScheme()
                    .type(SecurityScheme.Type.HTTP)
                    .scheme("bearer")
                    .bearerFormat("JWT")
                    .description("Token JWT obtido através do endpoint /api/auth/login")
            )
    }
}
