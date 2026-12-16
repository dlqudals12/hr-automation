import React, { useMemo, useState } from 'react'
import { Link, useNavigate } from 'react-router'
import { usePrototype } from '../../state/PrototypeContext.jsx'
import { usePrototypeChatDialog } from '../../state/PrototypeChatDialogContext.jsx'
import { statuses, statusLabels } from '../../interfaces/inquiry.js'
import { PrototypeTitle, PrototypeStatus, PrototypeModal, PrototypeEmpty } from '../../components/PrototypeUi.jsx'
import Icon from '../../components/Icon.jsx'
import PrototypeAttachmentInput from '../../components/PrototypeAttachmentInput.jsx'

const labels = { all: '전체 문의', my: '내 문의', group: '그룹 문의' }
const initialFilters = { customer: '', project: '', categoryId: '', inquiryStatus: '', sourceType: '', assignee: '', keyword: '', from: '', to: '' }
const today = () => new Date().toISOString().slice(0, 16).replace('T', ' ')

export default function PrototypeInquiryList({ scope = 'all' }) {
  const navigate = useNavigate()
  const { data, setData } = usePrototype()
  const { openChat } = usePrototypeChatDialog()
  const [filters, setFilters] = useState(initialFilters)
  const [applied, setApplied] = useState(initialFilters)
  const [selected, setSelected] = useState([])
  const [form, setForm] = useState(false)
  const [page, setPage] = useState(0)
  const [refreshing, setRefreshing] = useState(false)
  const [attachments, setAttachments] = useState([])
  const catalog = data.catalog || {}
  const customers = catalog.customers || []
  const projects = catalog.projects || []
  const categories = (data.categories || []).filter(item => item.enabledYn)

  const scoped = (data.inquiries || []).filter(item => scope === 'all' ||
    (scope === 'my' ? item.assignee === '김담당' : ['OO전자', '새봄서비스'].includes(item.customer)))
  const rows = scoped.filter(item => (!applied.customer || item.customer === applied.customer) &&
    (!applied.project || item.project === applied.project) &&
    (!applied.categoryId || item.categoryId === applied.categoryId) &&
    (!applied.inquiryStatus || item.inquiryStatus === applied.inquiryStatus) &&
    (!applied.sourceType || item.sourceType === applied.sourceType) &&
    (!applied.assignee || item.assignee === applied.assignee) &&
    (!applied.keyword || `${item.id} ${item.title} ${item.content}`.toLowerCase().includes(applied.keyword.toLowerCase())) &&
    (!applied.from || item.receivedAt.slice(0, 10) >= applied.from) &&
    (!applied.to || item.receivedAt.slice(0, 10) <= applied.to))
  const shown = rows.slice(page * 10, page * 10 + 10)
  const filteredProjects = useMemo(() => projects.filter(item => !filters.customer || item.customer === filters.customer), [projects, filters.customer])

  function updateFilter(key, value) { setFilters(current => ({ ...current, [key]: value })) }
  function refresh() { setRefreshing(true); window.setTimeout(() => setRefreshing(false), 350) }
  function submit(event) {
    event.preventDefault()
    const fields = new FormData(event.currentTarget)
    const customer = String(fields.get('customer'))
    const project = String(fields.get('project'))
    if (!customers.some(item => item.name === customer) || !projects.some(item => item.name === project && item.customer === customer)) return
    const id = String(Math.max(1000, ...(data.inquiries || []).map(item => Number(item.id) || 0)) + 1)
    const receivedAt = today()
    const item = { id, customer, project, categoryId: String(fields.get('categoryId') || 'cat-8'),
      assignee: String(fields.get('assignee')), sourceType: String(fields.get('sourceType')),
      externalCommunityId: String(fields.get('externalCommunityId') || '').trim(),
      title: String(fields.get('title')), content: String(fields.get('content')), inquiryStatus: 'RECEIVED', aiStatus: 'IDLE',
      receivedAt, statusChangedAt: receivedAt, attachments: attachments.map(file => ({ name: file.name, size: file.size, type: file.type })),
      history: [{ previousStatus: null, inquiryStatus: 'RECEIVED', changedBy: '이관리', changedAt: receivedAt }] }
    setData(current => ({ ...current, inquiries: [item, ...current.inquiries],
      inquiryConditions: { ...current.inquiryConditions, [id]: { ...current.globalConditions, instructions: '' } } }))
    setForm(false)
    setAttachments([])
    navigate(`/prototype/inquiries/${scope}/${id}`)
  }

  function openSelectedAnalysis() {
    if (!selected.length) return
    const id = selected[0]
    if (data.inquiries.find(item => item.id === id)?.inquiryStatus !== 'IN_PROGRESS') return
    openChat(id, 'analysis')
  }

  return <><PrototypeTitle section="HR 운영" title={labels[scope] || labels.all}
    description="담당 범위의 문의를 검색하고 처리합니다."
    actions={<><button onClick={refresh}><Icon name="refresh" /> {refreshing ? '새로고침 중' : '새로고침'}</button>
      <button className="primary" onClick={() => setForm(true)}><Icon name="plus" /> 문의 등록</button></>} />
    <section className="prototype-filter"><div className="prototype-filter-grid">
      <label>고객사<select value={filters.customer} onChange={event => {
        setFilters(current => ({ ...current, customer: event.target.value, project: '' }))
      }}><option value="">전체</option>{customers.map(item => <option key={item.id}>{item.name}</option>)}</select></label>
      <label>프로젝트<select value={filters.project} onChange={event => updateFilter('project', event.target.value)}><option value="">전체</option>{filteredProjects.map(item => <option key={item.id}>{item.name}</option>)}</select></label>
      <label>카테고리<select value={filters.categoryId} onChange={event => updateFilter('categoryId', event.target.value)}><option value="">전체</option>{categories.map(item => <option key={item.id} value={item.id}>{item.name}</option>)}</select></label>
      <label>문의 상태<select value={filters.inquiryStatus} onChange={event => updateFilter('inquiryStatus', event.target.value)}><option value="">전체</option>{statuses.map(value => <option key={value} value={value}>{statusLabels[value]}</option>)}</select></label>
      <label>접수 경로<select value={filters.sourceType} onChange={event => updateFilter('sourceType', event.target.value)}><option value="">전체</option>{['ITSM', 'EMAIL', 'PHONE', 'ETC'].map(value => <option key={value}>{value}</option>)}</select></label>
      <label>담당자<select value={filters.assignee} onChange={event => updateFilter('assignee', event.target.value)}><option value="">전체</option>{['김담당', '이관리'].map(value => <option key={value}>{value}</option>)}</select></label>
      <label>접수 시작일<input type="date" value={filters.from} onChange={event => updateFilter('from', event.target.value)} /></label>
      <label>접수 종료일<input type="date" value={filters.to} onChange={event => updateFilter('to', event.target.value)} /></label>
      <label className="prototype-keyword">검색어<input value={filters.keyword} onChange={event => updateFilter('keyword', event.target.value)} placeholder="문의 번호 또는 제목" /></label></div>
      <div className="prototype-filter-actions"><button onClick={() => { setFilters(initialFilters); setApplied(initialFilters); setPage(0) }}>초기화</button>
        <button className="primary" onClick={() => { setApplied(filters); setPage(0) }}><Icon name="search" /> 조회</button></div></section>
    <section className="prototype-section"><div className="prototype-section-head"><h2>문의 목록 <small>{rows.length}건</small></h2>
      <button disabled={!selected.length || data.inquiries.find(item => item.id === selected[0])?.inquiryStatus !== 'IN_PROGRESS'}
        onClick={openSelectedAnalysis}>선택 문의 분석 ({selected.length})</button></div>
      <div className="prototype-table-wrap"><table className="prototype-data-table"><thead><tr>
        <th><input type="checkbox" aria-label="전체 선택" checked={shown.length > 0 && shown.every(item => selected.includes(item.id))}
          onChange={event => setSelected(event.target.checked ? shown.map(item => item.id) : [])} /></th>
        <th>번호</th><th>고객사</th><th>프로젝트</th><th>카테고리</th><th>문의 제목</th><th>접수 경로</th><th>문의 상태</th><th>AI 실행</th><th>담당자</th><th>접수 일시</th><th>최근 처리</th><th>작업 세션</th>
      </tr></thead><tbody>{shown.map(item => <tr key={item.id}>
        <td><input type="checkbox" aria-label={`${item.id} 선택`} checked={selected.includes(item.id)} onChange={event => setSelected(current => event.target.checked ? [...current, item.id] : current.filter(id => id !== item.id))} /></td>
        <td>{item.id}</td><td>{item.customer}</td><td>{item.project}</td><td>{(data.categories || []).find(category => category.id === item.categoryId)?.name || '미분류'}</td>
        <td className="prototype-table-title"><Link to={`/prototype/inquiries/${scope}/${item.id}`}>{item.title}</Link></td>
        <td>{item.sourceType}</td><td><PrototypeStatus value={item.inquiryStatus} /></td><td><PrototypeStatus value={data.chats?.[item.id]?.status || item.aiStatus || 'IDLE'} type="ai" /></td>
        <td>{item.assignee}</td><td>{item.receivedAt}</td><td>{item.statusChangedAt}</td>
        <td><button className="prototype-link-button" onClick={() => openChat(item.id)}>열기</button></td></tr>)}</tbody></table>
        {!rows.length && <PrototypeEmpty>검색 조건에 맞는 문의가 없습니다.</PrototypeEmpty>}</div>
      <div className="prototype-pagination"><span>총 {rows.length}건 · {page + 1} / {Math.max(1, Math.ceil(rows.length / 10))} 페이지</span>
        <button disabled={page === 0} onClick={() => setPage(value => value - 1)}>이전</button>
        <button disabled={(page + 1) * 10 >= rows.length} onClick={() => setPage(value => value + 1)}>다음</button></div></section>
    {form && <PrototypeModal title="문의 등록" onClose={() => setForm(false)} wide>
      <form id="prototype-inquiry-form" className="prototype-form-grid" onSubmit={submit}>
        <label>고객사 *<select name="customer" required onChange={event => {
          const select = event.currentTarget.form.elements.project
          select.value = ''
          Array.from(select.options).forEach(option => { option.hidden = Boolean(option.dataset.customer && option.dataset.customer !== event.target.value) })
        }}><option value="">선택</option>{customers.map(item => <option key={item.id}>{item.name}</option>)}</select></label>
        <label>프로젝트 *<select name="project" required><option value="">고객사를 먼저 선택</option>{projects.map(item => <option key={item.id} data-customer={item.customer} hidden>{item.name}</option>)}</select></label>
        <label>담당자<select name="assignee">{['김담당', '이관리'].map(name => <option key={name}>{name}</option>)}</select></label>
        <label>카테고리<select name="categoryId">{categories.map(item => <option key={item.id} value={item.id}>{item.name}</option>)}</select></label>
        <label>접수 경로<select name="sourceType">{['ITSM', 'EMAIL', 'PHONE', 'ETC'].map(value => <option key={value}>{value}</option>)}</select></label>
        <label>외부 문의 ID<input name="externalCommunityId" maxLength="125" placeholder="있는 경우 입력" /></label>
        <label className="span-two">문의 제목 *<input name="title" required maxLength="500" /></label>
        <label className="span-two">문의 내용 *<textarea name="content" required rows="6" /></label>
        <div className="span-two"><PrototypeAttachmentInput onChange={setAttachments} /></div>
      </form><div className="prototype-inline-actions"><button onClick={() => setForm(false)}>취소</button>
        <button className="primary" type="submit" form="prototype-inquiry-form">등록</button></div></PrototypeModal>}</>
}
