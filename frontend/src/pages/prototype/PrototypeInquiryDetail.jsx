import React, { useEffect, useState } from 'react'
import { Link, useNavigate } from 'react-router'
import { usePrototype } from '../../state/PrototypeContext.jsx'
import { statuses, statusLabels } from '../../interfaces/inquiry.js'
import { conditionOptions, defaultConditions } from '../../interfaces/prototypeWorkflow.js'
import { PrototypeTitle, PrototypeStatus, PrototypeModal } from '../../components/PrototypeUi.jsx'
import PrototypeAnalysisReport from '../../components/PrototypeAnalysisReport.jsx'

const tabs = ['문의 정보', '분석 결과', '작업 실행', '처리 결과', '처리 이력', '답변']
const now = () => new Date().toLocaleString('sv-SE').slice(0, 16)

export default function PrototypeInquiryDetail({ scope = 'all', id }) {
  const navigate = useNavigate()
  const { data, setData } = usePrototype()
  const inquiry = (data.inquiries || []).find(item => item.id === id)
  const reports = data.reports?.[id] || []
  const latest = reports[reports.length - 1]
  const result = data.results?.[id]
  const chat = data.chats?.[id]
  const [tab, setTab] = useState('문의 정보')
  const [modal, setModal] = useState('')
  const [nextStatus, setNextStatus] = useState('')
  const [conditions, setConditions] = useState(() => ({ ...defaultConditions, ...data.globalConditions, ...data.inquiryConditions?.[id], instructions: data.inquiryConditions?.[id]?.instructions || '' }))
  const [selectedTasks, setSelectedTasks] = useState(() => data.selectedTasks?.[id]?.version === latest?.version
    ? data.selectedTasks[id].ids : (latest?.tasks || []).map(item => item.taskId))
  const [draft, setDraft] = useState(data.replyDrafts?.[id] || '')
  const [edit, setEdit] = useState({})

  // 새 분석 버전의 예상 작업은 전체 선택으로 시작하고 기존 처리 조건은 유지한다.
  useEffect(() => {
    if (latest) setSelectedTasks(data.selectedTasks?.[id]?.version === latest.version
      ? data.selectedTasks[id].ids : latest.tasks.map(item => item.taskId))
  }, [id, latest?.version])

  if (!inquiry) return <section className="prototype-section"><p>문의 {id}를 찾을 수 없습니다.</p><Link to="/prototype/inquiries/all">목록으로</Link></section>

  const busy = ['RUNNING', 'STOPPING'].includes(chat?.status)
  const canExecute = Boolean(latest) && !busy && inquiry.inquiryStatus !== 'COMPLETED' && selectedTasks.length > 0

  function openChat(intent) {
    window.open(`/prototype/chat/${id}${intent ? `?intent=${intent}` : ''}`, `hr-chat-${id}`, 'width=1400,height=900,resizable=yes,scrollbars=yes')
  }

  function saveStatus() {
    if (!nextStatus || nextStatus === inquiry.inquiryStatus) return
    const changedAt = now()
    setData(current => ({ ...current, inquiries: current.inquiries.map(item => item.id === id ? {
      ...item, inquiryStatus: nextStatus, statusChangedAt: changedAt,
      history: [{ previousStatus: item.inquiryStatus, inquiryStatus: nextStatus, changedBy: '이관리', changedAt, action: '상태 변경' }, ...item.history]
    } : item) }))
    setNextStatus('')
    setModal('')
  }

  function saveEdit(event) {
    event.preventDefault()
    setData(current => ({ ...current, inquiries: current.inquiries.map(item => item.id === id ? { ...item, ...edit } : item) }))
    setModal('')
  }

  function saveConditions() {
    setData(current => ({ ...current, inquiryConditions: { ...current.inquiryConditions, [id]: conditions },
      selectedTasks: { ...current.selectedTasks, [id]: { version: latest?.version, ids: selectedTasks } } }))
  }

  function launchResolution() {
    if (!canExecute) return
    setData(current => ({ ...current,
      inquiryConditions: { ...current.inquiryConditions, [id]: conditions },
      selectedTasks: { ...current.selectedTasks, [id]: { version: latest.version, ids: selectedTasks } },
      chats: { ...current.chats, [id]: { ...(current.chats?.[id] || {}), title: inquiry.title,
        status: 'IDLE', pendingIntent: 'resolution', selectedTaskIds: selectedTasks, conditions,
        instructions: conditions.instructions, project: inquiry.project } } }))
    setModal('')
    openChat('resolution')
  }

  function toggleTask(taskId) {
    setSelectedTasks(current => current.includes(taskId) ? current.filter(value => value !== taskId) : [...current, taskId])
  }

  return <><PrototypeTitle section="HR 운영" parent="문의 관리" title={`문의 #${inquiry.id}`}
    description={inquiry.title} actions={<><button onClick={() => navigate(`/prototype/inquiries/${scope}`)}>목록</button>
      <button onClick={() => { setEdit({ title: inquiry.title, content: inquiry.content, assignee: inquiry.assignee }); setModal('edit') }}>수정</button>
      <button onClick={() => openChat('')}>AI 작업 세션 열기 ↗</button>
      <button onClick={() => openChat('analysis')}>문의 분석</button>
      <button onClick={() => setModal('status')}>상태 변경</button></>} />
    <section className="prototype-detail-summary"><div><small>고객사 / 프로젝트</small><strong>{inquiry.customer} / {inquiry.project}</strong></div>
      <div><small>담당자</small><strong>{inquiry.assignee}</strong></div><div><small>문의 상태</small><PrototypeStatus value={inquiry.inquiryStatus} /></div>
      <div><small>AI 실행 상태</small><PrototypeStatus value={chat?.status || inquiry.aiStatus || 'IDLE'} type="ai" /></div>
      <div><small>분석 상태</small><strong>{latest ? `v${latest.version} · ${latest.status}` : '분석 전'}</strong></div>
      <div><small>카테고리</small><strong>{(data.categories || []).find(item => item.id === inquiry.categoryId)?.name || '미분류'}</strong></div>
      <div><small>접수 경로</small><strong>{inquiry.sourceType}</strong></div><div><small>접수 일시</small><strong>{inquiry.receivedAt}</strong></div>
      <div><small>최근 처리 일시</small><strong>{inquiry.statusChangedAt}</strong></div></section>
    <div className="prototype-tabs" role="tablist">{tabs.map(name => <button key={name} role="tab" aria-selected={tab === name}
      className={tab === name ? 'active' : ''} onClick={() => setTab(name)}>{name}</button>)}</div>
    <section className="prototype-section prototype-detail-body">{tab === '문의 정보' && <>
      <h2>문의 내용</h2><p className="prototype-document">{inquiry.content}</p>
      <div className="prototype-two-col"><div><h3>접수 정보</h3><dl><dt>문의 번호</dt><dd>{inquiry.id}</dd><dt>고객사</dt><dd>{inquiry.customer}</dd>
        <dt>프로젝트</dt><dd>{inquiry.project}</dd><dt>담당자</dt><dd>{inquiry.assignee}</dd><dt>접수 경로</dt><dd>{inquiry.sourceType}</dd></dl></div>
        <div><h3>첨부파일</h3>{inquiry.attachments?.length ? <ul>{inquiry.attachments.map(file =>
          <li key={file.name}>{file.name} · {(file.size / 1024).toFixed(1)} KB</li>)}</ul> : <p className="prototype-muted">첨부파일이 없습니다.</p>}</div></div></>}
      {tab === '분석 결과' && <><div className="prototype-section-head"><h2>AI 분석 결과</h2>
        {!latest && <button onClick={() => openChat('analysis')}>AI 작업 세션에서 분석 시작 ↗</button>}</div>
        <PrototypeAnalysisReport reports={reports} /></>}
      {tab === '작업 실행' && <><h2>처리 조건</h2><p className="prototype-muted">체크한 항목은 필요한 경우 수행할 수 있는 범위입니다. 실제 작업을 강제하지 않습니다.</p>
        <div className="prototype-condition-grid">{conditionOptions.map(([key, label]) => <label className="prototype-check" key={key}>
          <input type="checkbox" checked={Boolean(conditions[key])} onChange={event => setConditions(current => ({ ...current, [key]: event.target.checked }))} />{label}</label>)}</div>
        <div className="prototype-inline-actions"><button onClick={() => setConditions(current => ({ ...current, ...Object.fromEntries(conditionOptions.map(([key]) => [key, true])) }))}>전체 선택</button>
          <button onClick={() => setConditions(current => ({ ...current, ...Object.fromEntries(conditionOptions.map(([key]) => [key, false])) }))}>전체 해제</button>
          <button onClick={() => setConditions(current => ({ ...current, ...defaultConditions, ...data.globalConditions }))}>기본값 복원</button></div>
        <h2>추가 작업 지시</h2><textarea className="prototype-full-textarea" rows="4" value={conditions.instructions}
          onChange={event => setConditions(current => ({ ...current, instructions: event.target.value }))} placeholder="필요한 경우 작업 범위와 검증 기준을 적어 주세요." />
        <div className="prototype-section-head"><h2>예상 작업 목록</h2>{latest && <span className="prototype-muted">최신 분석 v{latest.version} 기준</span>}</div>
        {latest ? <><div className="prototype-table-wrap"><table><thead><tr><th>선택</th><th>작업 유형</th><th>작업 대상 및 내용</th></tr></thead><tbody>
          {latest.tasks.map(item => <tr key={item.taskId}><td><input type="checkbox" aria-label={`${item.description} 선택`}
            checked={selectedTasks.includes(item.taskId)} onChange={() => toggleTask(item.taskId)} /></td><td>{item.type}</td><td>{item.description}</td></tr>)}</tbody></table></div>
          <div className="prototype-inline-actions"><button onClick={() => setSelectedTasks(latest.tasks.map(item => item.taskId))}>전체 선택</button>
            <button onClick={() => setSelectedTasks([])}>전체 해제</button></div></> : <p className="prototype-muted">분석 결과가 없어 실행할 예상 작업이 없습니다.</p>}
        <div className="prototype-execution-footer"><span>선택된 작업 {selectedTasks.length}건</span><div><button onClick={saveConditions}>조건 저장</button>
          <button className="primary" disabled={!canExecute} onClick={() => setModal('execute')}>문제 해결 실행</button></div></div>
        {!canExecute && <p className="prototype-muted">{!latest ? '분석 결과가 필요합니다.' : busy ? 'AI 작업 진행 중에는 실행할 수 없습니다.' : inquiry.inquiryStatus === 'COMPLETED' ? '완료 문의는 재처리 가능한 상태로 변경한 뒤 실행하세요.' : '작업을 선택하세요.'}</p>}</>}
      {tab === '처리 결과' && <><h2>처리 결과</h2>{result ? <><div className="prototype-info-note">Mock 처리 결과 · 실제 소스·DB·데이터는 변경하지 않았습니다.</div>
        {[['처리 결과 요약', result.summary], ['실제 수행 작업 목록', result.performed?.map(item => `${item.description} (${item.status})`).join('\n')],
          ['변경된 소스 파일', result.files?.join(', ')], ['변경된 DB 객체', result.dbObjects?.join(', ')],
          ['데이터 변경 내용', result.dataChanges?.join(', ')], ['테스트 데이터 생성 결과', result.testData?.join(', ')],
          ['검증 결과', result.verification], ['미처리 사항 및 실패 내용', result.unresolved]].map(([label, value]) =>
          <div className="prototype-result-row" key={label}><strong>{label}</strong><span>{value || '없음'}</span></div>)}</> :
        <p className="prototype-muted">수행된 작업이 없습니다. 예상 작업은 처리 결과에 포함하지 않습니다.</p>}</>}
      {tab === '처리 이력' && <><h2>처리 이력</h2><div className="prototype-timeline">{(inquiry.history || []).map((entry, index) =>
        <div key={`${entry.changedAt}-${index}`}><time>{entry.changedAt}</time><span className="prototype-timeline-dot" />
          <p><strong>{entry.action || (entry.previousStatus ? `${statusLabels[entry.previousStatus]} → ${statusLabels[entry.inquiryStatus]}` : '문의 접수')}</strong><br />
            {entry.previousStatus ? `${statusLabels[entry.previousStatus]} → ${statusLabels[entry.inquiryStatus]}` : statusLabels[entry.inquiryStatus]} · {entry.changedBy}</p></div>)}</div></>}
      {tab === '답변' && <><h2>답변 초안</h2><p className="prototype-muted">ITSM 연동 전 검토용 초안입니다. 외부 발송 기능은 없습니다.</p>
        <textarea className="prototype-full-textarea" rows="8" value={draft} onChange={event => setDraft(event.target.value)} placeholder="고객사에 전달할 답변 초안을 작성하세요." />
        <div className="prototype-inline-actions"><button className="primary" onClick={() => setData(current => ({ ...current, replyDrafts: { ...current.replyDrafts, [id]: draft } }))}>초안 저장</button></div></>}
    </section>
    {modal === 'status' && <PrototypeModal title="문의 상태 변경" onClose={() => setModal('')} footer={<><button onClick={() => setModal('')}>취소</button><button className="primary" disabled={!nextStatus} onClick={saveStatus}>변경 저장</button></>}>
      <p>현재 상태 <PrototypeStatus value={inquiry.inquiryStatus} /></p><label className="prototype-field">변경할 상태<select value={nextStatus} onChange={event => setNextStatus(event.target.value)}>
        <option value="">선택</option>{statuses.filter(status => status !== inquiry.inquiryStatus).map(status => <option value={status} key={status}>{statusLabels[status]}</option>)}</select></label>
      <p className="prototype-muted">단순 문의는 중간 단계를 건너뛸 수 있습니다.</p></PrototypeModal>}
    {modal === 'edit' && <PrototypeModal title="문의 수정" onClose={() => setModal('')} footer={<><button onClick={() => setModal('')}>취소</button><button form="prototype-edit-inquiry" type="submit" className="primary">저장</button></>}>
      <form id="prototype-edit-inquiry" className="prototype-form-grid" onSubmit={saveEdit}><label className="span-two">문의 제목<input value={edit.title || ''} onChange={event => setEdit(current => ({ ...current, title: event.target.value }))} required /></label>
        <label>담당자<select value={edit.assignee || ''} onChange={event => setEdit(current => ({ ...current, assignee: event.target.value }))}><option>김담당</option><option>이관리</option></select></label>
        <label className="span-two">문의 내용<textarea rows="6" value={edit.content || ''} onChange={event => setEdit(current => ({ ...current, content: event.target.value }))} required /></label></form></PrototypeModal>}
    {modal === 'execute' && <PrototypeModal title="문제 해결 실행 확인" onClose={() => setModal('')} wide footer={<><button onClick={() => setModal('')}>취소</button><button className="primary" onClick={launchResolution}>Mock 실행 시작</button></>}>
      <div className="prototype-info-note">실제 소스 수정, DB 변경, 서버 접속, 배포는 수행하지 않습니다.</div>
      <dl className="prototype-confirm-list"><dt>대상 문의</dt><dd>#{inquiry.id} {inquiry.title}</dd><dt>프로젝트</dt><dd>{inquiry.project}</dd>
        <dt>분석 보고서</dt><dd>v{latest?.version}</dd><dt>선택 작업</dt><dd>{selectedTasks.length}건</dd>
        <dt>허용한 처리 조건</dt><dd>{conditionOptions.filter(([key]) => conditions[key]).map(([, label]) => label).join(', ') || '없음'}</dd>
        <dt>추가 지시</dt><dd>{conditions.instructions || '없음'}</dd></dl></PrototypeModal>}
  </>
}
