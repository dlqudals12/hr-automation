import React from 'react'
import { BrowserRouter, Navigate, Route, Routes } from 'react-router'
import { AuthProvider, useAuth } from '../state/AuthContext.jsx'
import AppShell from '../layout/AppShell.jsx'
import LoginPage from '../pages/LoginPage.jsx'
import CatalogPage from '../pages/CatalogPage.jsx'
import PrototypePage from '../pages/PrototypePage.jsx'

function ProtectedRoutes() {
  const { token } = useAuth()
  return token ? <AppShell /> : <Navigate to="/login" replace />
}

function AppRoutes() {
  const { token } = useAuth()
  return <Routes>
    <Route path="/prototype/*" element={<PrototypePage />} />
    <Route path="/login" element={token ? <Navigate to="/users" replace /> : <LoginPage />} />
    <Route element={<ProtectedRoutes />}>
      <Route path="/" element={<Navigate to="/users" replace />} />
      <Route path="/users" element={<CatalogPage />} />
    </Route>
    <Route path="*" element={<Navigate to="/users" replace />} />
  </Routes>
}

export default function AppRouter() {
  return <AuthProvider><BrowserRouter><AppRoutes /></BrowserRouter></AuthProvider>
}
