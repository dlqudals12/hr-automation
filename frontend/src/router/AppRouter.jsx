import React from 'react'
import { BrowserRouter, Navigate, Route, Routes, useLocation, useParams } from 'react-router'
import { AuthProvider, useAuth } from '../state/AuthContext.jsx'
import AppShell from '../layout/AppShell.jsx'
import LoginPage from '../pages/LoginPage.jsx'
import CatalogPage from '../pages/CatalogPage.jsx'
import PrototypePage from '../pages/PrototypePage.jsx'
import InquiryDashboardPage from '../pages/InquiryDashboardPage.jsx'
import InquiryListPage from '../pages/InquiryListPage.jsx'
import InquiryRegisterPage from '../pages/InquiryRegisterPage.jsx'
import InquiryDetailPage from '../pages/InquiryDetailPage.jsx'
import AgentAccountPage from '../pages/AgentAccountPage.jsx'
import AgentSettingsPage from '../pages/AgentSettingsPage.jsx'
import AgentInstructionPage from '../pages/AgentInstructionPage.jsx'
import PendingFeaturePage from '../pages/PendingFeaturePage.jsx'
import { catalogConfigs } from '../interfaces/catalog.js'
import { inquiryDetailPath, inquiryDetailPattern } from './inquiryRoutes.js'

function ProtectedRoutes() {
  const { token, ready } = useAuth()
  if (!ready) return <div className="prototype-login"><section>로그인 상태를 확인하는 중입니다.</section></div>
  return token ? <AppShell /> : <Navigate to="/login" replace />
}

function LegacyInquiryDetailRoute() {
  const { scope, inquiryId } = useParams()
  const { search, hash } = useLocation()
  if (!['all', 'my', 'group'].includes(scope)) return <PendingFeaturePage />
  return <Navigate to={inquiryDetailPath(inquiryId) + search + hash} state={{ inquiryListScope: scope }} replace />
}

function AppRoutes() {
  const { token, ready } = useAuth()
  return <Routes>
    <Route path="/prototype/*" element={<PrototypePage />} />
    <Route path="/login" element={!ready ? <div className="prototype-login"><section>로그인 상태를 확인하는 중입니다.</section></div> :
      token ? <Navigate to="/dashboard" replace /> : <LoginPage />} />
    <Route element={<ProtectedRoutes />}>
      <Route path="/" element={<Navigate to="/dashboard" replace />} />
      <Route path="/dashboard" element={<InquiryDashboardPage />} />
      <Route path="/inquiries/new" element={<InquiryRegisterPage />} />
      <Route path="/inquiries/:scope" element={<InquiryListPage />} />
      <Route path={inquiryDetailPattern} element={<InquiryDetailPage />} />
      <Route path="/inquiries/:scope/:inquiryId" element={<LegacyInquiryDetailRoute />} />
      <Route path="/users" element={<Navigate to="/catalog/users" replace />} />
      {Object.entries(catalogConfigs).map(([type, config]) =>
        <Route key={type} path={config.path} element={<CatalogPage type={type} />} />)}
      <Route path="/catalog/customers" element={<CatalogPage type="customers" />} />
      <Route path="/catalog/projects" element={<CatalogPage type="projects" />} />
      <Route path="/ai/agents" element={<AgentSettingsPage />} />
      <Route path="/ai/accounts" element={<AgentAccountPage />} />
      <Route path="/ai/instructions/company" element={<AgentInstructionPage key="company" />} />
      <Route path="/ai/instructions/company-project" element={<AgentInstructionPage key="company-project" projectMode />} />
      <Route path="*" element={<PendingFeaturePage />} />
    </Route>
    <Route path="*" element={<Navigate to="/dashboard" replace />} />
  </Routes>
}

export default function AppRouter() {
  return <AuthProvider><BrowserRouter><AppRoutes /></BrowserRouter></AuthProvider>
}
