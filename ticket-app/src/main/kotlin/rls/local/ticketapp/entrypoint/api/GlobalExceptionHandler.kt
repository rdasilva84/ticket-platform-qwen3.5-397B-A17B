package rls.local.ticketapp.entrypoint.api

import com.fasterxml.jackson.module.kotlin.MissingKotlinParameterException
import org.slf4j.LoggerFactory
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.access.AccessDeniedException
import org.springframework.security.authentication.BadCredentialsException
import org.springframework.validation.FieldError
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.ControllerAdvice
import rls.local.ticketapp.entrypoint.api.dto.ErrorResponse
import jakarta.servlet.http.HttpServletRequest

@ControllerAdvice
class GlobalExceptionHandler {

private val logger = LoggerFactory.getLogger(GlobalExceptionHandler::class.java)

@ExceptionHandler(MissingKotlinParameterException::class)
fun handleMissingKotlinParameter(ex: MissingKotlinParameterException, request: HttpServletRequest): ResponseEntity<ErrorResponse> {
    val paramName = ex.parameter?.name ?: "unknown"
    val errorResponse = ErrorResponse(
        status = HttpStatus.BAD_REQUEST.value(),
        error = "Bad Request",
        message = "Missing required parameter: ${paramName}",
        path = request.requestURI
    )
    
    logger.warn("Missing Kotlin parameter on {}: {}", request.requestURI, paramName)
    
    return ResponseEntity(errorResponse, HttpStatus.BAD_REQUEST)
}

@ExceptionHandler(MethodArgumentNotValidException::class)
    fun handleValidationExceptions(ex: MethodArgumentNotValidException, request: HttpServletRequest): ResponseEntity<ErrorResponse> {
        val errors = ex.bindingResult.fieldErrors
            .groupBy { it.field }
            .mapValues { errors -> 
                errors.value.joinToString("; ") { it.defaultMessage ?: "Invalid value" }
            }
        
        val errorResponse = ErrorResponse(
            status = HttpStatus.BAD_REQUEST.value(),
            error = "Bad Request",
            message = "Validation failed",
            path = request.requestURI,
            details = errors
        )
        
        logger.warn("Validation error on {}: {}", request.requestURI, errors)
        
        return ResponseEntity(errorResponse, HttpStatus.BAD_REQUEST)
    }

    @ExceptionHandler(IllegalArgumentException::class)
    fun handleIllegalArgumentException(ex: IllegalArgumentException, request: HttpServletRequest): ResponseEntity<ErrorResponse> {
        val errorResponse = ErrorResponse(
            status = HttpStatus.BAD_REQUEST.value(),
            error = "Bad Request",
            message = ex.message ?: "Invalid request",
            path = request.requestURI
        )
        
        logger.warn("Illegal argument on {}: {}", request.requestURI, ex.message)
        
        return ResponseEntity(errorResponse, HttpStatus.BAD_REQUEST)
    }

    @ExceptionHandler(BadCredentialsException::class)
    fun handleBadCredentialsException(ex: BadCredentialsException, request: HttpServletRequest): ResponseEntity<ErrorResponse> {
        val errorResponse = ErrorResponse(
            status = HttpStatus.UNAUTHORIZED.value(),
            error = "Unauthorized",
            message = "Invalid credentials",
            path = request.requestURI
        )
        
        logger.warn("Bad credentials on {}: {}", request.requestURI, ex.message)
        
        return ResponseEntity(errorResponse, HttpStatus.UNAUTHORIZED)
    }

    @ExceptionHandler(AccessDeniedException::class)
    fun handleAccessDeniedException(ex: AccessDeniedException, request: HttpServletRequest): ResponseEntity<ErrorResponse> {
        val errorResponse = ErrorResponse(
            status = HttpStatus.FORBIDDEN.value(),
            error = "Forbidden",
            message = "Access denied",
            path = request.requestURI
        )
        
        logger.warn("Access denied on {}: {}", request.requestURI, ex.message)
        
        return ResponseEntity(errorResponse, HttpStatus.FORBIDDEN)
    }

    @ExceptionHandler(IllegalStateException::class)
    fun handleIllegalStateException(ex: IllegalStateException, request: HttpServletRequest): ResponseEntity<ErrorResponse> {
        val errorResponse = ErrorResponse(
            status = HttpStatus.CONFLICT.value(),
            error = "Conflict",
            message = ex.message ?: "Resource conflict",
            path = request.requestURI
        )
        
        logger.warn("Illegal state on {}: {}", request.requestURI, ex.message)
        
        return ResponseEntity(errorResponse, HttpStatus.CONFLICT)
    }

    @ExceptionHandler(Exception::class)
    fun handleGenericException(ex: Exception, request: HttpServletRequest): ResponseEntity<ErrorResponse> {
        val errorResponse = ErrorResponse(
            status = HttpStatus.INTERNAL_SERVER_ERROR.value(),
            error = "Internal Server Error",
            message = "An unexpected error occurred",
            path = request.requestURI
        )
        
        logger.error("Unexpected error on {}: {}", request.requestURI, ex.message, ex)
        
        return ResponseEntity(errorResponse, HttpStatus.INTERNAL_SERVER_ERROR)
    }
}
