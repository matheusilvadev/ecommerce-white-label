'use client'

import { createContext, useContext, useEffect, useState } from 'react'
import axios from 'axios'
import { setAccessToken, clearAccessToken } from '@/lib/auth'
import type { UserProfile } from '@/types/api'

interface AuthCtx {
  user: UserProfile | null
  isLoading: boolean
  login: (email: string, password: string) => Promise<void>
  logout: () => Promise<void>
}

const AuthContext = createContext<AuthCtx | null>(null)

export function AuthProvider({ children }: { children: React.ReactNode }) {
  const [user, setUser]       = useState<UserProfile | null>(null)
  const [isLoading, setLoading] = useState(true)

  async function refresh() {
    try {
      const base = process.env.NEXT_PUBLIC_API_URL ?? 'http://localhost:8080'
      const { data } = await axios.post(`${base}/auth/refresh`, {}, { withCredentials: true })
      setAccessToken(data.data.accessToken)
      const { data: profile } = await axios.get(`${base}/users/me`, {
        headers: { Authorization: `Bearer ${data.data.accessToken}` },
      })
      const u: UserProfile = profile.data
      if (u.role !== 'ADMIN') {
        clearAccessToken()
        setUser(null)
        return
      }
      setUser(u)
    } catch {
      clearAccessToken()
      setUser(null)
    }
  }

  async function login(email: string, password: string) {
    const base = process.env.NEXT_PUBLIC_API_URL ?? 'http://localhost:8080'
    const { data } = await axios.post(
      `${base}/auth/login`,
      { email, password },
      { withCredentials: true }
    )
    setAccessToken(data.data.accessToken)
    const { data: profile } = await axios.get(`${base}/users/me`, {
      headers: { Authorization: `Bearer ${data.data.accessToken}` },
    })
    const u: UserProfile = profile.data
    if (u.role !== 'ADMIN') {
      clearAccessToken()
      throw new Error('Acesso restrito a administradores.')
    }
    setUser(u)
  }

  async function logout() {
    try {
      const base = process.env.NEXT_PUBLIC_API_URL ?? 'http://localhost:8080'
      await axios.post(`${base}/auth/logout`, {}, { withCredentials: true })
    } finally {
      clearAccessToken()
      setUser(null)
    }
  }

  useEffect(() => {
    refresh().finally(() => setLoading(false))
  }, [])

  return (
    <AuthContext.Provider value={{ user, isLoading, login, logout }}>
      {children}
    </AuthContext.Provider>
  )
}

export function useAuth(): AuthCtx {
  const ctx = useContext(AuthContext)
  if (!ctx) throw new Error('useAuth must be used inside AuthProvider')
  return ctx
}
