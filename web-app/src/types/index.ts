export interface Event {
  id: string
  name: string
  description: string
  venue: string
  eventDate: string
  totalCapacity: number
  availableTickets: number
  ticketPrice: number
}

export interface Purchase {
  id: string
  eventId: string
  customerId: string
  ticketCount: number
  totalAmount: number
  status: 'PENDING' | 'CONFIRMED' | 'CANCELLED'
  purchaseDate: string
}

export interface Ticket {
  id: string
  eventId: string
  purchaserId: string
  quantity: number
  unitPrice: number
  totalPrice: number
  purchaseDate: string
  status: 'ACTIVE' | 'CANCELLED' | 'USED'
}

export interface User {
  username: string
  role: 'USER' | 'ADMIN' | 'SELLER' | 'PAYMENT'
}

export interface AuthToken {
  accessToken: string
  refreshToken: string
  expiresIn: number
}
