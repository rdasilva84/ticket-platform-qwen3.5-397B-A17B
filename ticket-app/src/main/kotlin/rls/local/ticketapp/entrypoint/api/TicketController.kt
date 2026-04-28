package rls.local.ticketapp.entrypoint.api

import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import java.util.concurrent.ConcurrentHashMap
import java.util.UUID

@RestController
@RequestMapping("/api/tickets")
class TicketController {

  private val tickets = ConcurrentHashMap<String, TicketDto>()

  @PostMapping
  fun createTicket(@RequestBody request: CreateTicketRequest): ResponseEntity<TicketDto> {
    val id = UUID.randomUUID().toString()
    val ticket = TicketDto(id, request.eventId, request.name, request.price, request.quantity)
    tickets[id] = ticket
    return ResponseEntity.ok(ticket)
  }

  @GetMapping
  fun listTickets(): List<TicketDto> = tickets.values.toList()

  @GetMapping("/{id}")
  fun getTicket(@PathVariable id: String): ResponseEntity<TicketDto> {
    return tickets[id]?.let { ResponseEntity.ok(it) } ?: ResponseEntity.notFound().build()
  }

  data class CreateTicketRequest(
    val eventId: String,
    val name: String,
    val price: Double,
    val quantity: Int
  )

  data class TicketDto(
    val id: String,
    val eventId: String,
    val name: String,
    val price: Double,
    val quantity: Int
  )
}
