import React, { useState } from 'react'
import { Link, useNavigate } from 'react-router'
import { usePrototype } from '../../state/PrototypeContext.jsx'
import { statuses, statusLabels } from '../../interfaces/inquiry.js'
import { PrototypeTitle, PrototypeStatus, PrototypeModal } from '../../components/PrototypeUi.jsx'

const tabs = ['문의 정보', '분석 결과', '처리 조건', '작업 계획', '처리 결과', '처리 이력', '답변']
const seedPlan = [
  { order: 1, targetType: 'LOG', action: 'INSPECT', target: '급여 조회 로그', environment: 'DEV', purpose: '지연 시각과 오류 확인', required: true, status: '대기' },
  { order: 2, targetType: 'SOURCE_CODE', action: 'INSPECT', target: 'PayrollQueryService.java', environment: 'DEV', purpose: '조회 조건 및 호출 경로 확인', required: true, status: '대기' },
  { order: 3, targetType: 'DB_ROUTINE', action: 'MODIFY', target: '급여 조회 Routine', environment: 'DEV', purpose: '필요 시 성능 개선', required: false, status: '대기' }
]
const now = () => new Date().toISOString().slice(0, 16).replace('T', ' ')

export default function PrototypeInquiryDetail({ scope = 'all', id }) {
  const navigate = useNavigate()
  const { data, setData } = usePrototype()
  const inquiry = (data.inquiries || []).find(item => item.id === id)
  const [tab, setTab] = useState('문의 정보')
  const [modal, setModal] = useState('')
  const [nextStatus, setNextStatus] = useState('')
  const [selectedTasks, setSelectedTasks] = useState([1, 2])
  const [conditions, setConditions] = useState(data.inquiryConditions?.[id] || { environment: 'DEV', source: false, routine: false, schema: false, data: false,
    logs: true, testData: false, verify: true, instructions: '' })
  const [draft, setDraft] = useState(data.replyDrafts?.[id] || '')
  const [edit, setEdit] = useState({})

  if (!inquiry) return <section className="prototype-section"><p>문의 {id}를 찾을 수 없습니다.</p><Link to="/prototype/inquiries/all">목록으로</Link></section>

  function openChat(intent) {
    window.open(`/prototype/chat/${id}${intent ? `?intent=${intent}` : ''}`, `hr-chat-${id}`, 'width=1400,height=900,resizable=yes,scrollbars=yes')
  }

  function saveStatus() {
    if (!nextStatus || nextStatus === inquiry.inquiryStatus) return
    const changedAt = now()
    setData(current => ({ ...current, inquiries: current.inquiries.map(item => item.id === id ? {
      ...item, inquiryStatus: nextStatus, statusChangedAt: changedAt,
      history: [{ previousStatus: item.inquiryStatus, inquiryStatus: nextStatus, changedBy: '이관리', changedAt }, ...item.history]
    } : item) }))
    setNextStatus('')
    setModal('')
  }

  function saveEdit(event) {
    event.preventDefault()
    setData(current => ({ ...current, inquiries: current.inquiries.map(item => item.id === id ? { ...item, ...edit } : item) }))
    setModal('')
  }

  function launchResolution() {
    setData(current => ({ ...current, chats: { ...current.chats, [id]: {
      ...(current.chats?.[id] || {}), title: inquiry.title, status: 'IDLE',
      pendingIntent: 'resolution', selectedTasks, conditions, project: inquiry.project
    } } }))
    setModal('')
    openChat('resolution')
  }

  function toggleTask(order) {
    setSelectedTasks(current => current.includes(order) ? current.filter(value => value !== order) : [...current, order])
  }

  return <><PrototypeTitle section="HR 운영" parent="문의 관리" title={`문의 #${inquiry.id}`}
    description={inquiry.title} actions={<><button onClick={() => navigate(`/prototype/inquiries/${scope}`)}>목록</button>
      <button onClick={() => { setEdit({ title: inquiry.title, content: inquiry.content, assignee: inquiry.assignee }); setModal('edit') }}>수정</button>
      <button onClick={() => openChat('')}>AI 대화방 열기 ↗</button>
      <button onClick={() => openChat('analysis')}>문의 분석</button>
      <button className="primary" onClick={() => setModal('execute')}>문제 해결 실행</button>
      <button onClick={() => setModal('status')}>상태 변경</button></>} />
    <section className="prototype-detail-summary"><div><small>고객사 / 프로젝트</small><strong>{inquiry.customer} / {inquiry.project}</strong></div>
      <div><small>담당자</small><strong>{inquiry.assignee}</strong></div><div><small>문의 상태</small><PrototypeStatus value={inquiry.inquiryStatus} /></div>
      <div><small>AI 실행 상태</small><PrototypeStatus value={data.chats?.[id]?.status || inquiry.aiStatus || 'IDLE'} type="ai" /></div>
      <div><small>접수 경로</small><strong>{inquiry.sourceType}</strong></div><div><small>접수 일시</small><strong>{inquiry.receivedAt}</strong></div>
      <div><small>최근 처리 일시</small><strong>{inquiry.statusChangedAt}</strong></div></section>
    <div className="prototype-tabs" role="tablist">{tabs.map(name => <button key={name} role="tab" aria-selected={tab === name}
      className={tab === name ? 'active' : ''} onClick={() => setTab(name)}>{name}</button>)}</div>
    <section className="prototype-section prototype-detail-body">{tab === '문의 정보' && <>
      <h2>문의 내용</h2><p className="prototype-document">{inquiry.content}</p>
      <div className="prototype-two-col"><div><h3>접수 정보</h3><dl><dt>문의 번호</dt><dd>{inquiry.id}</dd><dt>고객사</dt><dd><Link to={`/prototype/catalog/customers/${(data.catalog.customers || []).find(c => c.name === inquiry.customer)?.id}`}>{inquiry.customer}</Link></dd>
        <dt>프로젝트</dt><dd><Link to={`/prototype/catalog/projects/${(data.catalog.projects || []).find(p => p.name === inquiry.project)?.id}`}>{inquiry.project}</Link></dd>
        <dt>담당자</dt><dd>{inquiry.assignee}</dd><dt>접수 경로</dt><dd>{inquiry.sourceType}</dd></dl></div>
        <div><h3>첨부파일</h3>{inquiry.attachments?.length ? <ul>{inquiry.attachments.map(file =>
          <li key={file.name}>{file.name} · {(file.size / 1024).toFixed(1)} KB</li>)}</ul> : <p className="prototype-muted">첨부파일이 없습니다.</p>}</div></div></>}
      {tab === '분석 결과' && <><div className="prototype-section-head"><h2>AI 분석 결과</h2><button onClick={() => openChat('analysis')}>대화방에서 분석 시작 ↗</button></div>
        <div className="prototype-info-note">아래는 화면 구성을 확인하기 위한 분석 예시입니다. 실제 AI가 생성한 결과가 아닙니다.</div>
        <h3>문의 요약</h3><p>{inquiry.title}</p><h3>업무 해석 및 발생 원인</h3><p>재현 시간, 요청 경로, 로그를 확인한 후 원인을 판단합니다.</p>
        <h3>분석 근거</h3><pre className="prototype-code">src/main/java/com/example/PayrollQueryService.java:42<br />logs/payroll-request.log:128</pre>
        <h3>관련 DB 객체 및 영향 범위</h3><p>조회 Routine 및 급여 조회 화면 · 예시</p>
        <h3>추가 확인 필요 사항</h3><p>고객사 재현 시각과 대상 계정의 권한을 확인하세요.</p></>}
      {tab === '처리 조건' && <><h2>처리 조건</h2><p className="prototype-muted">선택 항목입니다. 화면 저장은 프로토타입에만 적용됩니다.</p>
        <div className="prototype-form-grid"><label>처리 환경<select value={conditions.environment} onChange={event => setConditions(current => ({ ...current, environment: event.target.value }))}>
          <option>DEV</option><option>PROD</option></select></label><div />
          {[["source", "소스 수정"], ["routine", "DB Routine 수정"], ["schema", "DB Schema 수정"], ["data", "데이터 수정"],
            ["logs", "로그 확인"], ["testData", "테스트 데이터 생성"], ["verify", "검증 수행"]].map(([key, label]) =>
            <label className="prototype-check" key={key}><input type="checkbox" checked={conditions[key]}
              onChange={event => setConditions(current => ({ ...current, [key]: event.target.checked }))} />{label}</label>)}
          <label className="span-two">추가 작업 지시<textarea rows="4" value={conditions.instructions}
            onChange={event => setConditions(current => ({ ...current, instructions: event.target.value }))} /></label></div>
        <button className="primary" onClick={() => setData(current => ({ ...current, inquiryConditions: { ...current.inquiryConditions, [id]: conditions } }))}>조건 저장</button></>}
      {tab === '작업 계획' && <><div className="prototype-section-head"><h2>예상 작업 계획</h2><span className="prototype-muted">실행할 작업을 선택하세요. 실제 실행은 하지 않습니다.</span></div>
        <div className="prototype-table-wrap"><table><thead><tr><th>실행</th><th>순서</th><th>대상 유형</th><th>작업 유형</th><th>대상 객체</th><th>환경</th><th>작업 목적</th><th>필수</th><th>상태</th></tr></thead>
          <tbody>{seedPlan.map(task => <tr key={task.order}><td><input type="checkbox" checked={selectedTasks.includes(task.order)} onChange={() => toggleTask(task.order)} /></td>
            <td>{task.order}</td><td>{task.targetType}</td><td>{task.action}</td><td>{task.target}</td><td>{task.environment}</td><td>{task.purpose}</td><td>{task.required ? '필수' : '선택'}</td><td>{task.status}</td></tr>)}</tbody></table></div>
        <div className="prototype-inline-actions"><button onClick={() => setModal('execute')} className="primary">선택 작업으로 실행 확인</button></div></>}
      {tab === '처리 결과' && <><h2>처리 결과</h2><div className="prototype-info-note">실제 작업 기록이 없습니다. 아래 항목은 실행 후 채워질 결과 형식입니다.</div>
        {['수행 작업', '소스 변경 파일 및 Diff', '실행 SQL', '검증 결과', 'Jenkins 배포 결과', '미완료 작업', '오류 및 주의사항'].map(name =>
          <div className="prototype-result-row" key={name}><strong>{name}</strong><span>기록 없음</span></div>)}</>}
      {tab === '처리 이력' && <><h2>처리 이력</h2><div className="prototype-timeline">{(inquiry.history || []).map((entry, index) =>
        <div key={`${entry.changedAt}-${index}`}><time>{entry.changedAt}</time><span className="prototype-timeline-dot" />
          <p><strong>{entry.previousStatus ? `${statusLabels[entry.previousStatus]} → ` : '최초 등록 → '}{statusLabels[entry.inquiryStatus]}</strong><br />{entry.changedBy}</p></div>)}</div></>}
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
        <dt>실행 환경</dt><dd>{conditions.environment}</dd><dt>AI Agent</dt><dd>{data.preferences?.agent || 'CODEX'}</dd>
        <dt>실행 계정</dt><dd>회사 공통 Codex (예시)</dd><dt>선택 작업</dt><dd>{selectedTasks.length}건</dd>
        <dt>소스 수정</dt><dd>{conditions.source ? '허용 요청' : '허용 안 함'}</dd><dt>DB 수정</dt><dd>{conditions.routine || conditions.schema || conditions.data ? '허용 요청' : '허용 안 함'}</dd>
        <dt>검증</dt><dd>{conditions.verify ? '수행 요청' : '수행 안 함'}</dd><dt>추가 지시</dt><dd>{conditions.instructions || '-'}</dd></dl></PrototypeModal>}
  </>
}
