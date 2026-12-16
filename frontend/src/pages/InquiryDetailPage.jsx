import { useEffect, useState } from 'react'
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { useNavigate, useParams } from 'react-router'
import { inquiryApi } from '../api/inquiry.js'
import { WorkEmpty, WorkModal, WorkStatus, WorkTitle } from '../components/WorkUi.jsx'
import { conditionOptions, processorStatusLabels } from '../interfaces/inquiryApi.js'
import { useAuth } from '../state/AuthContext.jsx'

const tabs = ['문의 정보', '분석 결과', '작업 실행', '처리 결과', '처리 이력', '답변']
const formatTime = value => value ? value.replace('T', ' ').slice(0, 16) : '-'

/** 문의 상세 API를 탭별로 조회해 프로토타입과 같은 정보 구조에 표시한다. */
export default function InquiryDetailPage() {
  const { scope = 'all', inquiryId } = useParams()
  const { token, user } = useAuth()
  const navigate = useNavigate()
  const queryClient = useQueryClient()
  const [tab, setTab] = useState('문의 정보')
  const [processorId, setProcessorId] = useState('')
  const [modal, setModal] = useState('')
  const [reason, setReason] = useState('')
  const [form, setForm] = useState(null)
  const [reply, setReply] = useState('')
  const [executionDraft, setExecutionDraft] = useState(null)
  const [message, setMessage] = useState('')
  const detail = useQuery({ queryKey: ['inquiry', user?.id, inquiryId], queryFn: () => inquiryApi.detail(token, inquiryId) })
  const workNos = useQuery({ queryKey: ['processor-work-nos', user?.id, inquiryId], queryFn: () => inquiryApi.workNos(token, inquiryId) })
  const history = useQuery({ queryKey: ['inquiry-history', user?.id, inquiryId], queryFn: () => inquiryApi.history(token, inquiryId), enabled: tab === '처리 이력' })
  const analysis = useQuery({ queryKey: ['processor-analysis', user?.id, processorId], queryFn: () => inquiryApi.analysis(token, processorId), enabled: tab === '분석 결과' && Boolean(processorId) })
  const execution = useQuery({ queryKey: ['processor-execution', user?.id, processorId], queryFn: () => inquiryApi.execution(token, processorId), enabled: tab === '작업 실행' && Boolean(processorId) })
  const result = useQuery({ queryKey: ['processor-result', user?.id, processorId], queryFn: () => inquiryApi.result(token, processorId), enabled: tab === '처리 결과' && Boolean(processorId) })
  const projects = useQuery({ queryKey: ['projects', user?.id], queryFn: () => inquiryApi.projects(token) })
  const customers = useQuery({ queryKey: ['customers', user?.id], queryFn: () => inquiryApi.customers(token) })
  const categories = useQuery({ queryKey: ['inquiry-categories', user?.id], queryFn: () => inquiryApi.categories(token) })
  const users = useQuery({ queryKey: ['users', user?.id], queryFn: () => inquiryApi.users(token) })

  useEffect(() => { setTab('문의 정보'); setProcessorId(''); setModal('') }, [inquiryId])
  useEffect(() => {
    if (workNos.data?.length && !workNos.data.some(item => String(item.processorId) === String(processorId))) {
      setProcessorId(String(workNos.data[0].processorId))
    }
  }, [workNos.data, processorId])
  useEffect(() => { if (detail.data) setReply(detail.data.replyContent || '') }, [detail.data])
  useEffect(() => {
    if (execution.data) setExecutionDraft({ conditions: execution.data.conditions || [], content: execution.data.content || '' })
  }, [execution.data])

  function refresh() {
    queryClient.invalidateQueries({ queryKey: ['inquiry', user?.id, inquiryId] })
    queryClient.invalidateQueries({ queryKey: ['inquiry-history', user?.id, inquiryId] })
    queryClient.invalidateQueries({ queryKey: ['inquiries'] })
    queryClient.invalidateQueries({ queryKey: ['inquiry-dashboard'] })
  }
  const status = useMutation({ mutationFn: payload => inquiryApi.status(token, payload), onSuccess: () => { refresh(); setModal(''); setMessage('문의 상태를 변경했습니다.') } })
  const update = useMutation({ mutationFn: payload => inquiryApi.update(token, payload), onSuccess: () => { refresh(); setModal(''); setMessage('문의 정보를 저장했습니다.') } })
  const completeReply = useMutation({ mutationFn: payload => inquiryApi.reply(token, payload), onSuccess: () => { refresh(); setMessage('답변을 완료했습니다.') } })
  const saveExecution = useMutation({ mutationFn: payload => inquiryApi.saveExecution(token, payload), onSuccess: () => { queryClient.invalidateQueries({ queryKey: ['processor-execution', user?.id, processorId] }); setMessage('처리 조건을 저장했습니다.') } })
  const inquiry = detail.data
  const selectedWork = workNos.data?.find(item => String(item.processorId) === String(processorId))
  const project = (projects.data || []).find(item => String(item.id) === String(inquiry?.projectId))
  const customer = (customers.data || []).find(item => String(item.id) === String(project?.customerId))
  const category = (categories.data || []).find(item => String(item.id) === String(inquiry?.categoryId))
  const assignee = (users.data || []).find(item => String(item.id) === String(inquiry?.userId))
  const canEdit = inquiry?.inquiryStatus !== 'COMPLETED' && !workNos.data?.length
  const failure = detail.error || workNos.error || history.error || analysis.error || execution.error || result.error || status.error || update.error || completeReply.error || saveExecution.error
  const conditions = executionDraft?.conditions || []
  const tasks = execution.data?.tasks || []

  function saveEdit(event) {
    event.preventDefault()
    update.mutate({ inquiryId, categoryId: form.categoryId || null, userId: form.userId || null,
      title: form.title, content: form.content })
  }

  return <><WorkTitle section="HR 운영" parent="문의 관리" title={`문의 #${inquiryId}`} description={inquiry?.title || '문의 상세'}
    actions={<><button onClick={() => navigate(`/inquiries/${scope}`)}>목록</button>
      <button disabled={!canEdit} onClick={() => { setForm({ title: inquiry.title, content: inquiry.content,
        categoryId: inquiry.categoryId || '', userId: inquiry.userId || '' }); setModal('edit') }}>수정</button>
      <button disabled title="AI 작업 세션 API가 아직 없습니다.">AI 작업 세션 열기</button>
      <button disabled title="AI 분석 요청 API가 아직 없습니다.">문의 분석</button>
      {inquiry?.inquiryStatus === 'RECEIVED' && <><button disabled={status.isPending} onClick={() => status.mutate({ inquiryId, inquiryStatus: 'IN_PROGRESS' })}>접수</button>
        <button onClick={() => setModal('reject')}>반려</button></>}</>} />
    {failure && <p className="error" role="alert">{failure.message}</p>}
    {message && <div className="prototype-info-note" role="status">{message}</div>}
    {detail.isPending ? <WorkEmpty>문의 정보를 불러오는 중입니다.</WorkEmpty> : inquiry && <>
      <section className="prototype-detail-summary"><div><small>고객사 / 프로젝트</small><strong>{customer?.customerName || '-'} / {project?.projectName || inquiry.projectId}</strong></div>
        <div><small>담당자</small><strong>{assignee?.userName || '미지정'}</strong></div>
        <div><small>문의 상태</small><WorkStatus value={inquiry.inquiryStatus} /></div>
        <div><small>AI 실행 상태</small><strong>-</strong></div>
        <div><small>분석 상태</small><strong>{selectedWork ? processorStatusLabels[selectedWork.status] || selectedWork.status : '분석 전'}</strong></div>
        <div><small>카테고리</small><strong>{category?.categoryName || '미분류'}</strong></div>
        <div><small>접수 경로</small><strong>-</strong></div>
        <div><small>외부 문의 ID</small><strong>{inquiry.externalCommunityId || '없음'}</strong></div>
        <div><small>접수 일시</small><strong>{formatTime(inquiry.createdAt)}</strong></div>
        <div><small>답변 일시</small><strong>{formatTime(inquiry.repliedAt)}</strong></div></section>
      <div className="prototype-tabs" role="tablist">{tabs.map(name => <button key={name} role="tab"
        aria-selected={tab === name} className={tab === name ? 'active' : ''} onClick={() => { setTab(name); setMessage('') }}>{name}</button>)}</div>
      <section className="prototype-section prototype-detail-body">
        {['분석 결과', '작업 실행', '처리 결과', '답변'].includes(tab) && Boolean(workNos.data?.length) &&
          <div className="prototype-section-head"><h2>작업 차수</h2><select aria-label="작업 차수" value={processorId} onChange={event => setProcessorId(event.target.value)}>
            {workNos.data.map(work => <option value={work.processorId} key={work.processorId}>{work.workNo}차 · {processorStatusLabels[work.status] || work.status}</option>)}</select></div>}
        {tab === '문의 정보' && <><h2>문의 내용</h2><p className="prototype-document">{inquiry.content}</p>
          <div className="prototype-two-col"><div><h3>접수 정보</h3><dl><dt>문의 번호</dt><dd>{inquiry.id}</dd>
            <dt>고객사</dt><dd>{customer?.customerName || '-'}</dd><dt>프로젝트</dt><dd>{project?.projectName || inquiry.projectId}</dd><dt>담당자</dt><dd>{assignee?.userName || '미지정'}</dd>
            <dt>외부 문의 ID</dt><dd>{inquiry.externalCommunityId || '없음'}</dd></dl></div>
            <div><h3>첨부파일</h3><p className="prototype-muted">첨부파일 조회 API 연결 전입니다.</p></div></div></>}
        {tab === '분석 결과' && <><h2>분석 결과</h2>{!processorId ? <WorkEmpty>분석 차수가 없습니다.</WorkEmpty> : analysis.isPending ? <WorkEmpty>분석 상태를 불러오는 중입니다.</WorkEmpty>
          : <><div className="prototype-info-note">{analysis.data?.workNo}차 · {processorStatusLabels[analysis.data?.status] || analysis.data?.status}</div>
            <WorkEmpty>분석 보고서 본문 조회 API가 아직 없습니다.</WorkEmpty></>}</>}
        {tab === '작업 실행' && <><h2>작업 실행</h2>{!processorId ? <WorkEmpty>작업 차수가 없습니다.</WorkEmpty> : execution.isPending ? <WorkEmpty>작업 정보를 불러오는 중입니다.</WorkEmpty> : <>
          <div className="prototype-info-note">{selectedWork?.workNo}차 · {processorStatusLabels[execution.data?.status] || execution.data?.status}</div>
          <h3>처리 조건</h3><p className="prototype-muted">체크한 항목은 필요한 경우 수행할 수 있는 범위입니다.</p>
          <div className="prototype-condition-grid">{conditionOptions.map(([code, label]) => <label className="prototype-check" key={code}>
            <input type="checkbox" disabled={execution.data?.status !== 'READY'} checked={conditions.includes(code)}
              onChange={event => setExecutionDraft(current => ({ ...current, conditions: event.target.checked
                ? [...current.conditions, code] : current.conditions.filter(value => value !== code) }))} />{label}</label>)}</div>
          <div className="prototype-inline-actions"><button disabled={execution.data?.status !== 'READY'} onClick={() => setExecutionDraft(current => ({ ...current, conditions: conditionOptions.map(([code]) => code) }))}>전체 선택</button>
            <button disabled={execution.data?.status !== 'READY'} onClick={() => setExecutionDraft(current => ({ ...current, conditions: [] }))}>전체 해제</button>
            <button disabled={execution.data?.status !== 'READY'} onClick={() => setExecutionDraft(current => ({ ...current, conditions: conditionOptions.map(([code]) => code) }))}>기본값 복원</button></div>
          <h3>추가 작업 지시</h3><textarea className="prototype-full-textarea" rows="4" disabled={execution.data?.status !== 'READY'} value={executionDraft?.content || ''}
            onChange={event => setExecutionDraft(current => ({ ...current, content: event.target.value }))} />
          <h3>예상 작업 목록</h3>{tasks.length ? <div className="prototype-table-wrap"><table><thead><tr><th>순서</th><th>작업 내용</th><th>선택</th><th>상태</th></tr></thead>
            <tbody>{tasks.map(task => <tr key={task.taskId}><td>{task.sortOrder}</td><td>{task.content}</td><td>{task.selectedYn ? '선택' : '제외'}</td>
              <td>{task.status}</td></tr>)}</tbody></table></div> : <WorkEmpty>예상 작업이 없습니다.</WorkEmpty>}
          <div className="prototype-execution-footer"><span>선택된 작업 {tasks.filter(task => task.selectedYn).length}건</span><div>
            <button disabled={execution.data?.status !== 'READY' || saveExecution.isPending} onClick={() => saveExecution.mutate({ processorId, ...executionDraft })}>조건 저장</button>
            <button className="primary" disabled title="AI 문제 해결 실행 API가 아직 없습니다.">문제 해결 실행</button></div></div></>}</>}
        {tab === '처리 결과' && <><h2>처리 결과</h2>{!processorId ? <WorkEmpty>작업 차수가 없습니다.</WorkEmpty> : result.isPending ? <WorkEmpty>처리 결과를 불러오는 중입니다.</WorkEmpty> : <>
          <div className="prototype-info-note">{selectedWork?.workNo}차 · <WorkStatus type="processor" value={result.data?.status} /> · {formatTime(result.data?.completedAt)}</div>
          <p className="prototype-document">{result.data?.resultContent || '실제 수행 결과가 아직 없습니다.'}</p></>}</>}
        {tab === '처리 이력' && <><h2>처리 이력</h2>{history.isPending ? <WorkEmpty>이력을 불러오는 중입니다.</WorkEmpty>
          : history.data?.content?.length ? <div className="prototype-timeline">{history.data.content.map(item => <div key={item.id}>
            <time>{formatTime(item.createdAt)}</time><span className="prototype-timeline-dot" />
            <p><strong>{item.historyType}</strong><br />{item.description} · {item.createdBy}</p></div>)}</div>
            : <WorkEmpty>처리 이력이 없습니다.</WorkEmpty>}</>}
        {tab === '답변' && <><h2>답변</h2><textarea className="prototype-full-textarea" rows="8" disabled={inquiry.inquiryStatus === 'COMPLETED'} value={reply}
          onChange={event => setReply(event.target.value)} placeholder="고객사에 전달할 답변을 작성하세요." />
          <div className="prototype-inline-actions"><button className="primary" disabled={inquiry.inquiryStatus !== 'IN_PROGRESS' || selectedWork?.status !== 'COMPLETED' || !reply.trim() || completeReply.isPending}
            onClick={() => completeReply.mutate({ inquiryId, replyContent: reply.trim() })}>답변 완료</button></div></>}
      </section></>}
    {modal === 'reject' && <WorkModal title="문의 반려" onClose={() => setModal('')}
      footer={<><button onClick={() => setModal('')}>취소</button><button className="primary" disabled={!reason.trim() || status.isPending}
        onClick={() => status.mutate({ inquiryId, inquiryStatus: 'REJECTED', reason: reason.trim() })}>반려</button></>}>
      <label className="prototype-field">반려 사유 *<textarea rows="4" required value={reason} onChange={event => setReason(event.target.value)} /></label></WorkModal>}
    {modal === 'edit' && <WorkModal title="문의 수정" onClose={() => setModal('')}
      footer={<><button onClick={() => setModal('')}>취소</button><button className="primary" form="inquiry-edit-form" type="submit" disabled={update.isPending}>저장</button></>}>
      <form id="inquiry-edit-form" className="prototype-form-grid" onSubmit={saveEdit}>
        <label className="span-two">문의 제목<input required value={form.title} onChange={event => setForm(current => ({ ...current, title: event.target.value }))} /></label>
        <label>담당자<select value={form.userId} onChange={event => setForm(current => ({ ...current, userId: event.target.value }))}>
          <option value="">미지정</option>{(users.data || []).map(item => <option key={item.id} value={item.id}>{item.userName}</option>)}</select></label>
        <label>카테고리<select value={form.categoryId} onChange={event => setForm(current => ({ ...current, categoryId: event.target.value }))}>
          <option value="">미분류</option>{(categories.data || []).map(item => <option key={item.id} value={item.id}>{item.categoryName}</option>)}</select></label>
        <label className="span-two">문의 내용<textarea rows="6" required value={form.content}
          onChange={event => setForm(current => ({ ...current, content: event.target.value }))} /></label></form></WorkModal>}
  </>
}
