import { api } from '@/lib/api'
import type { Purchase, Ticket } from '@/types'

export interface PurchaseTicketRequest {
  eventId: string
  customerId: string
  quantity: number
}

export const purchasesService = {
  async create(data: PurchaseTicketRequest) {
    const response = await api.post<Purchase>('/api/purchases', data)
    return response.data
  },

  async confirm(purchaseId: string) {
    const response = await api.post<Purchase>(`/api/purchases/${purchaseId}/confirm`)
    return response.data
  },

  async cancel(purchaseId: string) {
    const response = await api.post<Purchase>(`/api/purchases/${purchaseId}/cancel`)
    return response.data
  },

  async listByCustomer(customerId: string) {
    const response = await api.get<Purchase[]>(`/api/purchases?customerId=${customerId}`)
    return response.data
  },

  async getTickets(purchaseId: string) {
    const response = await api.get<Ticket[]>(`/api/purchases/${purchaseId}/tickets`)
    return response.data
  },
}
