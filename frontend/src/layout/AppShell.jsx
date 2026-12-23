import { useEffect, useState } from 'react'
import { Link, NavLink, Outlet, useLocation, useNavigate } from 'react-router'
import { settings, saveSettings } from '../api/auth.js'
import Icon from '../components/Icon.jsx'
import InquiryAnalysisNotifications from '../components/InquiryAnalysisNotifications.jsx'
import { navigation, menuItems } from '../interfaces/navigation.js'
import { useAuth } from '../state/AuthContext.jsx'
import { useGlobalSse } from '../state/useGlobalSse.js'

const sections = Object.keys(navigation)

/** 실제 API 화면의 공통 작업 공간이다. */
export default function AppShell() {
  const { token, user, logout } = useAuth()
  useGlobalSse(token)
  const navigate = useNavigate()
  const location = useLocation()
  const activeSection = menuItems.find(item => location.pathname === item.path ||
    location.pathname.startsWith(`${item.path}/`))?.section || 'HR 운영'
  const [section, setSection] = useState(activeSection)
  const [collapsed, setCollapsed] = useState(false)
  const [menu, setMenu] = useState('')
  const [preference, setPreference] = useState({ theme: 'LIGHT' })
  const dark = preference.theme === 'DARK'

  useEffect(() => { setSection(activeSection) }, [activeSection])
  useEffect(() => { settings(token).then(setPreference).catch(() => {}) }, [token])

  async function toggleTheme() {
    const next = { ...preference, theme: dark ? 'LIGHT' : 'DARK' }
    try {
      await saveSettings(token, { theme: next.theme, model: next.model, reasoningEffort: next.reasoningEffort })
      setPreference(await settings(token))
    }
    catch { setPreference(next) }
  }

  return <div className={`prototype-workspace${dark ? ' dark' : ''}${collapsed ? ' sidebar-collapsed' : ''}`}>
    <header className="prototype-topbar"><button className="icon-button" aria-label="사이드바 접기 또는 펼치기"
      onClick={() => setCollapsed(value => !value)}><Icon name="menu" /></button>
      <Link to="/dashboard" className="prototype-logo"><span className="prototype-logo-mark">H</span> HR Automation</Link>
      <nav className="prototype-global-nav">{sections.map(name => <button key={name}
        className={section === name ? 'active' : ''} onClick={() => { setSection(name); navigate(navigation[name][0].items[0].path) }}>{name}</button>)}</nav>
      <div className="prototype-top-actions"><button className="icon-button" aria-label="테마 변경" onClick={toggleTheme}>{dark ? '☀' : '☾'}</button>
        <button className="prototype-user" onClick={() => setMenu(menu ? '' : 'user')}><span className="prototype-avatar">{user?.userName?.slice(0, 1) || 'U'}</span>
          {user?.userName || user?.loginId} <span>⌄</span></button>
        {menu && <div className="prototype-dropdown"><button onClick={async () => { setMenu(''); await logout(); navigate('/login') }}>로그아웃</button></div>}</div></header>
    <aside className="prototype-sidebar"><div className="prototype-sidebar-head"><span>WORKSPACE</span>
      <button className="icon-button" aria-label="사이드바 접기" onClick={() => setCollapsed(value => !value)}><Icon name="menu" /></button></div>
      {navigation[section].map(group => <div className="prototype-menu-group" key={group.group}>
        <div className="prototype-group-toggle"><span>{group.group}</span></div>
        {group.items.map(item => <NavLink key={item.path} to={item.path} title={item.label}
          className={({ isActive }) => isActive ? 'active' : ''}><Icon name={item.icon || 'settings'} /><span>{item.label}</span></NavLink>)}
      </div>)}</aside>
    <main className="prototype-main"><Outlet /></main>
    <InquiryAnalysisNotifications userId={user?.id} dark={dark} />
  </div>
}
