package rls.local.ticketapp.entrypoint.api

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.responses.ApiResponses
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.authentication.BadCredentialsException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import rls.local.ticketapp.application.dto.AuthenticationRequest
import rls.local.ticketapp.application.dto.AuthenticationResponse
import rls.local.ticketapp.application.dto.UserRegisterRequest
import rls.local.ticketapp.application.usecase.AuthenticateUserUseCase
import rls.local.ticketapp.entrypoint.api.dto.ErrorResponse

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Autenticação", description = "Endpoints de autenticação e registro de usuários")
class AuthenticationController(
    private val authenticateUserUseCase: AuthenticateUserUseCase,
) {

    @ExceptionHandler(BadCredentialsException::class)
    fun handleBadCredentials(ex: BadCredentialsException): ResponseEntity<ErrorResponse> {
        val error = ErrorResponse(
            status = HttpStatus.UNAUTHORIZED.value(),
            error = "Unauthorized",
            message = "Invalid credentials"
        )
        return ResponseEntity(error, HttpStatus.UNAUTHORIZED)
    }

    @PostMapping("/login")
    @Operation(
        summary = "Realizar login",
        description = "Autentica um usuário e retorna token JWT de acesso"
    )
    @ApiResponses(
        value = [
            ApiResponse(responseCode = "200", description = "Login realizado com sucesso"),
            ApiResponse(responseCode = "400", description = "Requisição inválida"),
            ApiResponse(responseCode = "401", description = "Credenciais inválidas"),
            ApiResponse(responseCode = "500", description = "Erro interno do servidor")
        ]
    )
    fun login(
        @Parameter(description = "Credenciais de login", required = true)
        @RequestBody @Valid request: AuthenticationRequest
    ): AuthenticationResponse {
        val token = authenticateUserUseCase.execute(request.username, request.password)
        return AuthenticationResponse(
            accessToken = token.token,
            refreshToken = token.refreshToken,
            expiresIn = token.expiresIn,
        )
    }

    @PostMapping("/register")
    @Operation(
        summary = "Registrar usuário",
        description = "Registra um novo usuário e retorna token JWT de acesso"
    )
    @ApiResponses(
        value = [
            ApiResponse(responseCode = "200", description = "Usuário registrado com sucesso"),
            ApiResponse(responseCode = "400", description = "Usuário já existe ou dados inválidos"),
            ApiResponse(responseCode = "500", description = "Erro interno do servidor")
        ]
    )
    fun register(
        @Parameter(description = "Dados de registro", required = true)
        @RequestBody @Valid request: UserRegisterRequest
    ): AuthenticationResponse {
        val token = authenticateUserUseCase.register(
            request.username!!,
            request.password!!,
            request.email!!
        )
        return AuthenticationResponse(
            accessToken = token.token,
            refreshToken = token.refreshToken,
            expiresIn = token.expiresIn,
        )
    }
}
