import React, { useEffect, useRef, useState } from 'react'
import { Link, useNavigate } from 'react-router'
import { usePrototype } from '../../state/PrototypeContext.jsx'
import { taskStatusLabels } from '../../interfaces/prototypeWorkflow.js'
import { mockAiSteps } from '../../api/prototype.js'
import { createMockExecution, mockAllowedTasks, mockAnalysis, mockDuration, mockResolution } from '../../api/prototypeAiWorkflow.js'
import { PrototypeStatus } from '../../components/PrototypeUi.jsx'
import PrototypeMarkdown from '../../components/PrototypeMarkdown.jsx'
import Icon from '../../components/Icon.jsx'

const aiStatuses = ['IDLE', 'RUNNING', 'WAITING_INPUT', 'STOPPING', 'COMPLETED', 'FAILED', 'CANCELLED']
const initialChat = { title: '독립 작업 세션', status: 'IDLE', messages: [], agent: 'CODEX', model: '기본 모델', reasoning: 'MEDIUM',
  account: '회사 공통 Codex', environment: 'DEV', references: [], attachments: [] }
const pause = ms => new Promise(resolve => window.setTimeout(resolve, ms))

export default function PrototypeChat({ roomId, intent = '', embedded = false, onClose, onRoomChange }) {
  const navigate = useNavigate()
  const { data, setData } = usePrototype()
  const inquiry = (data.inquiries || []).find(item => item.id === roomId)
  const saved = data.chats?.[roomId]
  const chat = { ...initialChat, ...(saved || {}), title: saved?.title || inquiry?.title || '독립 작업 세션' }
  const [draft, setDraft] = useState('')
  const [leftOpen, setLeftOpen] = useState(true)
  const [rightOpen, setRightOpen] = useState(true)
  const [fileNames, setFileNames] = useState([])
  const [showSettings, setShowSettings] = useState(true)
  const stopRef = useRef(false)
  const runningRef = useRef(false)
  const bottomRef = useRef(null)
  const conversations = Object.entries(data.chats || {})
  const execution = data.executionRuns?.[roomId]?.at(-1)

  useEffect(() => { bottomRef.current?.scrollIntoView({ behavior: 'smooth' }) }, [chat.messages?.length])
  useEffect(() => {
    if (!embedded && ['RUNNING', 'STOPPING'].includes(saved?.status)) {
      setData(current => ({ ...current, chats: { ...current.chats, [roomId]: { ...current.chats[roomId], status: 'FAILED' } } }))
    }
  }, [roomId])
  useEffect(() => {
    if (chat.pendingIntent === 'resolution' && !runningRef.current) {
      setData(current => ({ ...current, chats: { ...current.chats, [roomId]: { ...current.chats[roomId], pendingIntent: null } } }))
      run(`최신 분석 보고서와 선택된 작업, 처리 조건, 추가 작업 지시에 따라 문제 해결을 진행해 주세요.${chat.followUpQuestion ? ` 추가 질문: ${chat.followUpQuestion}` : ''} (Mock 실행)`, 'resolution')
    }
  }, [roomId, chat.pendingIntent])
  useEffect(() => {
    const requestedIntent = embedded ? intent : intent || new URLSearchParams(window.location.search).get('intent')
    if (!inquiry || !requestedIntent || runningRef.current) return
    if (requestedIntent === 'analysis' && !(data.reports?.[roomId] || []).length) {
      run(`${inquiry.title} 원인을 분석해 주세요. (Mock 분석)`, 'analysis')
    }
  }, [roomId, intent])

  function updateChat(change) {
    setData(current => ({ ...current, chats: { ...current.chats, [roomId]: {
      ...initialChat, ...(current.chats?.[roomId] || {}), ...change
    } } }))
  }

  function appendMessage(message) {
    setData(current => {
      const currentChat = { ...initialChat, ...(current.chats?.[roomId] || {}) }
      return { ...current, chats: { ...current.chats, [roomId]: { ...currentChat,
        messages: [...currentChat.messages, { id: `${Date.now()}-${Math.random()}`, at: new Date().toLocaleTimeString('ko-KR'), ...message }] } } }
    })
  }

  async function run(message, mode = 'chat') {
    if (!message.trim() || runningRef.current || ['RUNNING', 'STOPPING'].includes(chat.status)) return
    if (['analysis', 'reanalysis', 'resolution', 'custom'].includes(mode) && inquiry?.inquiryStatus !== 'IN_PROGRESS') return
    const latestReport = data.reports?.[roomId]?.at(-1)
    const selectedIds = mode === 'resolution' && latestReport
      ? (data.selectedTasks?.[roomId]?.version === latestReport.version
        ? data.selectedTasks[roomId].ids : latestReport.tasks.map(item => item.taskId)) : []
    if (mode === 'resolution' && (!latestReport || !selectedIds.length)) return
    const previousRun = data.executionRuns?.[roomId]?.at(-1)
    const workDraft = data.workDrafts?.[roomId]
    if (mode === 'custom' && (inquiry?.inquiryStatus === 'COMPLETED' || inquiry?.repliedAt ||
      (['COMPLETED', 'FAILED'].includes(previousRun?.status) && !workDraft))) return
    if (mode === 'resolution' && (inquiry?.inquiryStatus === 'COMPLETED' || inquiry?.repliedAt ||
      (['COMPLETED', 'FAILED'].includes(previousRun?.status) && !workDraft))) return
    const workNo = workDraft?.workNo || 1
    const conditions = { ...data.globalConditions, ...data.inquiryConditions?.[roomId] }
    const runnableIds = mode === 'resolution'
      ? mockAllowedTasks(latestReport, selectedIds, conditions).map(item => item.taskId) : []
    const executionId = `mock-run-${Date.now()}`
    const simulateFailure = mode === 'resolution' && Boolean(chat.simulateFailure) && runnableIds.length > 0
    const failedTaskId = simulateFailure ? runnableIds.at(-1) : null
    runningRef.current = true
    stopRef.current = false
    if (mode === 'analysis') {
      setData(current => ({ ...current, inquiries: current.inquiries.map(item => item.id === roomId
        ? { ...item, analysisStartedAt: item.analysisStartedAt || new Date().toISOString() } : item) }))
    }
    if (mode === 'resolution') {
      setData(current => ({ ...current,
        executionRuns: { ...current.executionRuns, [roomId]: [...(current.executionRuns?.[roomId] || []),
          createMockExecution(latestReport, selectedIds, conditions, simulateFailure, executionId, workNo,
            workDraft?.followUpQuestion || '')] },
        workDrafts: { ...current.workDrafts, [roomId]: null },
        inquiries: current.inquiries.map(item => item.id === roomId ? { ...item,
          history: [{ previousStatus: item.inquiryStatus, inquiryStatus: item.inquiryStatus, changedBy: '이관리',
            changedAt: new Date().toLocaleString('sv-SE').slice(0, 16), action: '문제 해결 실행' }, ...(item.history || [])] } : item) }))
    }
    appendMessage({ role: 'user', kind: 'text', text: message.trim(), files: fileNames })
    updateChat({ status: 'RUNNING', activeMode: mode, title: inquiry?.title || chat.title })
    setDraft('')
    setFileNames([])
    const steps = mockAiSteps(message, inquiry, mode)
    for (const step of steps) {
      await pause(650)
      if (stopRef.current) { runningRef.current = false; return }
      appendMessage({ role: 'assistant', ...step })
    }
    if (mode === 'resolution') {
      for (const taskId of runnableIds) {
        setData(current => ({ ...current, executionRuns: { ...current.executionRuns,
          [roomId]: current.executionRuns[roomId].map(run => run.id === executionId ? { ...run,
            tasks: run.tasks.map(task => task.taskId === taskId ? { ...task, status: 'RUNNING', startedAt: new Date().toISOString() } : task) } : run) } }))
        await pause(1100)
        const failed = taskId === failedTaskId
        setData(current => ({ ...current, executionRuns: { ...current.executionRuns,
          [roomId]: current.executionRuns[roomId].map(run => run.id === executionId ? { ...run,
            tasks: run.tasks.map(task => task.taskId === taskId ? { ...task, status: failed ? 'FAILED' : 'COMPLETED',
              completedAt: new Date().toISOString(), result: failed ? 'Mock 실패 시연: 검증 결과 불일치' : 'Mock 작업 완료' } : task) } : run) } }))
        if (failed) appendMessage({ role: 'system', kind: 'text', text: '마지막 작업 실패 · Mock 검증 결과 불일치' })
      }
    }
    if (mode === 'chat' && message.includes('실패')) {
      appendMessage({ role: 'system', kind: 'text', text: 'Mock 실행 실패 · 도구 호출 결과를 확인해 주세요.' })
      updateChat({ status: 'FAILED' })
    } else if (mode === 'chat' && message.includes('입력 필요')) {
      appendMessage({ role: 'assistant', kind: 'text', text: '추가 확인이 필요합니다. 조건을 알려주세요.' })
      updateChat({ status: 'WAITING_INPUT' })
    } else {
      if (inquiry && ['analysis', 'reanalysis', 'resolution', 'custom'].includes(mode)) {
        setData(current => {
          const currentReports = current.reports?.[roomId] || []
          const latest = currentReports[currentReports.length - 1]
          const currentInquiry = current.inquiries.find(item => item.id === roomId)
          const report = ['analysis', 'reanalysis'].includes(mode)
            ? mockAnalysis(currentInquiry, latest, current.chats?.[roomId]?.messages || []) : null
          const successfulIds = selectedIds.filter(taskId => taskId !== failedTaskId)
          const baseResult = mode === 'resolution'
            ? mockResolution(latest, successfulIds, conditions, conditions.instructions || '') : null
          const result = mode === 'resolution' && simulateFailure
            ? { ...baseResult, status: 'FAILED', unresolved: `Mock 실패: ${latest.tasks.find(item => item.taskId === failedTaskId)?.description} · 검증 결과 불일치`,
              summary: '일부 작업이 실패했습니다. 완료된 Mock 작업 결과는 유지됩니다.' }
            : mode === 'resolution' ? baseResult
            : mode === 'custom' ? { status: 'COMPLETED', summary: '담당자의 직접 지시를 Mock 처리했습니다. 실제 변경은 없습니다.',
              performed: [{ taskId: null, description: message, status: 'COMPLETED' }], files: [], dbObjects: [],
              dataChanges: [], testData: [], verification: 'Mock 결과 확인', unresolved: '없음' } : null
          const changedAt = new Date().toLocaleString('sv-SE').slice(0, 16)
          return { ...current,
            reports: report ? { ...current.reports, [roomId]: [...currentReports, report] } : current.reports,
            results: result ? { ...current.results, [roomId]: result } : current.results,
            workResults: mode === 'resolution' ? { ...current.workResults,
              [roomId]: { ...current.workResults?.[roomId], [executionId]: result } } : current.workResults,
            executionRuns: mode === 'resolution' ? { ...current.executionRuns,
              [roomId]: current.executionRuns[roomId].map(run => run.id === executionId ? { ...run,
                status: simulateFailure ? 'FAILED' : 'COMPLETED', completedAt: new Date().toISOString() } : run) } : current.executionRuns,
            inquiries: current.inquiries.map(item => item.id === roomId ? { ...item,
              history: [{ previousStatus: item.inquiryStatus, inquiryStatus: item.inquiryStatus, changedBy: '이관리', changedAt,
                action: mode === 'analysis' ? '최초 분석' : mode === 'reanalysis' ? '문제점 재분석' : mode === 'custom' ? '직접 작업 지시' : simulateFailure ? '실행 실패' : '실행 완료' }, ...(item.history || [])] } : item) }
        })
      }
      updateChat({ status: mode === 'resolution' && simulateFailure ? 'FAILED' : 'COMPLETED', activeMode: null, simulateFailure: false })
    }
    runningRef.current = false
  }

  async function stop() {
    if (!runningRef.current || chat.activeMode === 'resolution') return
    stopRef.current = true
    updateChat({ status: 'STOPPING' })
    await pause(650)
    appendMessage({ role: 'system', kind: 'text', text: '사용자가 Mock 실행을 중지했습니다.' })
    updateChat({ status: 'CANCELLED' })
    runningRef.current = false
  }

  function openRoom(id) { if (onRoomChange) onRoomChange(id); else navigate(`/prototype/chat/${id}`) }
  function newRoom() { openRoom(`general-${Date.now()}`) }
  function attach(event) { setFileNames(current => [...current, ...Array.from(event.target.files || []).map(file => file.name)]) }
  function paste(event) {
    const images = Array.from(event.clipboardData?.items || []).filter(item => item.type.startsWith('image/'))
    if (images.length) setFileNames(current => [...current, ...images.map((_, index) => `붙여넣은 이미지 ${index + 1}`)])
  }

  return <div className={`prototype-chat${data.preferences?.theme === 'DARK' ? ' dark' : ''}${leftOpen ? '' : ' left-closed'}${rightOpen ? '' : ' right-closed'}`}>
    <header className="prototype-chat-header"><div className="prototype-chat-header-start"><button className="icon-button" onClick={() => setLeftOpen(value => !value)} aria-label="대화방 목록 접기"><Icon name="menu" /></button>
      <strong>AI 작업 세션</strong><span className="prototype-demo-label">MOCK</span></div>
      <div className="prototype-chat-header-end">{inquiry && <Link to={`/prototype/inquiries/all/${roomId}`} target={embedded ? undefined : '_blank'} onClick={embedded ? onClose : undefined}>문의 #{roomId} ↗</Link>}
        <PrototypeStatus value={chat.status} type="ai" />{inquiry && <><button disabled={runningRef.current || inquiry.inquiryStatus !== 'IN_PROGRESS' || !data.reports?.[roomId]?.length}
          onClick={() => run('현재까지의 대화와 기존 보고서를 바탕으로 문제점을 재분석해 주세요. 실제 수정은 하지 마세요.', 'reanalysis')}>문제점 재분석</button>
          <button disabled={runningRef.current || !data.reports?.[roomId]?.length || inquiry.inquiryStatus !== 'IN_PROGRESS' ||
            inquiry.repliedAt || (['COMPLETED', 'FAILED'].includes(data.executionRuns?.[roomId]?.at(-1)?.status) && !data.workDrafts?.[roomId])}
            onClick={() => { const reports = data.reports?.[roomId] || []; const latest = reports[reports.length - 1]
              const selected = data.selectedTasks?.[roomId]?.version === latest.version
                ? data.selectedTasks[roomId].ids : latest.tasks.map(item => item.taskId)
              if (!selected.length) { navigate(`/prototype/inquiries/all/${roomId}`); return }
              updateChat({ selectedTaskIds: selected, conditions: { ...data.globalConditions, ...data.inquiryConditions?.[roomId] },
                instructions: data.inquiryConditions?.[roomId]?.instructions || '' })
              run(`최신 분석 결과와 저장된 처리 조건, 선택 작업을 기준으로 문제 해결을 진행해 주세요.${data.workDrafts?.[roomId]?.followUpQuestion ? ` 추가 질문: ${data.workDrafts[roomId].followUpQuestion}` : ''} (Mock 실행)`, 'resolution') }}>문제 해결 실행</button></>}
        <button onClick={() => setShowSettings(value => !value)}>실행 설정</button>
        <button className="icon-button" onClick={() => setRightOpen(value => !value)} aria-label="컨텍스트 패널 접기"><Icon name="sliders" /></button>
        {embedded && <button className="icon-button" onClick={onClose} aria-label="AI 작업 세션 닫기">×</button>}</div></header>
    <aside className="prototype-chat-left"><div className="prototype-section-head"><h2>작업 세션</h2><button onClick={newRoom} title="독립 작업 세션 추가"><Icon name="plus" /></button></div>
      <button className={roomId.startsWith('general') ? 'active' : ''} onClick={newRoom}>+ 새 작업 세션</button>
      {(data.inquiries || []).map(item => <button key={item.id} className={roomId === item.id ? 'active' : ''} onClick={() => openRoom(item.id)}>
        <small>문의 #{item.id} · {data.chats?.[item.id]?.status || 'IDLE'}</small><span>{item.title}</span></button>)}
      {conversations.filter(([id]) => id.startsWith('general')).map(([id, item]) => <button key={id} className={roomId === id ? 'active' : ''} onClick={() => openRoom(id)}>
        <small>독립 작업 세션 · {item.status}</small><span>{item.title}</span></button>)}
      <div className="prototype-chat-history"><h3>작업 이력</h3>{(chat.messages || []).filter(item => item.kind === 'tool').slice(-4).map(item =>
        <p key={item.id}>{item.at} · {item.text}</p>)}</div></aside>
    <main className="prototype-chat-center"><div className="prototype-chat-meta"><h1>{chat.title}</h1>
      <p>{inquiry ? `${inquiry.customer} / ${inquiry.project}` : '프로젝트 미연결'} · {chat.environment} · {chat.agent} · {chat.account}</p></div>
      {showSettings && <div className="prototype-chat-settings"><label>Agent<select value={chat.agent} onChange={event => updateChat({ agent: event.target.value })}><option>CODEX</option><option>CLAUDE_CODE</option></select></label>
        <label>모델<select value={chat.model} onChange={event => updateChat({ model: event.target.value })}><option>기본 모델</option><option>분석 모델</option></select></label>
        <label>Reasoning<select value={chat.reasoning} onChange={event => updateChat({ reasoning: event.target.value })}><option>LOW</option><option>MEDIUM</option><option>HIGH</option></select></label>
        <label>실행 계정<select value={chat.account} onChange={event => updateChat({ account: event.target.value })}>{(data.accounts || []).filter(account => account.enabledYn).map(account =>
          <option key={account.id}>{account.name}</option>)}</select></label>
        <label>환경<select value={chat.environment} onChange={event => updateChat({ environment: event.target.value })}><option>DEV</option><option>PROD</option></select></label></div>}
      <div className="prototype-chat-stream">{!chat.messages?.length && <div className="prototype-chat-welcome"><Icon name="terminal" size={28} /><h2>작업 대화를 시작하세요</h2>
        <p>최초 분석과 추가 대화, 재분석, 해결 실행을 Mock 흐름으로 확인할 수 있습니다. 실제 터미널과 AI 계정은 실행되지 않습니다.</p>
        <button disabled={Boolean(inquiry && inquiry.inquiryStatus !== 'IN_PROGRESS')}
          onClick={() => run(inquiry ? `${inquiry.title} 원인을 분석해 주세요` : '작업 범위를 정리해 주세요', inquiry ? 'analysis' : 'chat')}>예시 분석 실행</button></div>}
        {(chat.messages || []).map(message => <article className={`prototype-chat-message role-${message.role}`} key={message.id}>
          <div className="prototype-message-head"><strong>{message.role === 'user' ? '이관리' : message.role === 'system' ? '시스템' : chat.agent}</strong><time>{message.at}</time></div>
          {message.kind === 'tool' ? <details className="prototype-tool-call"><summary><Icon name="terminal" /> {message.text} <span>완료 · Mock</span></summary>
            <pre>시뮬레이션 실행 기록\n$ inspect --preview\n실제 파일·DB·터미널에 접근하지 않았습니다.</pre></details> :
            ['code', 'sql', 'diff'].includes(message.kind) ? <><small className="prototype-code-label">{message.kind.toUpperCase()} · 예시</small>
              <pre className={`prototype-code kind-${message.kind}`}><code>{message.text}</code></pre></> : <PrototypeMarkdown text={message.text} />}
          {message.files?.length > 0 && <div className="prototype-file-chips">{message.files.map(file => <span key={file}>📎 {file}</span>)}</div>}</article>)}
        {chat.status === 'RUNNING' && <div className="prototype-running">● Mock 응답을 작성하고 있습니다…</div>}
        {chat.status === 'STOPPING' && <div className="prototype-running">중지 요청 처리 중…</div>}
        <div className="prototype-chat-scenarios"><span>상태 시연:</span>
          <button onClick={() => run('실패 사례를 확인해 주세요')}>실패</button>
          <button onClick={() => run('입력 필요 사례를 확인해 주세요')}>입력 대기</button>
          <button onClick={() => run('정상 완료 사례를 확인해 주세요')}>완료</button></div>
        <div ref={bottomRef} /></div>
      <form className="prototype-chat-composer" onSubmit={event => { event.preventDefault(); if (chat.status === 'RUNNING') stop(); else run(draft) }}>
        {fileNames.length > 0 && <div className="prototype-file-chips">{fileNames.map((name, index) => <span key={`${name}-${index}`}>{name} <button type="button" onClick={() => setFileNames(current => current.filter((_, i) => i !== index))}>×</button></span>)}</div>}
        <textarea rows="3" value={draft} onChange={event => setDraft(event.target.value)} onPaste={paste}
          placeholder="작업 지시를 입력하세요. 실행 중에도 입력할 수 있습니다." onKeyDown={event => {
            if (event.key === 'Enter' && (event.ctrlKey || event.metaKey)) { event.preventDefault(); run(draft) }
          }} />
        <div><label className="prototype-file-button">파일 첨부<input type="file" multiple hidden onChange={attach} /></label>
          <span>Ctrl+Enter 전송 · 현재 {aiStatuses.includes(chat.status) ? chat.status : 'IDLE'}</span>
          {inquiry && <button type="button" disabled={!draft.trim() || runningRef.current || inquiry.inquiryStatus !== 'IN_PROGRESS' ||
            inquiry.repliedAt || (['COMPLETED', 'FAILED'].includes(data.executionRuns?.[roomId]?.at(-1)?.status) && !data.workDrafts?.[roomId])}
            onClick={() => run(draft, 'custom')}>직접 작업 지시 · Mock</button>}
          <button type="submit" className={chat.status === 'RUNNING' && chat.activeMode !== 'resolution' ? 'danger' : 'primary'}
            disabled={chat.status === 'STOPPING' || (chat.status === 'RUNNING' && chat.activeMode === 'resolution') || (chat.status !== 'RUNNING' && !draft.trim())}>
            {chat.status === 'RUNNING' ? chat.activeMode === 'resolution' ? '작업 진행 중' : '중지' : chat.status === 'STOPPING' ? '중지 중' : 'Mock 전송'}</button></div></form></main>
    <aside className="prototype-chat-right"><div className="prototype-section-head"><h2>컨텍스트</h2><button className="icon-button" onClick={() => setRightOpen(false)}>×</button></div>
      <section><h3>연결 정보</h3><dl><dt>프로젝트</dt><dd>{inquiry?.project || '미연결'}</dd><dt>Git 브랜치</dt><dd>main · 예시</dd><dt>작업 환경</dt><dd>{chat.environment}</dd></dl></section>
      <section><h3>참조 대화방</h3>{Object.entries(data.chats || {}).filter(([id]) => id !== roomId).map(([id, room]) =>
        <label className="prototype-check" key={id}><input type="checkbox" checked={chat.references.includes(id)} onChange={event => updateChat({ references: event.target.checked ? [...chat.references, id] : chat.references.filter(value => value !== id) })} />{room.title || id}</label>)}
        {!Object.entries(data.chats || {}).filter(([id]) => id !== roomId).length && <p>참조할 대화방이 없습니다.</p>}</section>
      <section><h3>연결된 MCP 도구</h3><p>Git · DB · 로그 (화면 예시)</p></section>
      <section><h3>첨부파일</h3><p>{inquiry?.attachments?.map(file => file.name).join(', ') || '없음'}</p></section>
      <section><h3>적용 지침</h3><p>회사 공통 AGENTS.md · 개인 지침</p></section>
      <section><h3>선택한 예상 작업</h3><p>{chat.selectedTaskIds?.length || 0}건 선택</p>
        {execution && <><p>최근 실행 {taskStatusLabels[execution.status] || execution.status} · {mockDuration(execution.startedAt, execution.completedAt)}</p>
          <ul className="prototype-chat-task-list">{execution.tasks.map(task => <li key={task.taskId}>{task.description}<br />
            <small>{taskStatusLabels[task.status] || task.status} · {mockDuration(task.startedAt, task.completedAt)}</small></li>)}</ul></>}</section>
      <section><h3>변경된 파일</h3><p>Mock 실행에서는 실제 파일 변경 없음</p></section></aside>
  </div>
}
