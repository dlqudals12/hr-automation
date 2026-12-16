import { Link } from 'react-router'
import { inquiryStatusLabels, processorStatusLabels } from '../interfaces/inquiryApi.js'
import Icon from './Icon.jsx'

/** 실제 API 화면에서 프로토타입과 같은 시각 요소를 사용한다. */
export function WorkTitle({ section, parent, title, description, actions }) {
  return <><div className="prototype-breadcrumb"><Link to="/dashboard">홈</Link><span>›</span>
    <span>{section}</span>{parent && <><span>›</span><span>{parent}</span></>}<span>›</span><strong>{title}</strong></div>
    <div className="prototype-page-heading"><div><h1>{title}</h1>{description && <p>{description}</p>}</div>
      <div className="prototype-page-actions">{actions}</div></div></>
}

export function WorkStatus({ value, type = 'inquiry' }) {
  if (!value) return <span className="prototype-state">-</span>
  if (type === 'inquiry') return <span className={`badge status-${value.toLowerCase()}`}>{inquiryStatusLabels[value] || value}</span>
  return <span className={`prototype-state state-${value.toLowerCase()}`}>{processorStatusLabels[value] || value}</span>
}

export function WorkEmpty({ children = '표시할 데이터가 없습니다.' }) {
  return <div className="prototype-empty"><Icon name="inbox" size={24} /><span>{children}</span></div>
}

export function WorkModal({ title, children, onClose, footer, wide = false }) {
  return <div className="prototype-modal-backdrop" role="presentation" onMouseDown={event => {
    if (event.target === event.currentTarget) onClose()
  }}><section className={`prototype-modal${wide ? ' wide' : ''}`} role="dialog" aria-modal="true" aria-label={title}>
    <header><h2>{title}</h2><button className="icon-button" aria-label="닫기" onClick={onClose}>×</button></header>
    <div className="prototype-modal-body">{children}</div>{footer && <footer>{footer}</footer>}</section></div>
}
