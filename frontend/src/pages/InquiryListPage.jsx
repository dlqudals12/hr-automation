import { useState } from 'react'
import { useQuery } from '@tanstack/react-query'
import { Link, useParams } from 'react-router'
import { inquiryApi } from '../api/inquiry.js'
import { WorkEmpty, WorkStatus, WorkTitle } from '../components/WorkUi.jsx'
import Icon from '../components/Icon.jsx'
import InquiryRegisterPage from './InquiryRegisterPage.jsx'
import { inquiryScopes, inquiryStatusLabels } from '../interfaces/inquiryApi.js'
import { useAuth } from '../state/AuthContext.jsx'

const labels = { all: '전체 문의', my: '내 문의', group: '그룹 문의' }
const emptyFilters = { projectId: '', inquiryStatus: '', keyword: '' }

/** 실제 목록 API의 검색과 페이징을 프로토타입 업무 목록 레이아웃에 표시한다. */
export default function InquiryListPage() {
  const { scope = 'all' } = useParams()
  const { token, user } = useAuth()
  const [filters, setFilters] = useState(emptyFilters)
  const [applied, setApplied] = useState(emptyFilters)
  const [page, setPage] = useState(0)
  const [registerOpen, setRegisterOpen] = useState(false)
  const params = { scope: inquiryScopes[scope] || inquiryScopes.all, page, size: 10,
    ...(applied.projectId && { projectId: applied.projectId }),
    ...(applied.inquiryStatus && { inquiryStatus: applied.inquiryStatus }),
    ...(applied.keyword && { keyword: applied.keyword }) }
  const inquiries = useQuery({ queryKey: ['inquiries', user?.id, params], queryFn: () => inquiryApi.list(token, params) })
  const projects = useQuery({ queryKey: ['projects', user?.id], queryFn: () => inquiryApi.projects(token) })
  const customers = useQuery({ queryKey: ['customers', user?.id], queryFn: () => inquiryApi.customers(token) })
  const rows = inquiries.data?.content || []

  function updateFilter(name, value) { setFilters(current => ({ ...current, [name]: value })) }

  return <><WorkTitle section="HR 운영" title={labels[scope] || labels.all} description="담당 범위의 문의를 검색하고 처리합니다."
    actions={<><button onClick={() => inquiries.refetch()}><Icon name="refresh" /> 새로고침</button>
      <button className="primary" onClick={() => setRegisterOpen(true)}><Icon name="plus" /> 문의 등록</button></>} />
    <section className="prototype-filter"><div className="prototype-filter-grid">
      <label>고객사<select disabled title="고객사별 문의 검색 API가 아직 없습니다."><option>전체</option></select></label>
      <label>프로젝트<select value={filters.projectId} onChange={event => updateFilter('projectId', event.target.value)}>
        <option value="">전체</option>{(projects.data || []).map(project =>
          <option key={project.id} value={project.id}>{project.projectName}</option>)}</select></label>
      <label>카테고리<select disabled title="카테고리별 문의 검색 API가 아직 없습니다."><option>전체</option></select></label>
      <label>문의 상태<select value={filters.inquiryStatus} onChange={event => updateFilter('inquiryStatus', event.target.value)}>
        <option value="">전체</option>{Object.entries(inquiryStatusLabels).map(([value, label]) =>
          <option key={value} value={value}>{label}</option>)}</select></label>
      <label>접수 경로<select disabled title="접수 경로별 문의 검색 API가 아직 없습니다."><option>전체</option></select></label>
      <label>담당자<select disabled title="담당자별 문의 검색 API가 아직 없습니다."><option>전체</option></select></label>
      <label>접수 시작일<input type="date" disabled title="접수 기간 검색 API가 아직 없습니다." /></label>
      <label>접수 종료일<input type="date" disabled title="접수 기간 검색 API가 아직 없습니다." /></label>
      <label className="prototype-keyword">검색어<input value={filters.keyword} onChange={event => updateFilter('keyword', event.target.value)}
        placeholder="문의 제목" onKeyDown={event => { if (event.key === 'Enter') { setApplied(filters); setPage(0) } }} /></label></div>
      <div className="prototype-filter-actions"><button onClick={() => { setFilters(emptyFilters); setApplied(emptyFilters); setPage(0) }}>초기화</button>
        <button className="primary" onClick={() => { setApplied(filters); setPage(0) }}><Icon name="search" /> 조회</button></div></section>
    <section className="prototype-section"><div className="prototype-section-head"><h2>문의 목록 <small>{inquiries.data?.totalElements ?? 0}건</small></h2></div>
      {inquiries.error && <p className="error" role="alert">{inquiries.error.message}</p>}
      {inquiries.isPending ? <WorkEmpty>목록을 불러오는 중입니다.</WorkEmpty> : <div className="prototype-table-wrap">
        <table className="prototype-data-table"><thead><tr><th>번호</th><th>고객사</th><th>프로젝트</th><th>카테고리</th><th>문의 제목</th>
          <th>접수 경로</th><th>문의 상태</th><th>AI 실행</th><th>담당자</th><th>접수 일시</th><th>최근 처리</th><th>작업 세션</th></tr></thead>
          <tbody>{rows.map(item => {
            const project = (projects.data || []).find(value => String(value.id) === String(item.projectId))
            const customer = (customers.data || []).find(value => String(value.id) === String(project?.customerId))
            return <tr key={item.id}><td>{item.id}</td><td>{customer?.customerName || '-'}</td>
            <td>{project?.projectName || item.projectId}</td><td>-</td>
            <td className="prototype-table-title"><Link to={`/inquiries/${scope}/${item.id}`}>{item.title}</Link></td>
            <td>-</td><td><WorkStatus value={item.inquiryStatus} /></td><td>-</td><td>-</td>
            <td>{item.createdAt?.replace('T', ' ').slice(0, 16)}</td><td>-</td><td><button className="prototype-link-button" disabled title="AI 작업 세션 API가 아직 없습니다.">열기</button></td></tr>
          })}</tbody></table>
        {!rows.length && <WorkEmpty>검색 조건에 맞는 문의가 없습니다.</WorkEmpty>}</div>}
      <div className="prototype-pagination"><span>총 {inquiries.data?.totalElements ?? 0}건 · {page + 1} / {Math.max(1, inquiries.data?.totalPages || 1)} 페이지</span>
        <button disabled={page === 0} onClick={() => setPage(value => value - 1)}>이전</button>
        <button disabled={page + 1 >= (inquiries.data?.totalPages || 1)} onClick={() => setPage(value => value + 1)}>다음</button></div></section>
    {registerOpen && <InquiryRegisterPage modal onClose={() => setRegisterOpen(false)} />}
  </>
}
