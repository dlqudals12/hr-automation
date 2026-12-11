import React, { useEffect, useState } from 'react'
import { Link, NavLink, useLocation, useNavigate } from 'react-router'
import { prototypeNavigation, prototypeMenu } from '../interfaces/prototypeNavigation.js'
import { usePrototype } from '../state/PrototypeContext.jsx'
import Icon from '../components/Icon.jsx'

const sections = Object.keys(prototypeNavigation)

export default function PrototypeShell({ children }) {
  const location = useLocation()
  const navigate = useNavigate()
  const { data, setData, reset } = usePrototype()
  const activeItem = prototypeMenu.find(item => location.pathname === `/prototype${item.path}` ||
    location.pathname.startsWith(`/prototype${item.path}/`))
  const activeSection = activeItem?.section || 'HR 운영'
  const [section, setSection] = useState(activeSection)
  const [collapsed, setCollapsed] = useState(false)
  const [closedGroups, setClosedGroups] = useState([])
  const [menu, setMenu] = useState('')
  const dark = data.preferences?.theme === 'DARK'

  useEffect(() => { setSection(activeSection) }, [activeSection])

  function chooseSection(next) {
    setSection(next)
    navigate(`/prototype${prototypeNavigation[next][0].items[0].path}`)
  }

  function toggleGroup(group) {
    setClosedGroups(current => current.includes(group) ? current.filter(item => item !== group) : [...current, group])
  }

  function toggleTheme() {
    setData(current => ({ ...current, preferences: { ...current.preferences, theme: dark ? 'LIGHT' : 'DARK' } }))
  }

  return <div className={`prototype-workspace${dark ? ' dark' : ''}${collapsed ? ' sidebar-collapsed' : ''}`}>
    <header className="prototype-topbar"><button className="icon-button" aria-label="사이드바 접기 또는 펼치기"
      onClick={() => setCollapsed(value => !value)}><Icon name="menu" /></button>
      <Link to="/prototype" className="prototype-logo"><span className="prototype-logo-mark">H</span> HR Automation</Link>
      <nav className="prototype-global-nav">{sections.map(name => <button key={name}
        className={section === name ? 'active' : ''} onClick={() => chooseSection(name)}>{name}</button>)}</nav>
      <div className="prototype-top-actions"><span className="prototype-demo-label">PROTOTYPE</span>
        <button className="icon-button" aria-label="알림" onClick={() => setMenu(menu === 'alerts' ? '' : 'alerts')}><Icon name="bell" /></button>
        <button className="icon-button" aria-label="테마 변경" onClick={toggleTheme}>{dark ? '☀' : '☾'}</button>
        <button className="prototype-user" onClick={() => setMenu(menu === 'user' ? '' : 'user')}><span className="prototype-avatar">이</span> 이관리 <span>⌄</span></button>
        {menu && <div className="prototype-dropdown">{menu === 'alerts' ? <><strong>알림</strong>
          <Link to="/prototype/inquiries/all/1001" onClick={() => setMenu('')}>새 문의 1001이 접수되었습니다.</Link>
          <Link to="/prototype/ai/runs" onClick={() => setMenu('')}>AI 실행 현황 보기</Link></> : <>
          <Link to="/prototype/preferences" onClick={() => setMenu('')}>개인 설정</Link>
          <button onClick={() => { reset(); setMenu('') }}>예시 데이터 초기화</button>
          <Link to="/prototype/login" onClick={() => setMenu('')}>로그아웃 화면</Link></>}</div>}</div></header>
    <aside className="prototype-sidebar"><div className="prototype-sidebar-head"><span>WORKSPACE</span>
      <button className="icon-button" aria-label="사이드바 접기" onClick={() => setCollapsed(value => !value)}><Icon name="menu" /></button></div>
      {prototypeNavigation[section].map(group => <div className="prototype-menu-group" key={group.group}>
        <button className="prototype-group-toggle" onClick={() => toggleGroup(group.group)}
          title={group.group}><span>{group.group}</span><span>{closedGroups.includes(group.group) ? '⌄' : '⌃'}</span></button>
        {!closedGroups.includes(group.group) && group.items.map(item => <NavLink key={item.path}
          to={`/prototype${item.path}`} title={item.label}
          className={({ isActive }) => isActive || activeItem?.path === item.path ? 'active' : ''}>
          <Icon name={item.icon} /><span>{item.label}</span></NavLink>)}</div>)}</aside>
    <main className="prototype-main"><div className="prototype-demo-strip">화면 검토용 예시 · 입력값은 이 브라우저에만 저장됩니다. 실제 AI 계정·터미널·운영 시스템에 연결되지 않습니다.</div>
      {children}</main>
  </div>
}
