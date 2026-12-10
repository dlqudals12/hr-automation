import React from 'react'
import { Link } from 'react-router'
import { statusClass, statusLabels } from '../interfaces/inquiry.js'
import Icon from './Icon.jsx'

export function PrototypeTitle({ section, title, description, actions, parent }) {
  return <><div className="prototype-breadcrumb"><Link to="/prototype/dashboard">홈</Link><span>›</span>
    <span>{section}</span>{parent && <><span>›</span><span>{parent}</span></>}<span>›</span><strong>{title}</strong></div>
    <div className="prototype-page-heading"><div><h1>{title}</h1>{description && <p>{description}</p>}</div>
      <div className="prototype-page-actions">{actions}</div></div></>
}

export function PrototypeModal({ title, children, onClose, footer, wide = false }) {
  return <div className="prototype-modal-backdrop" role="presentation" onMouseDown={event => {
    if (event.target === event.currentTarget) onClose()
  }}><section className={`prototype-modal${wide ? ' wide' : ''}`} role="dialog" aria-modal="true" aria-label={title}>
    <header><h2>{title}</h2><button className="icon-button" aria-label="닫기" onClick={onClose}>×</button></header>
    <div className="prototype-modal-body">{children}</div>{footer && <footer>{footer}</footer>}</section></div>
}

export function PrototypeStatus({ value, type = 'inquiry' }) {
  if (type === 'inquiry') return <span className={statusClass(value)}>{statusLabels[value] || value}</span>
  return <span className={`prototype-state state-${String(value || 'idle').toLowerCase()}`}>{value || 'IDLE'}</span>
}

export function PrototypeEmpty({ children = '표시할 데이터가 없습니다.' }) {
  return <div className="prototype-empty"><Icon name="inbox" size={24} /><span>{children}</span></div>
}
