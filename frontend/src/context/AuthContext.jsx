import { createContext, useContext, useEffect, useState, useCallback } from 'react'
import client from '../api/client'

const AuthContext = createContext(null)

export const homeFor = (user) => {
  if (!user) return '/login'
  if (user.role === 'ROLE_ADMIN') return '/admin'
  if (user.role === 'ROLE_FACULTY') return '/faculty'
  return '/student'
}

export function AuthProvider({ children }) {
  const [user, setUser] = useState(null)
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    const token = localStorage.getItem('sms_token')
    if (!token) {
      setLoading(false)
      return
    }
    client
      .get('/auth/me')
      .then((res) => setUser(res.data.data))
      .catch(() => localStorage.removeItem('sms_token'))
      .finally(() => setLoading(false))
  }, [])

  const login = useCallback(async (email, password) => {
    const res = await client.post('/auth/login', { email, password })
    const token = res.data?.data?.token
    if (token) localStorage.setItem('sms_token', token)
    const me = await client.get('/auth/me')
    setUser(me.data.data)
    return me.data.data
  }, [])

  const logout = useCallback(async () => {
    try {
      await client.post('/auth/logout')
    } catch {
      /* ignore */
    }
    localStorage.removeItem('sms_token')
    setUser(null)
  }, [])

  return (
    <AuthContext.Provider value={{ user, loading, login, logout }}>
      {children}
    </AuthContext.Provider>
  )
}

export const useAuth = () => useContext(AuthContext)
