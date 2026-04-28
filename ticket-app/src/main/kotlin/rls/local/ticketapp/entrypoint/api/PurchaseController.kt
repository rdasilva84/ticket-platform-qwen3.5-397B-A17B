package rls.local.ticketapp.entrypoint.api

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.responses.ApiResponses
import io.swagger.v3.oas.annotations.security.SecurityRequirement
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import rls.local.ticketapp.application.dto.PurchaseTicketRequest
import rls.local.ticketapp.application.dto.PurchaseTicketResponse
import rls.local.ticketapp.application.usecase.CancelPurchaseUseCase
import rls.local.ticketapp.application.usecase.ConfirmPurchaseUseCase
import rls.local.ticketapp.application.usecase.PurchaseTicketUseCase

@RestController
@RequestMapping("/api/purchases")
@Tag(name = "Compras", description = "Gerenciamento de compras de ingressos")
@SecurityRequirement(name = "bearerAuth")
class PurchaseController(
    private val purchaseTicketUseCase: PurchaseTicketUseCase,
    private val confirmPurchaseUseCase: ConfirmPurchaseUseCase,
    private val cancelPurchaseUseCase: CancelPurchaseUseCase,
) {
    @PostMapping
    @Operation(
        summary = "Comprar ingressos",
        description = "Realiza a compra de ingressos para um evento"
    )
    @ApiResponses(
        value = [
            ApiResponse(responseCode = "200", description = "Compra realizada com sucesso"),
            ApiResponse(responseCode = "400", description = "Dados inválidos"),
            ApiResponse(responseCode = "401", description = "Não autorizado"),
            ApiResponse(responseCode = "403", description = "Proibido - sem permissão"),
            ApiResponse(responseCode = "404", description = "Evento não encontrado"),
            ApiResponse(responseCode = "500", description = "Erro interno do servidor")
        ]
    )
    fun purchaseTicket(
        @Parameter(description = "Dados da compra", required = true)
        @RequestBody request: PurchaseTicketRequest,
    ): PurchaseTicketResponse {
        return purchaseTicketUseCase.execute(request)
    }

    @PostMapping("/{purchaseId}/confirm")
    @Operation(
        summary = "Confirmar compra",
        description = "Confirma uma compra de ingressos"
    )
    @ApiResponses(
        value = [
            ApiResponse(responseCode = "200", description = "Compra confirmada com sucesso"),
            ApiResponse(responseCode = "401", description = "Não autorizado"),
            ApiResponse(responseCode = "403", description = "Proibido - sem permissão"),
            ApiResponse(responseCode = "404", description = "Compra não encontrada"),
            ApiResponse(responseCode = "500", description = "Erro interno do servidor")
        ]
    )
    fun confirmPurchase(
        @Parameter(description = "Identificador único da compra", required = true)
        @PathVariable purchaseId: String,
    ): PurchaseTicketResponse {
        val response = confirmPurchaseUseCase.execute(purchaseId)
        return PurchaseTicketResponse(
            purchaseId = response.id,
            eventId = response.eventId,
            customerId = response.customerId,
            ticketCount = response.ticketCount,
            totalAmount = response.totalAmount,
            status = response.status,
            purchaseDate = response.purchaseDate,
        )
    }

    @PostMapping("/{purchaseId}/cancel")
    @Operation(
        summary = "Cancelar compra",
        description = "Cancela uma compra de ingressos"
    )
    @ApiResponses(
        value = [
            ApiResponse(responseCode = "200", description = "Compra cancelada com sucesso"),
            ApiResponse(responseCode = "401", description = "Não autorizado"),
            ApiResponse(responseCode = "403", description = "Proibido - sem permissão"),
            ApiResponse(responseCode = "404", description = "Compra não encontrada"),
            ApiResponse(responseCode = "500", description = "Erro interno do servidor")
        ]
    )
    fun cancelPurchase(
        @Parameter(description = "Identificador único da compra", required = true)
        @PathVariable purchaseId: String,
    ): PurchaseTicketResponse {
        val response = cancelPurchaseUseCase.execute(purchaseId)
        return PurchaseTicketResponse(
            purchaseId = response.id,
            eventId = response.eventId,
            customerId = response.customerId,
            ticketCount = response.ticketCount,
            totalAmount = response.totalAmount,
            status = response.status,
            purchaseDate = response.purchaseDate,
        )
    }
}
