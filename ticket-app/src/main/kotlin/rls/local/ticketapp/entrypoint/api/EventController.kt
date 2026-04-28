package rls.local.ticketapp.entrypoint.api

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.responses.ApiResponses
import io.swagger.v3.oas.annotations.security.SecurityRequirement
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import rls.local.ticketapp.application.dto.EventResponse
import rls.local.ticketapp.application.usecase.GetEventDetailsUseCase
import rls.local.ticketapp.application.usecase.ListEventsUseCase

@RestController
@RequestMapping("/api/events")
@Tag(name = "Eventos", description = "Gerenciamento de eventos (listagem e detalhes)")
@SecurityRequirement(name = "bearerAuth")
class EventController(
    private val listEventsUseCase: ListEventsUseCase,
    private val getEventDetailsUseCase: GetEventDetailsUseCase,
) {
    @GetMapping
    @Operation(
        summary = "Listar eventos",
        description = "Lista todos os eventos disponíveis"
    )
    @ApiResponses(
        value = [
            ApiResponse(responseCode = "200", description = "Lista de eventos retornada com sucesso"),
            ApiResponse(responseCode = "401", description = "Não autorizado"),
            ApiResponse(responseCode = "403", description = "Proibido - sem permissão"),
            ApiResponse(responseCode = "500", description = "Erro interno do servidor")
        ]
    )
    fun listEvents(): List<EventResponse> = listEventsUseCase.execute()

    @GetMapping("/{eventId}")
    @Operation(
        summary = "Buscar detalhes do evento",
        description = "Retorna os detalhes de um evento específico"
    )
    @ApiResponses(
        value = [
            ApiResponse(responseCode = "200", description = "Detalhes do evento retornados com sucesso"),
            ApiResponse(responseCode = "401", description = "Não autorizado"),
            ApiResponse(responseCode = "403", description = "Proibido - sem permissão"),
            ApiResponse(responseCode = "404", description = "Evento não encontrado"),
            ApiResponse(responseCode = "500", description = "Erro interno do servidor")
        ]
    )
    fun getEvent(
        @Parameter(description = "Identificador único do evento", required = true)
        @PathVariable eventId: String,
    ): EventResponse = getEventDetailsUseCase.execute(eventId)
}
