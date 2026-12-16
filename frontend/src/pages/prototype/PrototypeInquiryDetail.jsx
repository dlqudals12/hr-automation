import React, { useEffect, useState } from 'react'
import { Link, useNavigate } from 'react-router'
import { usePrototype } from '../../state/PrototypeContext.jsx'
import { usePrototypeChatDialog } from '../../state/PrototypeChatDialogContext.jsx'
import { statusLabels } from '../../interfaces/inquiry.js'
import { conditionOptions, defaultConditions, taskStatusLabels } from '../../interfaces/prototypeWorkflow.js'
import { mockAnalysis, mockDuration } from '../../api/prototypeAiWorkflow.js'
import { savePrototype } from '../../api/prototype.js'
import { PrototypeTitle, PrototypeStatus, PrototypeModal } from '../../components/PrototypeUi.jsx'
import PrototypeAnalysisReport from '../../components/PrototypeAnalysisReport.jsx'
import PrototypeExecutionDashboard from '../../components/PrototypeExecutionDashboard.jsx'
import PrototypeWorkResults from '../../components/PrototypeWorkResults.jsx'

const tabs = ['문의 정보', '분석 결과', '작업 실행', '처리 결과', '처리 이력', '답변']
const now = () => new Date().toLocaleString('sv-SE').slice(0, 16)

