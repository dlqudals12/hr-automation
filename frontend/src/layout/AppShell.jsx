import React, { useEffect, useState } from 'react'
import { NavLink, Outlet, useLocation, useNavigate } from 'react-router'
import { settings, saveSettings } from '../api/auth.js'
import { navigation } from '../interfaces/navigation.js'
import { useAuth } from '../state/AuthContext.jsx'

export default function AppShell() {
  const { token, user, logout } = useAuth()
  const navigate = useNavigate()
  const location = useLocation()
  const current = Object.entries(navigation).find(([, links]) => links.some(link =>
    location.pathname.startsWith(link.path)))?.[0] || 'HR 운영'
  const [section, setSection] = useState(current)
  const [preference, setPreference] = useState({ theme: 'LIGHT', agentType: null, model: null, reasoningEffort: null })
  const sections = user?.role === 'ADMIN' ? navigation : { 'HR 운영': navigation['HR 운영'], 'AI 관리': navigation['AI 관리'] }

  useEffect(() => { setSection(current) }, [current])
  useEffect(() => { settings(token).then(setPreference).catch(() => {}) }, [token])

  async function toggleTheme() {
    const next = { ...preference, theme: preference.theme === 'DARK' ? 'LIGHT' : 'DARK' }
    try { setPreference(await saveSettings(token, next)) }
    catch { setPreference(next) }
  }

  return <div className={preference.theme === 'DARK' ? 'app dark' : 'app'}>
    <header><div className="brand"><span className="brand-mark">H</span><strong>HR Automation</strong></div>
      <nav>{Object.keys(sections).map(name => <button key={name} className={section === name ? 'active' : ''}
        onClick={() => { setSection(name); navigate(navigation[name][0].path) }}>{name}</button>)}</nav>
      <div className="header-actions"><button onClick={toggleTheme} title="테마 변경">{preference.theme === 'DARK' ? '☀' : '☾'}</button>
        <span>{user?.userName}</span><button onClick={() => { logout(); navigate('/login') }}>로그아웃</button></div></header>
    <aside><div className="side-title">{section}</div>{(sections[section] || sections['HR 운영']).map(link =>
      <NavLink key={link.path} to={link.path} className={({ isActive }) => isActive ? 'selected' : ''}>{link.label}</NavLink>)}</aside>
    <main className="content"><Outlet /></main>
  </div>
}
