import React from 'react'
import { Link } from 'react-router'
import { usePrototype } from '../../state/PrototypeContext.jsx'
import { PrototypeTitle, PrototypeStatus, PrototypeEmpty } from '../../components/PrototypeUi.jsx'

const open = inquiry => !['COMPLETED', 'RESOLVED'].includes(inquiry.inquiryStatus)

export default function PrototypeDashboard() {
  const { data } = usePrototype()
  const inquiries = data.inquiries || []
  const summary = [
    ['미처리 문의', inquiries.filter(item => item.inquiryStatus === 'RECEIVED').length],
    ['분석 중', inquiries.filter(item => item.inquiryStatus === 'ANALYZING').length],
    ['해결 진행 중', inquiries.filter(item => item.inquiryStatus === 'RESOLVING').length],
    ['검증 중', inquiries.filter(item => item.inquiryStatus === 'VERIFYING').length],
    ['완료', inquiries.filter(item => item.inquiryStatus === 'COMPLETED').length]
  ]
  const sections = [
    ['내 미처리 문의', inquiries.filter(item => item.assignee === '김담당' && open(item)), '/prototype/inquiries/my'],
    ['그룹 미처리 문의', inquiries.filter(open), '/prototype/inquiries/group'],
    ['최근 접수 문의', inquiries.slice(0, 4), '/prototype/inquiries/all']
  ]

  return <><PrototypeTitle section="HR 운영" title="업무 대시보드" description="오늘 처리할 문의와 AI 작업을 확인합니다."
    actions={<Link className="prototype-button primary" to="/prototype/inquiries/my">내 문의로 이동</Link>} />
    <div className="prototype-summary">{summary.map(([label, count]) => <div key={label}><span>{label}</span><strong>{count}</strong></div>)}</div>
    <div className="prototype-dashboard-grid">{sections.map(([title, rows, href]) => <section className="prototype-section" key={title}>
      <div className="prototype-section-head"><h2>{title}</h2><Link to={href}>전체 보기 ›</Link></div>
      {rows.length ? <table><thead><tr><th>번호</th><th>문의 제목</th><th>고객사</th><th>상태</th></tr></thead>
        <tbody>{rows.map(item => <tr key={item.id}><td>{item.id}</td>
          <td><Link to={`/prototype/inquiries/all/${item.id}`}>{item.title}</Link></td><td>{item.customer}</td>
          <td><PrototypeStatus value={item.inquiryStatus} /></td></tr>)}</tbody></table> : <PrototypeEmpty />}</section>)}</div>
    <div className="prototype-dashboard-grid"><section className="prototype-section"><div className="prototype-section-head"><h2>현재 AI 실행 중인 작업</h2><Link to="/prototype/ai/runs">실행 현황 ›</Link></div>
      {Object.entries(data.chats || {}).filter(([, chat]) => chat.status === 'RUNNING').length ?
        Object.entries(data.chats).filter(([, chat]) => chat.status === 'RUNNING').map(([id, chat]) =>
          <p key={id}><Link to={`/prototype/chats?room=${id}`}>{chat.title || id}</Link> · 실행 중</p>) :
        <PrototypeEmpty>실행 중인 AI 작업이 없습니다.</PrototypeEmpty>}</section>
      <section className="prototype-section"><div className="prototype-section-head"><h2>최근 완료 작업</h2><Link to="/prototype/executions">실행 이력 ›</Link></div>
        {inquiries.filter(item => item.inquiryStatus === 'COMPLETED').map(item =>
          <p key={item.id}><Link to={`/prototype/inquiries/all/${item.id}`}>{item.title}</Link> · {item.statusChangedAt}</p>)}</section></div></>
}