export default function PrototypeInquiryDetail({ scope = 'all', id }) {
  const navigate = useNavigate()
  const { data, setData } = usePrototype()
  const { openChat: showChat } = usePrototypeChatDialog()
  const inquiry = (data.inquiries || []).find(item => item.id === id)
  const reports = data.reports?.[id] || []
  const latest = reports[reports.length - 1]
  const chat = data.chats?.[id]
  const executionRuns = data.executionRuns?.[id] || []
  const execution = executionRuns[executionRuns.length - 1]
  const workDraft = data.workDrafts?.[id]
  const [tab, setTab] = useState('문의 정보')
  const [modal, setModal] = useState('')
  const [rejectionReason, setRejectionReason] = useState('')
  const [conditions, setConditions] = useState(() => ({ ...defaultConditions, ...data.globalConditions, ...data.inquiryConditions?.[id], instructions: data.inquiryConditions?.[id]?.instructions || '' }))
  const [selectedTasks, setSelectedTasks] = useState(() => data.selectedTasks?.[id]?.version === latest?.version
    ? data.selectedTasks[id].ids : (latest?.tasks || []).map(item => item.taskId))
  const [draft, setDraft] = useState(data.replyDrafts?.[id] || '')
  const [edit, setEdit] = useState({})
  const [simulateFailure, setSimulateFailure] = useState(false)
  const [selectedWorkRunId, setSelectedWorkRunId] = useState('')
  const [selectedAnalysisVersion, setSelectedAnalysisVersion] = useState(null)
  const [followUpQuestion, setFollowUpQuestion] = useState('')
  const [, refreshDuration] = useState(0)

  // 새 분석 버전의 예상 작업은 전체 선택으로 시작하고 기존 처리 조건은 유지한다.
  useEffect(() => {
    if (latest) setSelectedTasks(data.selectedTasks?.[id]?.version === latest.version
      ? data.selectedTasks[id].ids : latest.tasks.map(item => item.taskId))
  }, [id, latest?.version])

  useEffect(() => {
    if (execution?.status !== 'RUNNING') return undefined
    const timer = window.setInterval(() => refreshDuration(value => value + 1), 1000)
    return () => window.clearInterval(timer)
  }, [execution?.status])

  if (!inquiry) return <section className="prototype-section"><p>문의 {id}를 찾을 수 없습니다.</p><Link to="/prototype/inquiries/all">목록으로</Link></section>

  const busy = ['RUNNING', 'STOPPING'].includes(chat?.status) || execution?.status === 'RUNNING'
  const canEditInquiry = ['RECEIVED', 'IN_PROGRESS'].includes(inquiry.inquiryStatus)
    && !inquiry.analysisStartedAt && !reports.length && !executionRuns.length && !busy
  const terminalRun = ['COMPLETED', 'FAILED'].includes(execution?.status)
  const replied = Boolean(inquiry.repliedAt) || inquiry.inquiryStatus === 'COMPLETED'
  const locked = busy || (terminalRun && !workDraft)
  const canCreateWork = inquiry.inquiryStatus === 'IN_PROGRESS' && terminalRun && !workDraft && !busy && !replied
  const canExecute = inquiry.inquiryStatus === 'IN_PROGRESS' && Boolean(latest) && !busy && !replied
    && (!terminalRun || Boolean(workDraft)) && selectedTasks.length > 0
  const executionTasks = execution?.tasks || []
  const completedTasks = executionTasks.filter(item => item.status === 'COMPLETED').length
  const finishedTasks = executionTasks.filter(item => ['COMPLETED', 'FAILED', 'SKIPPED'].includes(item.status)).length
  const progress = executionTasks.length ? Math.round(finishedTasks / executionTasks.length * 100) : 0

  function openChat(intent) {
    showChat(id, intent)
  }

  function acceptInquiry() {
    if (inquiry.inquiryStatus !== 'RECEIVED') return
    const changedAt = now()
    setData(current => ({ ...current, inquiries: current.inquiries.map(item => item.id === id ? {
      ...item, inquiryStatus: 'IN_PROGRESS', statusChangedAt: changedAt,
      history: [{ previousStatus: 'RECEIVED', inquiryStatus: 'IN_PROGRESS', changedBy: '이관리', changedAt, action: '문의 접수' }, ...item.history]
    } : item) }))
  }

  function rejectInquiry(event) {
    event.preventDefault()
    if (inquiry.inquiryStatus !== 'RECEIVED' || !rejectionReason.trim()) return
    const changedAt = now()
    setData(current => ({ ...current, inquiries: current.inquiries.map(item => item.id === id ? {
      ...item, inquiryStatus: 'REJECTED', rejectionReason: rejectionReason.trim(), statusChangedAt: changedAt,
      history: [{ previousStatus: 'RECEIVED', inquiryStatus: 'REJECTED', changedBy: '이관리', changedAt,
        action: `문의 반려 · ${rejectionReason.trim()}` }, ...item.history]
    } : item) }))
    setRejectionReason('')
    setModal('')
  }

  function saveEdit(event) {
    event.preventDefault()
    if (!canEditInquiry) return
    setData(current => ({ ...current, inquiries: current.inquiries.map(item => item.id === id ? { ...item, ...edit } : item) }))
    setModal('')
  }

  function completeReply() {
    if (inquiry.inquiryStatus !== 'IN_PROGRESS' || !draft.trim() || busy) return
    const changedAt = now()
    setData(current => ({ ...current, replyDrafts: { ...current.replyDrafts, [id]: draft },
      inquiries: current.inquiries.map(item => item.id === id ? { ...item, inquiryStatus: 'COMPLETED',
        replyContent: draft.trim(), repliedAt: changedAt, completedAt: changedAt, statusChangedAt: changedAt,
        history: [{ previousStatus: 'IN_PROGRESS', inquiryStatus: 'COMPLETED', changedBy: '이관리',
          changedAt, action: '답변 완료' }, ...item.history] } : item) }))
  }

  function saveConditions() {
    if (locked) return
    setData(current => ({ ...current, inquiryConditions: { ...current.inquiryConditions, [id]: conditions },
      selectedTasks: { ...current.selectedTasks, [id]: { version: latest?.version, ids: selectedTasks } } }))
  }

  function createNewWork() {
    if (!canCreateWork || !latest) return
    setFollowUpQuestion('')
    setModal('new-work')
  }

  function confirmNewWork(event) {
    event.preventDefault()
    if (!canCreateWork || !latest || !followUpQuestion.trim()) return
    const question = followUpQuestion.trim()
    const report = mockAnalysis(inquiry, latest, data.chats?.[id]?.messages || [], question)
    const reportTaskIds = report.tasks.map(item => item.taskId)
    setData(current => {
      const runs = current.executionRuns?.[id] || []
      const workNo = Math.max(0, ...runs.map((run, index) => run.workNo || index + 1)) + 1
      const previousReports = current.reports?.[id] || []
      const chat = current.chats?.[id] || { title: inquiry.title, messages: [] }
      const messages = [...(chat.messages || []),
        { id: `follow-up-${Date.now()}`, at: now(), role: 'user', kind: 'text', text: question },
        { id: `analysis-${Date.now()}`, at: now(), role: 'assistant', kind: 'text',
          text: `추가 질문을 반영해 Mock 재분석 보고서 v${report.version}을 작성했습니다. 분석 결과 탭에서 확인해 주세요.` }]
      return { ...current,
        reports: { ...current.reports, [id]: [...previousReports, report] },
        chats: { ...current.chats, [id]: { ...chat, messages, status: 'COMPLETED' } },
        workDrafts: { ...current.workDrafts, [id]: { workNo, reportVersion: report.version,
          followUpQuestion: question, createdAt: now() } },
        selectedTasks: { ...current.selectedTasks, [id]: { version: report.version, ids: reportTaskIds } },
        inquiries: current.inquiries.map(item => item.id === id ? { ...item,
          history: [{ previousStatus: item.inquiryStatus, inquiryStatus: item.inquiryStatus, changedBy: '이관리',
            changedAt: now(), action: `추가 질문 재분석 · 새 작업 ${workNo}차 생성` }, ...(item.history || [])] } : item) }
    })
    setSelectedTasks(reportTaskIds)
    setSelectedWorkRunId('')
    setSelectedAnalysisVersion(report.version)
    setTab('분석 결과')
    setSimulateFailure(false)
    setModal('')
  }

  function launchResolution() {
    if (!canExecute) return
    const next = { ...data,
      inquiryConditions: { ...data.inquiryConditions, [id]: conditions },
      selectedTasks: { ...data.selectedTasks, [id]: { version: latest.version, ids: selectedTasks } },
      chats: { ...data.chats, [id]: { ...(data.chats?.[id] || {}), title: inquiry.title,
        status: 'IDLE', pendingIntent: 'resolution', selectedTaskIds: selectedTasks, conditions,
        instructions: conditions.instructions, followUpQuestion: workDraft?.followUpQuestion,
        simulateFailure, project: inquiry.project } } }
    savePrototype(next)
    setData(next)
    setModal('')
    openChat('resolution')
  }

  function toggleTask(taskId) {
    if (locked) return
    setSelectedTasks(current => current.includes(taskId) ? current.filter(value => value !== taskId) : [...current, taskId])
  }

  function showAnalysis(version) {
    setSelectedAnalysisVersion(version)
    setTab('분석 결과')
  }

  return <><PrototypeTitle section="HR 운영" parent="문의 관리" title={`문의 #${inquiry.id}`}
    description={inquiry.title} actions={<><button onClick={() => navigate(`/prototype/inquiries/${scope}`)}>목록</button>
      <button disabled={!canEditInquiry} title={canEditInquiry ? '문의 수정' : 'AI 분석 시작 후에는 수정할 수 없습니다.'}
        onClick={() => { setEdit({ title: inquiry.title, content: inquiry.content, assignee: inquiry.assignee }); setModal('edit') }}>수정</button>
      <button onClick={() => openChat('')}>AI 작업 세션 열기</button>
      <button disabled={inquiry.inquiryStatus !== 'IN_PROGRESS' || Boolean(latest)} onClick={() => openChat('analysis')}>문의 분석</button>
      {inquiry.inquiryStatus === 'RECEIVED' && <><button onClick={acceptInquiry}>접수</button>
        <button onClick={() => setModal('reject')}>반려</button></>}</>} />
    <section className="prototype-detail-summary"><div><small>고객사 / 프로젝트</small><strong>{inquiry.customer} / {inquiry.project}</strong></div>
      <div><small>담당자</small><strong>{inquiry.assignee}</strong></div><div><small>문의 상태</small><PrototypeStatus value={inquiry.inquiryStatus} /></div>
      <div><small>AI 실행 상태</small><PrototypeStatus value={chat?.status || inquiry.aiStatus || 'IDLE'} type="ai" /></div>
      <div><small>분석 상태</small><strong>{latest ? `v${latest.version} · ${latest.status}` : '분석 전'}</strong></div>
      <div><small>카테고리</small><strong>{(data.categories || []).find(item => item.id === inquiry.categoryId)?.name || '미분류'}</strong></div>
      <div><small>접수 경로</small><strong>{inquiry.sourceType}</strong></div><div><small>외부 문의 ID</small><strong>{inquiry.externalCommunityId || '없음'}</strong></div><div><small>접수 일시</small><strong>{inquiry.receivedAt}</strong></div>
      <div><small>최근 처리 일시</small><strong>{inquiry.statusChangedAt}</strong></div></section>
    <div className="prototype-tabs" role="tablist">{tabs.map(name => <button key={name} role="tab" aria-selected={tab === name}
      className={tab === name ? 'active' : ''} onClick={() => setTab(name)}>{name}</button>)}</div>
    <section className={`prototype-section prototype-detail-body${tab === '작업 실행' && latest ? ' execution-dashboard-body' : ''}`}>{tab === '문의 정보' && <>
      <h2>문의 내용</h2><p className="prototype-document">{inquiry.content}</p>
      <div className="prototype-two-col"><div><h3>접수 정보</h3><dl><dt>문의 번호</dt><dd>{inquiry.id}</dd><dt>고객사</dt><dd>{inquiry.customer}</dd>
        <dt>프로젝트</dt><dd>{inquiry.project}</dd><dt>담당자</dt><dd>{inquiry.assignee}</dd><dt>접수 경로</dt><dd>{inquiry.sourceType}</dd>
        <dt>외부 문의 ID</dt><dd>{inquiry.externalCommunityId || '없음'}</dd></dl></div>
        <div><h3>첨부파일</h3>{inquiry.attachments?.length ? <ul>{inquiry.attachments.map(file =>
          <li key={file.name}>{file.name} · {(file.size / 1024).toFixed(1)} KB</li>)}</ul> : <p className="prototype-muted">첨부파일이 없습니다.</p>}</div></div></>}
      {tab === '분석 결과' && <><div className="prototype-section-head"><h2>AI 분석 결과</h2>
        {!latest && <button disabled={inquiry.inquiryStatus !== 'IN_PROGRESS'} onClick={() => openChat('analysis')}>AI 작업 세션에서 분석 시작</button>}</div>
        {latest && <div className="prototype-analysis-work-links"><strong>작업 차수별 적용 보고서</strong>
          <div>{workDraft && <button onClick={() => setSelectedAnalysisVersion(workDraft.reportVersion)}>
            {workDraft.workNo}차 준비 중 · 분석 v{workDraft.reportVersion}</button>}
            {executionRuns.slice().reverse().map((run, index) => <button key={run.id}
              onClick={() => setSelectedAnalysisVersion(run.reportVersion)}>
              {run.workNo || executionRuns.length - index}차 · 분석 v{run.reportVersion}</button>)}</div>
          {!executionRuns.length && !workDraft && <p>예정된 1차 작업은 최신 분석 v{latest.version}을 기준으로 합니다.</p>}</div>}
        <PrototypeAnalysisReport reports={reports} selectedVersion={selectedAnalysisVersion}
          onSelectVersion={setSelectedAnalysisVersion} /></>}
      {tab === '작업 실행' && latest && <PrototypeExecutionDashboard inquiry={inquiry} latest={latest}
        reports={reports} selectedWorkRunId={selectedWorkRunId} setSelectedWorkRunId={setSelectedWorkRunId}
        executionRuns={executionRuns} conditions={conditions} globalConditions={data.globalConditions} setConditions={setConditions}
        selectedTasks={selectedTasks} setSelectedTasks={setSelectedTasks} busy={busy} locked={locked}
        workDraft={workDraft} canCreateWork={canCreateWork} createNewWork={createNewWork} canExecute={canExecute}
        saveConditions={saveConditions} launchExecution={() => setModal('execute')}
        showResult={() => setTab('처리 결과')} showHistory={() => setTab('처리 이력')} showAnalysis={showAnalysis} />}
      {tab === '작업 실행' && !latest && <><h2>처리 조건</h2><p className="prototype-muted">체크한 항목은 필요한 경우 수행할 수 있는 범위입니다. 실제 작업을 강제하지 않습니다.</p>
        {busy && <div className="prototype-info-note">Mock 작업 진행 중에는 조건·추가 지시·작업 선택을 변경할 수 없습니다.</div>}
        <div className="prototype-condition-grid">{conditionOptions.map(([key, label]) => <label className="prototype-check" key={key}>
          <input type="checkbox" disabled={busy} checked={Boolean(conditions[key])} onChange={event => setConditions(current => ({ ...current, [key]: event.target.checked }))} />{label}</label>)}</div>
        <div className="prototype-inline-actions"><button disabled={busy} onClick={() => setConditions(current => ({ ...current, ...Object.fromEntries(conditionOptions.map(([key]) => [key, true])) }))}>전체 선택</button>
          <button disabled={busy} onClick={() => setConditions(current => ({ ...current, ...Object.fromEntries(conditionOptions.map(([key]) => [key, false])) }))}>전체 해제</button>
          <button disabled={busy} onClick={() => setConditions(current => ({ ...current, ...defaultConditions, ...data.globalConditions }))}>기본값 복원</button></div>
        <h2>추가 작업 지시</h2><textarea className="prototype-full-textarea" rows="4" value={conditions.instructions}
          disabled={busy} onChange={event => setConditions(current => ({ ...current, instructions: event.target.value }))} placeholder="필요한 경우 작업 범위와 검증 기준을 적어 주세요." />
        <div className="prototype-section-head"><h2>예상 작업 목록</h2>{latest && <span className="prototype-muted">최신 분석 v{latest.version} 기준</span>}</div>
        {latest ? <><div className="prototype-table-wrap"><table><thead><tr><th>선택</th><th>작업 유형</th><th>작업 대상 및 내용</th><th>상태</th><th>수행 시간</th><th>결과</th></tr></thead><tbody>
          {latest.tasks.map(item => <tr key={item.taskId}><td><input type="checkbox" aria-label={`${item.description} 선택`}
            disabled={busy} checked={selectedTasks.includes(item.taskId)} onChange={() => toggleTask(item.taskId)} /></td><td>{item.type}</td><td>{item.description}</td>
            <td>{execution?.reportVersion === latest.version ? taskStatusLabels[executionTasks.find(task => task.taskId === item.taskId)?.status] || '선택 제외' : '미실행'}</td>
            <td>{execution?.reportVersion === latest.version ? mockDuration(executionTasks.find(task => task.taskId === item.taskId)?.startedAt,
              executionTasks.find(task => task.taskId === item.taskId)?.completedAt) : '-'}</td>
            <td>{execution?.reportVersion === latest.version ? executionTasks.find(task => task.taskId === item.taskId)?.result || '-' : '-'}</td></tr>)}</tbody></table></div>
          <div className="prototype-inline-actions"><button disabled={busy} onClick={() => setSelectedTasks(latest.tasks.map(item => item.taskId))}>전체 선택</button>
            <button disabled={busy} onClick={() => setSelectedTasks([])}>전체 해제</button></div></> : <p className="prototype-muted">분석 결과가 없어 실행할 예상 작업이 없습니다.</p>}
        {execution && <div className="prototype-execution-progress"><div className="prototype-section-head"><h3>최근 작업 실행 · 분석 v{execution.reportVersion}</h3>
          <strong>{taskStatusLabels[execution.status] || execution.status}</strong></div>
          <progress max="100" value={progress} aria-label="선택 작업 진행률" /><p>완료 {completedTasks}/{executionTasks.length}건 · 진행률 {progress}% · 전체 수행 시간 {mockDuration(execution.startedAt, execution.completedAt)}</p>
          {execution.status === 'FAILED' && <p className="prototype-failure">실패 원인: {executionTasks.find(item => item.status === 'FAILED')?.result || 'Mock 실행 실패'}</p>}
          {executionRuns.length > 1 && <details><summary>이전 실행 {executionRuns.length - 1}건</summary><ul>{executionRuns.slice(0, -1).reverse().map(run =>
            <li key={run.id}>분석 v{run.reportVersion} · {taskStatusLabels[run.status] || run.status} · {mockDuration(run.startedAt, run.completedAt)}
              <ul>{run.tasks.map(task => <li key={task.taskId}>{task.description} · {taskStatusLabels[task.status] || task.status} · {mockDuration(task.startedAt, task.completedAt)}</li>)}</ul></li>)}</ul></details>}</div>}
        <div className="prototype-execution-footer"><span>선택된 작업 {selectedTasks.length}건</span><div><button disabled={busy} onClick={saveConditions}>조건 저장</button>
          <button className="primary" disabled={!canExecute} onClick={() => setModal('execute')}>문제 해결 실행</button></div></div>
        {!canExecute && <p className="prototype-muted">{!latest ? '분석 결과가 필요합니다.' : busy ? 'AI 작업 진행 중에는 실행할 수 없습니다.' : inquiry.inquiryStatus === 'COMPLETED' ? '완료 문의는 재처리 가능한 상태로 변경한 뒤 실행하세요.' : '작업을 선택하세요.'}</p>}</>}
      {tab === '처리 결과' && <><h2>처리 결과</h2>
        <PrototypeWorkResults executionRuns={executionRuns} workResults={data.workResults?.[id] || {}}
          fallbackResult={data.results?.[id]} /></>}
      {tab === '처리 이력' && <><h2>처리 이력</h2><div className="prototype-timeline">{(inquiry.history || []).map((entry, index) =>
        <div key={`${entry.changedAt}-${index}`}><time>{entry.changedAt}</time><span className="prototype-timeline-dot" />
          <p><strong>{entry.action || (entry.previousStatus ? `${statusLabels[entry.previousStatus]} → ${statusLabels[entry.inquiryStatus]}` : '문의 접수')}</strong><br />
            {entry.previousStatus ? `${statusLabels[entry.previousStatus]} → ${statusLabels[entry.inquiryStatus]}` : statusLabels[entry.inquiryStatus]} · {entry.changedBy}</p></div>)}</div></>}
      {tab === '답변' && <><h2>답변 초안</h2><p className="prototype-muted">ITSM 연동 전 검토용 초안입니다. 외부 발송 기능은 없습니다.</p>
        <textarea className="prototype-full-textarea" rows="8" value={draft} onChange={event => setDraft(event.target.value)} placeholder="고객사에 전달할 답변 초안을 작성하세요." />
        <div className="prototype-inline-actions"><button onClick={() => setData(current => ({ ...current, replyDrafts: { ...current.replyDrafts, [id]: draft } }))}>초안 저장</button>
          <button className="primary" disabled={inquiry.inquiryStatus !== 'IN_PROGRESS' || !draft.trim() || busy}
            onClick={completeReply}>답변 완료</button></div></>}
    </section>
    {modal === 'reject' && <PrototypeModal title="문의 반려" onClose={() => setModal('')}
      footer={<><button onClick={() => setModal('')}>취소</button><button className="primary" type="submit" form="prototype-reject-inquiry"
        disabled={!rejectionReason.trim()}>반려</button></>}>
      <form id="prototype-reject-inquiry" onSubmit={rejectInquiry}><label className="prototype-field">반려 사유 *
        <textarea rows="4" required value={rejectionReason} onChange={event => setRejectionReason(event.target.value)} /></label></form></PrototypeModal>}
    {modal === 'edit' && <PrototypeModal title="문의 수정" onClose={() => setModal('')} footer={<><button onClick={() => setModal('')}>취소</button><button form="prototype-edit-inquiry" type="submit" className="primary">저장</button></>}>
      <form id="prototype-edit-inquiry" className="prototype-form-grid" onSubmit={saveEdit}><label className="span-two">문의 제목<input value={edit.title || ''} onChange={event => setEdit(current => ({ ...current, title: event.target.value }))} required /></label>
        <label>담당자<select value={edit.assignee || ''} onChange={event => setEdit(current => ({ ...current, assignee: event.target.value }))}><option>김담당</option><option>이관리</option></select></label>
        <label className="span-two">문의 내용<textarea rows="6" value={edit.content || ''} onChange={event => setEdit(current => ({ ...current, content: event.target.value }))} required /></label></form></PrototypeModal>}
    {modal === 'new-work' && <PrototypeModal title="다음 작업 차수 생성" onClose={() => setModal('')}
      footer={<><button onClick={() => setModal('')}>취소</button><button className="primary" form="prototype-new-work" type="submit" disabled={!followUpQuestion.trim()}>새 작업 생성</button></>}>
      <form id="prototype-new-work" onSubmit={confirmNewWork}><p className="prototype-muted">추가 질문을 입력하면 Mock 재분석 보고서를 새 버전으로 만들고 분석 결과 탭에서 보여줍니다. 검토 후 다음 차수 작업을 실행할 수 있습니다.</p>
        <label className="prototype-field">추가 질문 *<textarea rows="5" required value={followUpQuestion}
          placeholder="이전 작업 결과를 바탕으로 추가 확인하거나 처리할 내용을 입력하세요."
          onChange={event => setFollowUpQuestion(event.target.value)} /></label></form></PrototypeModal>}
    {modal === 'execute' && <PrototypeModal title="문제 해결 실행 확인" onClose={() => setModal('')} wide footer={<><button onClick={() => setModal('')}>취소</button><button className="primary" onClick={launchResolution}>Mock 실행 시작</button></>}>
      <div className="prototype-info-note">실제 소스 수정, DB 변경, 서버 접속, 배포는 수행하지 않습니다.</div>
      <dl className="prototype-confirm-list"><dt>대상 문의</dt><dd>#{inquiry.id} {inquiry.title}</dd><dt>프로젝트</dt><dd>{inquiry.project}</dd>
        <dt>분석 보고서</dt><dd>v{latest?.version}</dd><dt>선택 작업</dt><dd>{selectedTasks.length}건</dd>
        <dt>허용한 처리 조건</dt><dd>{conditionOptions.filter(([key]) => conditions[key]).map(([, label]) => label).join(', ') || '없음'}</dd>
        <dt>추가 질문</dt><dd>{workDraft?.followUpQuestion || '없음'}</dd>
        <dt>추가 지시</dt><dd>{conditions.instructions || '없음'}</dd></dl>
      <label className="prototype-check"><input type="checkbox" checked={simulateFailure} onChange={event => setSimulateFailure(event.target.checked)} />마지막 작업 실패 흐름 시연</label></PrototypeModal>}
  </>
}
