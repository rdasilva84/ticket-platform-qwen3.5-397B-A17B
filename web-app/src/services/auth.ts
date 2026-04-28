import { api } from '@/lib/api'
import type { AuthToken } from '@/types'

export interface LoginRequest {
  username: string
  password: string
}

export interface RegisterRequest {
username: string
password: string
email: string
name?: string
}

export const authService = {
  async login(data: LoginRequest) {
    const response = await api.post<AuthToken>('/api/auth/login', data)
    return response.data
  },

  async register(data: RegisterRequest) {
    const response = await api.post<AuthToken>('/api/auth/register', data)
    return response.data
  },

  logout() {
    localStorage.removeItem('token')
  },

  setToken(token: string) {
    localStorage.setItem('token', token)
  },

  isAuthenticated(): boolean {
    return !!localStorage.getItem('token')
  },
}
