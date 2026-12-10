import React, { useEffect, useState } from 'react'
import { useNavigate, useParams } from 'react-router'
import { inquiries, inquiryStatusCounts } from '../api/inquiries.js'
import { scopes, statuses, statusLabels, statusClass } from '../interfaces/inquiry.js'
import { useAuth } from '../state/AuthContext.jsx'
import PageHeader from '../components/PageHeader.jsx'
import InquiryForm from '../components/InquiryForm.jsx'

const titles = { all: '전체 문의', my: '내 문의', group: '그룹 문의' }

export default function InquiryListPage() {
  const { scope } = useParams()
  const { token } = useAuth()
  const navigate = useNavigate()
  const [data, setData] = useState({ content: [], totalPages: 0 })
  const [page, setPage] = useState(0)
  const [keyword, setKeyword] = useState('')
  const [status, setStatus] = useState('')
  const [counts, setCounts] = useState({})
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [formOpen, setFormOpen] = useState(false)

  useEffect(() => {
    let active = true
    setLoading(true)
    if (!scopes[scope]) { setError('지원하지 않는 조회 범위입니다.'); setLoading(false); return }
    inquiries(token, { scope: scopes[scope], page, keyword, inquiryStatus: status })
      .then(result => active && setData(result))
      .catch(failure => active && setError(failure.message))
      .finally(() => active && setLoading(false))
    return () => { active = false }
  }, [token, scope, page, keyword, status])

  useEffect(() => {
    if (scopes[scope]) inquiryStatusCounts(token, scopes[scope]).then(setCounts).catch(e => setError(e.message))
  }, [token, scope])

  const items = data.content || []
  return <><PageHeader title={titles[scope] || '문의'} description="담당 고객사의 문의를 확인하고 처리합니다."
    action={<button className="primary" onClick={() => setFormOpen(true)}>+ 문의 등록</button>} />
    {error && <p className="error" role="alert">{error}</p>}
    <div className="stats"><div><small>전체 문의</small><strong>{Object.values(counts).reduce((sum, count) => sum + count, 0)}</strong></div>
      <div><small>처리 중</small><strong>{statuses.filter(s => !['COMPLETED', 'RESOLVED'].includes(s)).reduce((sum, s) => sum + (counts[s] || 0), 0)}</strong></div>
      <div><small>처리 완료</small><strong>{(counts.RESOLVED || 0) + (counts.COMPLETED || 0)}</strong></div></div>
    <div className="toolbar"><input placeholder="문의 제목 검색" aria-label="문의 제목 검색" value={keyword}
      onChange={e => { setKeyword(e.target.value); setPage(0) }} />
      <select aria-label="상태" value={status} onChange={e => { setStatus(e.target.value); setPage(0) }}>
        <option value="">전체 상태</option>{statuses.map(s => <option key={s} value={s}>{statusLabels[s]} ({counts[s] || 0})</option>)}</select></div>
    <section className="panel"><h2>{titles[scope]} 목록</h2>{loading ? <p className="empty">불러오는 중...</p>
      : items.length === 0 ? <p className="empty">표시할 문의가 없습니다.</p>
      : <div className="table-wrap"><table><thead><tr><th>No.</th><th>고객사</th><th>문의 제목</th><th>상태</th><th>등록일</th></tr></thead>
        <tbody>{items.map(item => <tr className="clickable" key={item.id} onClick={() => navigate(`/inquiries/${scope}/${item.id}`)}>
          <td>{item.id}</td><td>{item.customerId}</td><td>{item.title}</td><td><span className={statusClass(item.inquiryStatus)}>{statusLabels[item.inquiryStatus]}</span></td>
          <td>{item.receivedAt?.replace('T', ' ').slice(0, 16)}</td></tr>)}</tbody></table></div>}
      {data.totalPages > 1 && <div className="pagination"><button disabled={page === 0} onClick={() => setPage(page - 1)}>이전</button>
        <span>{page + 1} / {data.totalPages}</span><button disabled={page + 1 >= data.totalPages} onClick={() => setPage(page + 1)}>다음</button></div>}</section>
    {formOpen && <InquiryForm onClose={() => setFormOpen(false)} onSaved={item => navigate(`/inquiries/${scope}/${item.id}`)} />}
  </>
}
