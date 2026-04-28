import { api } from '@/lib/api'
import type { Event } from '@/types'

export const eventsService = {
  async list() {
    const response = await api.get<Event[]>('/api/events')
    return response.data
  },

  async getById(id: string) {
    const response = await api.get<Event>(`/api/events/${id}`)
    return response.data
  },
}
