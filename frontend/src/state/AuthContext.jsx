import React, { createContext, useContext, useState } from 'react'
import { login as loginApi } from '../api/auth.js'

const AuthContext = createContext(null)

export function AuthProvider({ children }) {
  const [token, setToken] = useState(sessionStorage.getItem('token') || '')
  const [user, setUser] = useState(JSON.parse(sessionStorage.getItem('user') || 'null'))

  async function login(loginId, password) {
    const result = await loginApi(loginId, password)
    sessionStorage.setItem('token', result.token)
    sessionStorage.setItem('user', JSON.stringify(result.user))
    setToken(result.token)
    setUser(result.user)
  }

  function logout() {
    sessionStorage.clear()
    setToken('')
    setUser(null)
  }

  return <AuthContext.Provider value={{ token, user, login, logout }}>{children}</AuthContext.Provider>
}

export function useAuth() { return useContext(AuthContext) }
