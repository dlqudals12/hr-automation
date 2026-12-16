import React, { createContext, useContext, useEffect, useState } from 'react'
import { login as loginApi, logout as logoutApi, refresh as refreshApi } from '../api/auth.js'
import { useQueryClient } from '@tanstack/react-query'

const AuthContext = createContext(null)

export function AuthProvider({ children }) {
  const queryClient = useQueryClient()
  const [token, setToken] = useState(sessionStorage.getItem('user') ? 'cookie' : '')
  const [user, setUser] = useState(JSON.parse(sessionStorage.getItem('user') || 'null'))
  const [ready, setReady] = useState(!sessionStorage.getItem('user'))

  async function login(loginId, password) {
    const result = await loginApi(loginId, password)
    sessionStorage.setItem('user', JSON.stringify(result.user))
    setToken('cookie')
    setUser(result.user)
  }

  function clearSession() {
    queryClient.clear()
    sessionStorage.removeItem('user')
    sessionStorage.removeItem('token')
    setToken('')
    setUser(null)
    setReady(true)
  }

  async function logout() {
    try { await logoutApi() } finally { clearSession() }
  }

  useEffect(() => {
    window.addEventListener('hr:auth-expired', clearSession)
    return () => window.removeEventListener('hr:auth-expired', clearSession)
  }, [queryClient])

  useEffect(() => {
    if (!sessionStorage.getItem('user')) return
    let active = true
    refreshApi().then(() => { if (active) setReady(true) })
      .catch(() => { if (active) clearSession() })
    return () => { active = false }
  }, [])

  return <AuthContext.Provider value={{ token, user, ready, login, logout }}>{children}</AuthContext.Provider>
}

export function useAuth() { return useContext(AuthContext) }
