import { useEffect, useLayoutEffect, useRef, useState } from 'react'
import { useInfiniteQuery, useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { agentSessionApi } from '../api/agentSession.js'
import { fileDownloadUrl } from '../api/file.js'
import { sseEventType } from '../interfaces/sse.js'
import { useAuth } from '../state/AuthContext.jsx'
import AnalysisMarkdown from './AnalysisMarkdown.jsx'

const formatTime = time => time?.replace('T', ' ').slice(0, 16)
const formatExecutionTime = time => time?.replace('T', ' ').slice(0, 19)

export default function AgentSessionDialog({ inquiryId, inquiry, customer, project, onClose, canReanalyze, onReanalyze }) {
  const { user } = useAuth()
  const queryClient = useQueryClient()
  const dialogRef = useRef(null)
  const streamRef = useRef(null)
  const prependRef = useRef(null)
  const followLatest = useRef(true)
  const finishedExecutions = useRef(new Set())
  const [contextOpen, setContextOpen] = useState(true)
  const [draft, setDraft] = useState('')
  const [files, setFiles] = useState([])
  const [live, setLive] = useState([])
  const [error, setError] = useState('')
  const [pendingExecutionId, setPendingExecutionId] = useState(null)
  const sessionKey = ['agent-work-session', user?.id, inquiryId]
  const messagesKey = ['agent-work-messages', user?.id, inquiryId]
  const session = useQuery({ queryKey: sessionKey, queryFn: () => agentSessionApi.session(inquiryId),
    refetchInterval: pendingExecutionId ? 5000 : false })
  const history = useInfiniteQuery({
    queryKey: messagesKey,
    queryFn: ({ pageParam }) => agentSessionApi.messages(inquiryId, pageParam),
    initialPageParam: undefined,
    getNextPageParam: last => last.hasMore ? last.nextBeforeMessageId : undefined
  })
  const send = useMutation({
    mutationFn: () => agentSessionApi.send(inquiryId, draft.trim(), files),
    onSuccess: question => {
      setLive(current => [...current, question])
      setDraft('')
      setFiles([])
      if (!finishedExecutions.current.has(question.executionId)) {
        setPendingExecutionId(question.executionId)
        queryClient.setQueryData(sessionKey, current => ({ ...current, canSend: false }))
      }
      queryClient.invalidateQueries({ queryKey: sessionKey })
    },
    onError: failure => setError(failure.message)
  })
  const saved = (history.data?.pages || []).toReversed().flatMap(page => page.messages)
  const messages = [...new Map([...live, ...saved].map(message => [message.messageId, message])).values()]
    .sort((first, second) => first.createdAt.localeCompare(second.createdAt)
      || first.messageId.length - second.messageId.length || first.messageId.localeCompare(second.messageId))

  useEffect(() => {
    const dialog = dialogRef.current
    dialog.showModal()
    return () => dialog.close()
  }, [])

  useLayoutEffect(() => {
    const stream = streamRef.current
    if (prependRef.current && !history.isFetchingNextPage) {
      const { height, top } = prependRef.current
      prependRef.current = null
      stream.scrollTop = top + stream.scrollHeight - height
    } else if (followLatest.current && !prependRef.current) {
      stream.scrollTop = stream.scrollHeight
    }
  }, [messages.length, history.isFetchingNextPage, pendingExecutionId])

  useEffect(() => {
    if (!pendingExecutionId || !session.data?.canSend) return
    setPendingExecutionId(null)
    queryClient.invalidateQueries({ queryKey: messagesKey })
  }, [pendingExecutionId, session.data?.canSend, inquiryId, queryClient, user?.id])

  useEffect(() => {
    let active = true
    async function onEvent(event) {
      const { type, contents } = event.detail
      if (contents?.inquiryId !== inquiryId ||
        ![sseEventType.AGENT_CHAT_EXECUTION_FINISHED, sseEventType.INQUIRY_REANALYSIS_FINISHED,
          sseEventType.INQUIRY_ANALYSIS_COMPLETED].includes(type)) return
      if (type !== sseEventType.AGENT_CHAT_EXECUTION_FINISHED) {
        queryClient.invalidateQueries({ queryKey: messagesKey })
        queryClient.invalidateQueries({ queryKey: sessionKey })
        return
      }
      if (session.data?.sessionId && contents.sessionId !== session.data.sessionId) return
      finishedExecutions.current.add(contents.executionId)
      setPendingExecutionId(current => current === contents.executionId ? null : current)
      if (contents.status === 'FAILED') setError('AI 답변을 완료하지 못했습니다. 다시 전송해 주세요.')
      if (contents.answerMessageId) {
        try {
          const answer = await agentSessionApi.message(contents.answerMessageId)
          if (active) setLive(current => [...current, answer])
        } catch (failure) {
          if (active) setError(failure.message)
          queryClient.invalidateQueries({ queryKey: messagesKey })
        }
      }
      queryClient.invalidateQueries({ queryKey: sessionKey })
    }
    window.addEventListener('hr:sse', onEvent)
    return () => { active = false; window.removeEventListener('hr:sse', onEvent) }
  }, [inquiryId, queryClient, session.data?.sessionId, user?.id])

  function loadEarlier() {
    if (!history.hasNextPage || history.isFetchingNextPage || prependRef.current) return
    const stream = streamRef.current
    followLatest.current = false
    prependRef.current = { height: stream.scrollHeight, top: stream.scrollTop }
    history.fetchNextPage()
  }

  function submit(event) {
    event.preventDefault()
    if (!session.data?.canSend || send.isPending || pendingExecutionId || (!draft.trim() && !files.length)) return
    setError('')
    followLatest.current = true
    send.mutate()
  }

  return <dialog ref={dialogRef} className="prototype-modal catalog-dialog agent-session-dialog"
    aria-label="AI 작업 세션" onCancel={event => { event.preventDefault(); onClose() }}
    onClick={event => { if (event.currentTarget === event.target) onClose() }}>
    <header><h2>AI 작업 세션 · 문의 #{inquiryId}</h2><div className="prototype-inline-actions">
      <button type="button" disabled={!canReanalyze || !session.data?.canSend || send.isPending || Boolean(pendingExecutionId)}
        onClick={onReanalyze}>재분석</button>
      <button type="button" aria-expanded={contextOpen} onClick={() => setContextOpen(value => !value)}>컨텍스트</button>
      <button type="button" className="icon-button" aria-label="AI 작업 세션 닫기" onClick={onClose}>×</button>
    </div></header>
    <div className={`agent-session-layout${contextOpen ? ' context-open' : ''}`}>
      <div className="agent-session-main">
        <div className="prototype-chat-meta"><h1>{inquiry.title}</h1>
          <p>{session.data?.agentType || '-'} · {session.data?.accountName || '사용 가능한 실행 계정 없음'}</p>
          <div className="prototype-chat-usage">
            <span>기본 사용량 <strong>{session.data?.primaryUsedPercent == null ? '-' : `${session.data.primaryUsedPercent}%`}</strong>
              {session.data?.primaryResetAt && <> · 초기화 {formatTime(session.data.primaryResetAt)}</>}</span>
            {session.data?.secondaryUsedPercent != null && <span>추가 사용량 <strong>{session.data.secondaryUsedPercent}%</strong>
              {session.data.secondaryResetAt && <> · 초기화 {formatTime(session.data.secondaryResetAt)}</>}</span>}
          </div>
        </div>
        <div className="agent-session-stream" ref={streamRef} onScroll={event => {
          const area = event.currentTarget
          followLatest.current = area.scrollHeight - area.scrollTop - area.clientHeight < 48
          if (area.scrollTop === 0 && !followLatest.current) loadEarlier()
        }}>
          {history.hasNextPage && <div className="prototype-chat-earlier"><button type="button" disabled={history.isFetchingNextPage}
            onClick={loadEarlier}>이전 메시지 더 보기</button></div>}
          {history.isPending && <p>메시지를 불러오는 중입니다.</p>}
          {(history.isError || session.isError || error) && <p className="error" role="alert">
            {error || history.error?.message || session.error?.message}</p>}
          {history.isSuccess && !messages.length && <div className="prototype-chat-welcome">
            <h2>작업 대화를 시작하세요</h2><p>이 문의에 대해 추가로 확인할 내용을 입력하세요.</p></div>}
          <div className="prototype-chat-messages" role="log" aria-label="AI 작업 대화">
            {messages.map(message => <article key={message.messageId} className={`prototype-chat-message role-${message.role.toLowerCase()}`}>
              <div className="prototype-message-head"><strong>{message.role === 'USER' ? message.requester : session.data?.agentType || 'AI'}</strong>
                {message.role !== 'USER' && message.accountName && <span>{message.accountName}</span>}<time>{formatTime(message.createdAt)}</time></div>
              {(message.role === 'ASSISTANT' || message.status === 'FAILED') &&
                (message.startedAt || message.completedAt) && <div className="agent-message-timing">
                {message.startedAt && <span>시작 <time dateTime={message.startedAt}>{formatExecutionTime(message.startedAt)}</time></span>}
                {message.completedAt && <span>종료 <time dateTime={message.completedAt}>{formatExecutionTime(message.completedAt)}</time></span>}
                {message.durationSeconds != null && <span>소요 <strong>{message.durationSeconds}초</strong></span>}
              </div>}
              {message.content && <AnalysisMarkdown text={message.content} />}
              {message.role === 'USER' && message.status === 'FAILED' && <p role="status">답변을 완료하지 못했습니다.</p>}
              {message.files?.length > 0 && <div className="prototype-file-chips">{message.files.map(file =>
                <a key={file.fileId} href={fileDownloadUrl(file.fileId)} download>{file.name}</a>)}</div>}
            </article>)}
            {pendingExecutionId && <p className="prototype-chat-message prototype-muted" role="status">AI 답변 대기 중…</p>}
          </div>
        </div>
        <form className="prototype-chat-composer" onSubmit={submit}>
          {files.length > 0 && <div className="prototype-file-chips">{files.map((file, index) => <span key={`${file.name}-${index}`}>
            {file.name} <button type="button" aria-label={`${file.name} 제거`} onClick={() => setFiles(current =>
              current.filter((_, position) => position !== index))}>×</button></span>)}</div>}
          <textarea rows="3" aria-label="메시지" placeholder="메시지를 입력하세요" maxLength={65535}
            value={draft} onChange={event => setDraft(event.target.value)} onKeyDown={event => {
              if (event.key === 'Enter' && !event.shiftKey) {
                event.preventDefault()
                event.currentTarget.form.requestSubmit()
              }
            }} />
          <div><label className="prototype-file-button">파일 첨부<input type="file" multiple onChange={event => {
            const selected = Array.from(event.target.files)
            setFiles(current => [...current, ...selected])
            event.target.value = ''
          }} /></label><span>Enter 전송 · Shift+Enter 줄바꿈</span>
            <button type="submit" className="primary" disabled={!session.data?.canSend || send.isPending || Boolean(pendingExecutionId) || (!draft.trim() && !files.length)}>
              {send.isPending ? '전송 중' : '전송'}
            </button></div>
        </form>
      </div>
      {contextOpen && <aside className="agent-session-context"><h3>컨텍스트</h3>
        <dl><dt>고객사</dt><dd>{customer?.customerName || '-'}</dd><dt>프로젝트</dt><dd>{project?.projectName || '-'}</dd></dl>
      </aside>}
    </div>
  </dialog>
}
