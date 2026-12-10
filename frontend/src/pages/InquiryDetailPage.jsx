import React, { useEffect, useState } from 'react'
import { useNavigate, useParams } from 'react-router'
import { inquiry, inquiryHistory, changeInquiryStatus } from '../api/inquiries.js'
import { statuses, statusLabels, statusClass } from '../interfaces/inquiry.js'
import { useAuth } from '../state/AuthContext.jsx'
import PageHeader from '../components/PageHeader.jsx'

export default function InquiryDetailPage() {
  const { scope, id } = useParams()
  const { token } = useAuth()
  const navigate = useNavigate()
  const [item, setItem] = useState(null)
  const [history, setHistory] = useState([])
  const [nextStatus, setNextStatus] = useState('')
  const [saving, setSaving] = useState(false)
  const [error, setError] = useState('')

  useEffect(() => { inquiry(token, id).then(setItem).catch(e => setError(e.message)) }, [token, id])
  useEffect(() => { inquiryHistory(token, id).then(setHistory).catch(e => setError(e.message)) }, [token, id])

  async function saveStatus() {
    if (!nextStatus || nextStatus === item.inquiryStatus) return
    setSaving(true)
    setError('')
    try {
      const updated = await changeInquiryStatus(token, id, nextStatus)
      setItem(updated)
      setHistory(await inquiryHistory(token, id))
      setNextStatus('')
    } catch (failure) { setError(failure.message) }
    finally { setSaving(false) }
  }

  return <><PageHeader title="문의 상세" description="문의 정보와 처리 상태를 확인합니다." />
    {error && <p className="error" role="alert">{error}</p>}
    {!item ? <section className="panel"><p className="empty">문의 정보를 불러오는 중...</p></section> :
      <section className="panel"><button className="back" onClick={() => navigate(`/inquiries/${scope}`)}>← 목록으로</button>
        <h2>{item.title}</h2><div className="tabs"><b>문의 정보</b>{['분석 결과', '처리 조건', '작업 계획', '처리 결과'].map(t => <span key={t}>{t} · 준비 중</span>)}<b>처리 이력</b></div>
        <dl><dt>고객사 ID</dt><dd>{item.customerId}</dd><dt>출처</dt><dd>{item.sourceType}</dd>
          <dt>상태</dt><dd><span className={statusClass(item.inquiryStatus)}>{statusLabels[item.inquiryStatus]}</span></dd>
          <dt>상태 변경 일시</dt><dd>{item.statusChangedAt?.replace('T', ' ')}</dd>
          <dt>접수 일시</dt><dd>{item.receivedAt?.replace('T', ' ')}</dd></dl>
        <div className="status-editor"><label htmlFor="next-status">상태 변경</label>
          <select id="next-status" value={nextStatus} onChange={e => setNextStatus(e.target.value)}>
            <option value="">상태 선택</option>{statuses.filter(s => s !== item.inquiryStatus).map(s =>
              <option key={s} value={s}>{statusLabels[s]}</option>)}</select>
          <button className="primary" disabled={!nextStatus || saving} onClick={saveStatus}>변경 저장</button></div>
        <h3>문의 내용</h3><p className="body-text">{item.content}</p>
        <h3>상태 변경 이력</h3>
        {history.length === 0 ? <p className="empty">상태 변경 이력이 없습니다.</p> :
          <ul className="history-list">{history.map(entry => <li key={entry.id}>
            <span className={statusClass(entry.inquiryStatus)}>{statusLabels[entry.inquiryStatus]}</span>
            <span>{entry.previousStatus ? `${statusLabels[entry.previousStatus]} → ` : '최초 등록 → '}{statusLabels[entry.inquiryStatus]}</span>
            <small>{entry.changedBy} · {entry.changedAt?.replace('T', ' ')}</small></li>)}</ul>}
        <button onClick={() => window.open('/chat', '_blank', 'width=900,height=720')}>AI 대화방 열기</button>
        <button disabled title="자동 해결 실행은 후속 개발 범위입니다.">문제 해결 실행 준비 중</button>
      </section>}
  </>
}
