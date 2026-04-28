'use client'

import { createContext, useContext, useState, useEffect, ReactNode } from 'react'
import { authService } from '@/services/auth'
import type { User } from '@/types'

interface AuthContextType {
user: User | null
login: (username: string, password: string) => Promise<void>
register: (username: string, password: string, email: string) => Promise<void>
logout: () => void
isAuthenticated: boolean
}

const AuthContext = createContext<AuthContextType | undefined>(undefined)

export function AuthProvider({ children }: { children: ReactNode }) {
  const [user, setUser] = useState<User | null>(null)

  useEffect(() => {
    const token = localStorage.getItem('token')
    if (token) {
      // Simula usuário logado (em produção, validar token no backend)
      setUser({ username: 'user', role: 'USER' })
    }
  }, [])

  const login = async (username: string, password: string) => {
    const response = await authService.login({ username, password })
    authService.setToken(response.accessToken)
    setUser({ username, role: 'USER' })
  }

const register = async (username: string, password: string, email: string) => {
const response = await authService.register({ username, password, email })
authService.setToken(response.accessToken)
setUser({ username, role: 'USER' })
}

  const logout = () => {
    authService.logout()
    setUser(null)
  }

  return (
    <AuthContext.Provider
      value={{
        user,
        login,
        register,
        logout,
        isAuthenticated: !!user,
      }}
    >
      {children}
    </AuthContext.Provider>
  )
}

export function useAuth() {
  const context = useContext(AuthContext)
  if (context === undefined) {
    throw new Error('useAuth must be used within an AuthProvider')
  }
  return context
}
