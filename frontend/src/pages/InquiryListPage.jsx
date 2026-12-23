import { useState } from 'react'
import { useQuery } from '@tanstack/react-query'
import { Link, useParams } from 'react-router'
import { inquiryApi } from '../api/inquiry.js'
import { WorkEmpty, WorkStatus, WorkTitle } from '../components/WorkUi.jsx'
import Icon from '../components/Icon.jsx'
import InquiryRegisterPage from './InquiryRegisterPage.jsx'
import { inquiryScopes, inquiryStatusLabels } from '../interfaces/inquiryApi.js'
import { useAuth } from '../state/AuthContext.jsx'
import { inquiryDetailPath } from '../router/inquiryRoutes.js'

const labels = { all: '전체 문의', my: '내 문의', group: '그룹 문의' }
const emptyFilters = { customerId: '', projectId: '', categoryId: '', assigneeId: '',
  inquiryStatus: '', receivedFrom: '', receivedTo: '', keyword: '' }

/** 실제 목록 API의 검색과 페이징을 프로토타입 업무 목록 레이아웃에 표시한다. */
export default function InquiryListPage() {
  const { scope = 'all' } = useParams()
  const { token, user } = useAuth()
  const [filters, setFilters] = useState(emptyFilters)
  const [applied, setApplied] = useState(emptyFilters)
  const [page, setPage] = useState(0)
  const [registerOpen, setRegisterOpen] = useState(false)
  const params = { scope: inquiryScopes[scope] || inquiryScopes.all, page, size: 10,
    ...Object.fromEntries(Object.entries(applied).filter(([, value]) => value !== '')) }
  const inquiries = useQuery({ queryKey: ['inquiries', user?.id, params], queryFn: () => inquiryApi.list(token, params) })
  const projects = useQuery({ queryKey: ['projects', user?.id], queryFn: () => inquiryApi.projects(token) })
  const customers = useQuery({ queryKey: ['customers', user?.id], queryFn: () => inquiryApi.customers(token) })
  const categories = useQuery({ queryKey: ['inquiry-categories', user?.id], queryFn: () => inquiryApi.categories(token) })
  const users = useQuery({ queryKey: ['user-options', user?.id], queryFn: () => inquiryApi.users(token) })
  const rows = inquiries.data?.content || []
  const projectOptions = (projects.data || []).filter(project => project.useYn &&
    (!filters.customerId || String(project.customerId) === String(filters.customerId)))

  function updateFilter(name, value) { setFilters(current => ({ ...current, [name]: value })) }

  return <><WorkTitle section="HR 운영" title={labels[scope] || labels.all} description="담당 범위의 문의를 검색하고 처리합니다."
    actions={<><button onClick={() => inquiries.refetch()}><Icon name="refresh" /> 새로고침</button>
      <button className="primary" onClick={() => setRegisterOpen(true)}><Icon name="plus" /> 문의 등록</button></>} />
    <section className="prototype-filter"><div className="prototype-filter-grid">
      <label>고객사<select value={filters.customerId} onChange={event => setFilters(current => ({
        ...current, customerId: event.target.value, projectId: '' }))}>
        <option value="">전체</option>{(customers.data || []).map(customer =>
          <option key={customer.id} value={customer.id}>{customer.customerName}</option>)}</select></label>
      <label>프로젝트<select value={filters.projectId} onChange={event => updateFilter('projectId', event.target.value)}>
        <option value="">전체</option>{projectOptions.map(project =>
          <option key={project.id} value={project.id}>{project.projectName}</option>)}</select></label>
      <label>카테고리<select value={filters.categoryId} onChange={event => updateFilter('categoryId', event.target.value)}>
        <option value="">전체</option>{(categories.data || []).map(category =>
          <option key={category.id} value={category.id}>{category.categoryName}</option>)}</select></label>
      <label>문의 상태<select value={filters.inquiryStatus} onChange={event => updateFilter('inquiryStatus', event.target.value)}>
        <option value="">전체</option>{Object.entries(inquiryStatusLabels).map(([value, label]) =>
          <option key={value} value={value}>{label}</option>)}</select></label>
      <label>담당자<select value={filters.assigneeId} onChange={event => updateFilter('assigneeId', event.target.value)}>
        <option value="">전체</option>{(users.data || []).map(assignee =>
          <option key={assignee.id} value={assignee.id}>{assignee.userName}</option>)}</select></label>
      <label>접수 시작일<input type="date" value={filters.receivedFrom} onChange={event => updateFilter('receivedFrom', event.target.value)} /></label>
      <label>접수 종료일<input type="date" value={filters.receivedTo} onChange={event => updateFilter('receivedTo', event.target.value)} /></label>
      <label className="prototype-keyword">검색어<input value={filters.keyword} onChange={event => updateFilter('keyword', event.target.value)}
        placeholder="문의 제목" onKeyDown={event => { if (event.key === 'Enter') { setApplied(filters); setPage(0) } }} /></label></div>
      <div className="prototype-filter-actions"><button onClick={() => { setFilters(emptyFilters); setApplied(emptyFilters); setPage(0) }}>초기화</button>
        <button className="primary" onClick={() => { setApplied(filters); setPage(0) }}><Icon name="search" /> 조회</button></div></section>
    <section className="prototype-section"><div className="prototype-section-head"><h2>문의 목록 <small>{inquiries.data?.totalElements ?? 0}건</small></h2></div>
      {inquiries.error && <p className="error" role="alert">{inquiries.error.message}</p>}
      {(projects.error || categories.error || users.error) && <p className="error" role="alert">검색 선택 항목을 불러오지 못했습니다.</p>}
      {inquiries.isPending ? <WorkEmpty>목록을 불러오는 중입니다.</WorkEmpty> : <div className="prototype-table-wrap">
        <table className="prototype-data-table"><thead><tr><th>번호</th><th>고객사</th><th>프로젝트</th><th>카테고리</th><th>문의 제목</th>
          <th>문의 상태</th><th>담당자</th><th>접수 일시</th></tr></thead>
          <tbody>{rows.map(item => {
            const project = (projects.data || []).find(value => String(value.id) === String(item.projectId))
            const customer = (customers.data || []).find(value => String(value.id) === String(item.customerId))
            const category = (categories.data || []).find(value => String(value.id) === String(item.categoryId))
            const assignee = (users.data || []).find(value => String(value.id) === String(item.userId))
            return <tr key={item.id}><td>{item.id}</td><td>{customer?.customerName || '-'}</td>
            <td>{project?.projectName || item.projectId}</td><td>{category?.categoryName || item.categoryId || '미분류'}</td>
            <td className="prototype-table-title"><Link to={inquiryDetailPath(item.id)} state={{ inquiryListScope: scope }}>{item.title}</Link></td>
            <td><WorkStatus value={item.inquiryStatus} /></td><td>{assignee?.userName || item.userId || '미지정'}</td>
            <td>{item.createdAt?.replace('T', ' ').slice(0, 16)}</td></tr>
          })}</tbody></table>
        {!rows.length && <WorkEmpty>검색 조건에 맞는 문의가 없습니다.</WorkEmpty>}</div>}
      <p className="prototype-muted">접수 경로와 AI 작업 세션은 조회 API가 준비되면 목록에 연결됩니다.</p>
      <div className="prototype-pagination"><span>총 {inquiries.data?.totalElements ?? 0}건 · {page + 1} / {Math.max(1, inquiries.data?.totalPages || 1)} 페이지</span>
        <button disabled={page === 0} onClick={() => setPage(value => value - 1)}>이전</button>
        <button disabled={page + 1 >= (inquiries.data?.totalPages || 1)} onClick={() => setPage(value => value + 1)}>다음</button></div></section>
    {registerOpen && <InquiryRegisterPage modal onClose={() => setRegisterOpen(false)} />}
  </>
}
