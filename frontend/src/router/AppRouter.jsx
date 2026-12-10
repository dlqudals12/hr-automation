import React from 'react'
import { BrowserRouter, Navigate, Route, Routes } from 'react-router'
import { AuthProvider, useAuth } from '../state/AuthContext.jsx'
import AppShell from '../layout/AppShell.jsx'
import LoginPage from '../pages/LoginPage.jsx'
import InquiryListPage from '../pages/InquiryListPage.jsx'
import InquiryDetailPage from '../pages/InquiryDetailPage.jsx'
import CatalogPage from '../pages/CatalogPage.jsx'
import DashboardPage from '../pages/DashboardPage.jsx'
import PlannedPage from '../pages/PlannedPage.jsx'
import PrototypePage from '../pages/PrototypePage.jsx'

function ProtectedRoutes() {
  const { token } = useAuth()
  return token ? <AppShell /> : <Navigate to="/login" replace />
}

function AppRoutes() {
  const { token } = useAuth()
  return <Routes>
    <Route path="/prototype/*" element={<PrototypePage />} />
    <Route path="/login" element={token ? <Navigate to="/inquiries/my" replace /> : <LoginPage />} />
    <Route element={<ProtectedRoutes />}>
      <Route path="/" element={<Navigate to="/inquiries/my" replace />} />
      <Route path="/dashboard" element={<DashboardPage />} />
      <Route path="/inquiries/:scope" element={<InquiryListPage />} />
      <Route path="/inquiries/:scope/:id" element={<InquiryDetailPage />} />
      <Route path="/catalog/:type" element={<CatalogPage />} />
      <Route path="/chat" element={<PlannedPage title="AI 대화방" />} />
      <Route path="/planned/:feature" element={<PlannedPage />} />
    </Route>
    <Route path="*" element={<Navigate to="/inquiries/my" replace />} />
  </Routes>
}

export default function AppRouter() {
  return <AuthProvider><BrowserRouter><AppRoutes /></BrowserRouter></AuthProvider>
}
