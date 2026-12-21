import React, { useEffect, useLayoutEffect, useRef, useState } from 'react'
import { Link } from 'react-router'
import { usePrototype } from '../../state/PrototypeContext.jsx'
import { mockChatReply } from '../../api/prototype.js'
import { createMockExecution, mockAllowedTasks, mockAnalysis, mockResolution } from '../../api/prototypeAiWorkflow.js'
import PrototypeMarkdown from '../../components/PrototypeMarkdown.jsx'

const messagePageSize = 30
const initialChat = { title: '독립 작업 세션', status: 'IDLE', messages: [], agent: 'CODEX', account: '회사 공통 Codex' }
const pause = ms => new Promise(resolve => window.setTimeout(resolve, ms))

export default function PrototypeChat({ roomId, intent = '', embedded = false, onClose }) {
  const { data, setData } = usePrototype()
  const inquiry = (data.inquiries || []).find(item => item.id === roomId)
  const saved = data.chats?.[roomId]
  const chat = { ...initialChat, ...(saved || {}), title: saved?.title || inquiry?.title || '독립 작업 세션' }
  const [draft, setDraft] = useState('')
  const [contextOpen, setContextOpen] = useState(() => Boolean(inquiry))
  const [fileNames, setFileNames] = useState([])
  const messages = chat.messages.filter(message => message.kind === 'text')
  const [firstVisible, setFirstVisible] = useState(() => Math.max(0, messages.length - messagePageSize))
  const runningRef = useRef(false)
  const streamRef = useRef(null)
  const prependRef = useRef(null)
  const followLatestRef = useRef(true)
  const account = (data.accounts || []).find(item => item.name === chat.account && item.agent === chat.agent)
  const project = data.catalog?.projects.find(item => item.customer === inquiry?.customer && item.name === inquiry?.project)
  const instructions = (data.projectInstructions || []).filter(item => item.ownerType === 'COMPANY' && item.enabledYn &&
    item.projectIds.includes(project?.id))
  const waiting = ['RUNNING', 'STOPPING'].includes(chat.status)

  useLayoutEffect(() => {
    const stream = streamRef.current
    if (prependRef.current) {
      const { height, top } = prependRef.current
      prependRef.current = null
      stream.scrollTop = stream.scrollHeight - height + top
    } else if (followLatestRef.current) {
      stream.scrollTop = stream.scrollHeight
    }
  }, [firstVisible, messages.length])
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
    if ((!message.trim() && !fileNames.length) || runningRef.current || waiting) return
    if (mode !== 'chat' && inquiry?.inquiryStatus !== 'IN_PROGRESS') return
    const latestReport = data.reports?.[roomId]?.at(-1)
    const selectedIds = mode === 'resolution' && latestReport
      ? (data.selectedTasks?.[roomId]?.version === latestReport.version
        ? data.selectedTasks[roomId].ids : latestReport.tasks.map(item => item.taskId)) : []
    if (mode === 'resolution' && (!latestReport || !selectedIds.length)) return
    const previousRun = data.executionRuns?.[roomId]?.at(-1)
    const workDraft = data.workDrafts?.[roomId]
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
    followLatestRef.current = true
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
    appendMessage({ role: 'user', kind: 'text', text: message.trim(), files: mode === 'chat' ? fileNames : [] })
    updateChat({ status: 'RUNNING', activeMode: mode, title: inquiry?.title || chat.title })
    setDraft('')
    setFileNames([])
    await pause(950)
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
      }
    }
    if (mode === 'chat' && message.trim() === '실패 사례를 확인해 주세요') {
      appendMessage({ role: 'system', kind: 'text', text: '응답을 완료하지 못했습니다. 다시 전송해 주세요.' })
      updateChat({ status: 'FAILED', activeMode: null })
    } else {
      if (inquiry && mode !== 'chat') {
        setData(current => {
          const currentReports = current.reports?.[roomId] || []
          const latest = currentReports[currentReports.length - 1]
          const currentInquiry = current.inquiries.find(item => item.id === roomId)
          const report = mode === 'analysis'
            ? mockAnalysis(currentInquiry, latest, current.chats?.[roomId]?.messages || []) : null
          const successfulIds = selectedIds.filter(taskId => taskId !== failedTaskId)
          const baseResult = mode === 'resolution'
            ? mockResolution(latest, successfulIds, conditions, conditions.instructions || '') : null
          const result = mode === 'resolution' && simulateFailure
            ? { ...baseResult, status: 'FAILED', unresolved: `Mock 실패: ${latest.tasks.find(item => item.taskId === failedTaskId)?.description} · 검증 결과 불일치`,
              summary: '일부 작업이 실패했습니다. 완료된 Mock 작업 결과는 유지됩니다.' }
            : baseResult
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
                action: mode === 'analysis' ? '최초 분석' : simulateFailure ? '실행 실패' : '실행 완료' }, ...(item.history || [])] } : item) }
        })
      }
      const reply = mode === 'analysis' ? '최초 분석 보고서를 작성했어요. 문의 상세의 분석 결과 탭에서 확인할 수 있습니다.'
        : mode === 'resolution' ? (simulateFailure
          ? '일부 작업에 실패했어요. 문의 상세의 처리 결과 탭에서 확인할 수 있습니다.'
          : '작업이 완료됐어요. 문의 상세의 처리 결과 탭에서 확인할 수 있습니다.')
        : mockChatReply(inquiry, latestReport, fileNames)
      appendMessage({ role: 'assistant', kind: 'text', text: reply, agent: chat.agent, account: chat.account })
      updateChat({ status: mode === 'resolution' && simulateFailure ? 'FAILED' : 'COMPLETED', activeMode: null, simulateFailure: false })
    }
    runningRef.current = false
  }

  function loadEarlier() {
    if (!firstVisible || prependRef.current) return
    const stream = streamRef.current
    followLatestRef.current = false
    prependRef.current = { height: stream.scrollHeight, top: stream.scrollTop }
    setFirstVisible(current => Math.max(0, current - messagePageSize))
  }

  function attach(event) {
    const selected = Array.from(event.target.files).map(file => file.name)
    setFileNames(current => [...current, ...selected])
    event.target.value = ''
  }
  function paste(event) {
    const images = Array.from(event.clipboardData?.items || []).filter(item => item.type.startsWith('image/'))
    if (images.length) setFileNames(current => [...current, ...images.map((_, index) => `붙여넣은 이미지 ${index + 1}`)])
  }

  return <div className={`prototype-chat conversation-only${contextOpen ? ' context-open' : ''}${data.preferences?.theme === 'DARK' ? ' dark' : ''}`}>
    <header className="prototype-chat-header">
      <div className="prototype-chat-header-start"><strong>AI 작업 세션</strong><span className="prototype-demo-label">MOCK</span></div>
      <div className="prototype-chat-header-end">
        {inquiry && <Link to={`/prototype/inquiries/all/${roomId}`} onClick={embedded ? onClose : undefined}>문의 #{roomId}</Link>}
        {inquiry && <button type="button" aria-expanded={contextOpen} onClick={() => setContextOpen(value => !value)}>컨텍스트</button>}
        {embedded && <button type="button" className="icon-button" onClick={onClose} aria-label="AI 작업 세션 닫기">×</button>}
      </div>
    </header>
    <main className="prototype-chat-center">
      <div className="prototype-chat-meta">
        <h1>{chat.title}</h1>
        <p>{inquiry && <>{inquiry.customer} / {inquiry.project} · </>}{chat.agent} · {chat.account}</p>
        <div className="prototype-chat-usage" aria-label="실행 계정 사용량">
          <span>기본 사용량 <strong>{account?.primaryUsedPercent == null ? '정보 없음' : `${account.primaryUsedPercent}%`}</strong>
            {account?.primaryResetAt && <small> · 초기화 {account.primaryResetAt}</small>}</span>
          {account?.secondaryUsedPercent != null && <span>추가 사용량 <strong>{account.secondaryUsedPercent}%</strong>
            {account.secondaryResetAt && <small> · 초기화 {account.secondaryResetAt}</small>}</span>}
        </div>
      </div>
      <div className="prototype-chat-stream" ref={streamRef} onScroll={event => {
        const stream = event.currentTarget
        followLatestRef.current = stream.scrollHeight - stream.scrollTop - stream.clientHeight < 48
        if (stream.scrollTop === 0 && !followLatestRef.current) loadEarlier()
      }}>
        {firstVisible > 0 && <div className="prototype-chat-earlier"><button type="button" onClick={loadEarlier}>이전 메시지 더 보기</button></div>}
        {!messages.length && <div className="prototype-chat-welcome"><h2>작업 대화를 시작하세요</h2>
          <p>{inquiry ? '이 문의에 대해 추가로 확인할 내용을 입력하세요.' : '확인할 내용을 입력하세요.'}</p></div>}
        <div className="prototype-chat-messages" role="log" aria-label="작업 대화" aria-live="polite">
          {messages.slice(firstVisible).map(message => <article className={`prototype-chat-message role-${message.role}`} key={message.id}>
            <div className="prototype-message-head"><strong>{message.role === 'user' ? '이관리'
              : message.role === 'system' ? '시스템' : message.agent || chat.agent}</strong>
              {message.role === 'assistant' && <span>{message.account || chat.account}</span>}<time>{message.at}</time></div>
            {message.text && <PrototypeMarkdown text={message.text} />}
            {message.files?.length > 0 && <div className="prototype-file-chips">{message.files.map((file, index) =>
              <span key={`${file}-${index}`}>{file}</span>)}</div>}
          </article>)}
        </div>
      </div>
      <div className="prototype-chat-composer-area">
        <form className="prototype-chat-composer" onSubmit={event => { event.preventDefault(); run(draft) }}>
          {fileNames.length > 0 && <div className="prototype-file-chips">{fileNames.map((name, index) =>
            <span key={`${name}-${index}`}>{name} <button type="button" aria-label={`${name} 제거`}
              onClick={() => setFileNames(current => current.filter((_, position) => position !== index))}>×</button></span>)}</div>}
          <textarea rows="3" aria-label="메시지" value={draft} onChange={event => setDraft(event.target.value)} onPaste={paste}
            placeholder="메시지를 입력하세요" onKeyDown={event => {
              if (event.key === 'Enter' && !event.shiftKey) {
                event.preventDefault()
                event.currentTarget.form.requestSubmit()
              }
            }} />
          <div>
            <label className="prototype-file-button">파일 첨부<input type="file" multiple onChange={attach} /></label>
            <span>Enter 전송 · Shift+Enter 줄바꿈</span>
            {waiting && <span role="status">답변을 기다리는 중</span>}
            <button type="submit" className="primary" disabled={waiting || (!draft.trim() && !fileNames.length)}>전송</button>
          </div>
        </form>
      </div>
    </main>
    {contextOpen && inquiry && <aside className="prototype-chat-right">
      <div className="prototype-section-head"><h2>컨텍스트</h2>
        <button type="button" className="icon-button" aria-label="컨텍스트 닫기" onClick={() => setContextOpen(false)}>×</button></div>
      <section><h3>연결 정보</h3><dl><dt>고객사</dt><dd>{inquiry.customer}</dd><dt>프로젝트</dt><dd>{inquiry.project}</dd></dl></section>
      <section><h3>적용 지침</h3>
        {data.instructionDocs?.COMPANY_GLOBAL?.enabledYn && <p>회사 공통 지침</p>}
        {instructions.map(item => <p key={item.id}>{item.name}</p>)}
        {!data.instructionDocs?.COMPANY_GLOBAL?.enabledYn && !instructions.length && <p>적용된 지침이 없습니다.</p>}
      </section>
    </aside>}
  </div>
}
