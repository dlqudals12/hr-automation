import React from 'react'
import { conditionOptions, defaultConditions, taskStatusLabels } from '../interfaces/prototypeWorkflow.js'
import { mockDuration } from '../api/prototypeAiWorkflow.js'

const formatTime = value => value ? new Date(value).toLocaleString('ko-KR') : '-'

/** 분석이 끝난 문의의 작업 선택과 Mock 실행 상태를 한 화면에 보여준다. */
export default function PrototypeExecutionDashboard({ inquiry, latest, reports, executionRuns, conditions, globalConditions, setConditions,
  selectedTasks, setSelectedTasks, busy, locked, workDraft, canCreateWork, createNewWork,
  canExecute, saveConditions, launchExecution, showResult, showHistory, showAnalysis,
  selectedWorkRunId, setSelectedWorkRunId }) {
  const latestRun = executionRuns.at(-1)
  const selectedRun = executionRuns.find(run => run.id === selectedWorkRunId)
  const viewingPrevious = Boolean(selectedRun && (workDraft || selectedRun.id !== latestRun?.id))
  const execution = selectedRun || (!workDraft ? latestRun : null)
  const stage = selectedRun ? selectedRun.status : workDraft ? 'READY' : execution?.status || 'READY'
  const report = reports.find(item => item.version === execution?.reportVersion) || latest
  const shownConditions = viewingPrevious ? execution?.conditions || conditions : conditions
  const shownTaskIds = viewingPrevious ? execution?.tasks.map(item => item.taskId) || [] : selectedTasks
  const viewLocked = locked || viewingPrevious
  const tasks = execution?.tasks || []
  const completed = tasks.filter(item => item.status === 'COMPLETED').length
  const failed = tasks.filter(item => item.status === 'FAILED').length
  const running = tasks.filter(item => item.status === 'RUNNING').length
  const finished = tasks.filter(item => ['COMPLETED', 'FAILED', 'SKIPPED'].includes(item.status)).length
  const progress = tasks.length ? Math.round(finished / tasks.length * 100) : 0
  const stageLabel = { READY: '작업 준비', RUNNING: '작업 진행 중', COMPLETED: '작업 완료', FAILED: '작업 실패' }[stage]

  return <div className="prototype-execution-dashboard">
    <div className="ped-heading"><div><h2>작업 실행</h2><span className={`ped-stage ped-${stage.toLowerCase()}`}>{stageLabel}</span>
      <button className="ped-analysis-link" onClick={() => showAnalysis(report.version)}>분석 v{report.version} 보고서 보기 →</button></div>
      <div className="ped-work-picker"><label>작업 차수<select value={selectedWorkRunId || (workDraft ? 'draft' : latestRun?.id || 'initial')}
        onChange={event => setSelectedWorkRunId(['draft', 'initial'].includes(event.target.value) ? '' : event.target.value)}>
        {workDraft && <option value="draft">{workDraft.workNo}차 · 새 작업 준비</option>}
        {executionRuns.slice().reverse().map((run, index) => <option key={run.id} value={run.id}>
          {run.workNo || executionRuns.length - index}차 · {taskStatusLabels[run.status] || run.status}</option>)}
        {!workDraft && !executionRuns.length && <option value="initial">1차 · 분석 완료</option>}
      </select></label><button onClick={() => window.location.reload()}>새로고침</button></div></div>
    <div className="ped-grid"><div className="ped-main">
      <section className="ped-card"><div className="ped-card-title"><h3>작업 실행</h3><span>문의 #{inquiry.id}</span></div>
        {stage === 'READY' && <div className="ped-alert running"><strong>새 작업 {workDraft.workNo}차를 준비 중입니다.</strong><span>처리 조건과 작업 선택을 확인한 뒤 실행할 수 있습니다. 이전 작업 결과는 유지됩니다.</span></div>}
        {viewingPrevious && <div className="prototype-info-note">이전 작업 {execution.workNo || executionRuns.indexOf(execution) + 1}차를 조회 중입니다. 조건과 작업 선택은 변경할 수 없습니다.</div>}
        {stage === 'RUNNING' && <div className="ped-alert running"><strong>작업이 진행 중입니다.</strong><span>처리 조건, 추가 작업 지시, 작업 선택은 완료될 때까지 변경할 수 없습니다.</span></div>}
        {stage === 'COMPLETED' && <div className="ped-alert completed"><strong>작업이 완료되었습니다.</strong><span>처리 결과를 확인하고, 답변 전이라면 새 작업을 생성할 수 있습니다.</span></div>}
        {stage === 'FAILED' && <div className="ped-alert failed"><strong>일부 작업이 실패했습니다.</strong><span>실패 원인을 확인하고, 답변 전이라면 새 작업을 생성할 수 있습니다.</span></div>}
        <div className="ped-config"><div><h4>처리 조건</h4><p>필요한 경우 수행할 수 있는 작업 범위입니다.</p>
          <div className="ped-condition-list">{conditionOptions.map(([key, label]) => <label key={key} className="prototype-check">
            <input type="checkbox" disabled={viewLocked} checked={Boolean(shownConditions[key])}
              onChange={event => setConditions(current => ({ ...current, [key]: event.target.checked }))} />{label}</label>)}</div>
          <div className="ped-compact-actions"><button disabled={viewLocked} onClick={() => setConditions(current => ({ ...current,
            ...Object.fromEntries(conditionOptions.map(([key]) => [key, true])) }))}>전체 선택</button>
            <button disabled={viewLocked} onClick={() => setConditions(current => ({ ...current,
              ...Object.fromEntries(conditionOptions.map(([key]) => [key, false])) }))}>전체 해제</button>
            <button disabled={viewLocked} onClick={() => setConditions(current => ({ ...current, ...defaultConditions, ...globalConditions }))}>기본값 복원</button></div></div>
          <div><h4>추가 작업 지시</h4><p>담당자가 확인할 작업 범위와 기준을 적습니다.</p>
            <textarea rows="7" value={shownConditions.instructions || ''} disabled={viewLocked}
              placeholder="추가 작업 지시가 있으면 입력하세요."
              onChange={event => setConditions(current => ({ ...current, instructions: event.target.value }))} />
            <small>{(shownConditions.instructions || '').length}자</small></div></div>
        {(workDraft?.followUpQuestion || execution?.followUpQuestion) && <div className="ped-follow-up"><strong>추가 질문</strong><p>{viewingPrevious ? execution?.followUpQuestion : workDraft?.followUpQuestion || execution?.followUpQuestion}</p></div>}
        <div className="ped-task-head"><h4>예상 작업 목록 <small>총 {report.tasks.length}건</small></h4><span>분석 v{report.version} 기준</span></div>
        <div className="prototype-table-wrap"><table className="ped-task-table"><thead><tr>
          <th>순서</th><th>작업 유형</th><th>작업 내용</th><th>선택</th><th>상태</th><th>수행 시간</th></tr></thead><tbody>
          {report.tasks.map((item, index) => {
            const task = execution?.tasks.find(value => value.taskId === item.taskId)
            return <tr key={item.taskId} className={task?.status === 'FAILED' ? 'ped-failed-row' : ''}>
              <td>{index + 1}</td><td><span className="ped-task-type">{item.type}</span></td><td className="ped-task-content">{item.description}</td>
              <td><input type="checkbox" aria-label={`${item.description} 선택`} disabled={viewLocked}
                checked={shownTaskIds.includes(item.taskId)} onChange={() => setSelectedTasks(current => current.includes(item.taskId)
                  ? current.filter(value => value !== item.taskId) : [...current, item.taskId])} /></td>
              <td><span className={`ped-task-status status-${(task?.status || 'PENDING').toLowerCase()}`}>
                {task ? taskStatusLabels[task.status] : '미실행'}</span></td>
              <td>{mockDuration(task?.startedAt, task?.completedAt)}</td></tr>
          })}</tbody></table></div>
        <div className="ped-task-actions"><span>선택된 작업 {shownTaskIds.length} / {report.tasks.length}건</span>
          <div><button disabled={viewLocked} onClick={() => setSelectedTasks(report.tasks.map(item => item.taskId))}>전체 선택</button>
            <button disabled={viewLocked} onClick={() => setSelectedTasks([])}>전체 해제</button></div></div>
        {execution && <div className="ped-progress"><div><strong>진행 현황</strong><span>{progress}% · 완료 {completed}건 / 실패 {failed}건 / 진행 {running}건</span></div>
          <progress max="100" value={progress} aria-label="선택 작업 진행률" /><small>실행 시작 {formatTime(execution.startedAt)} · 전체 수행 시간 {mockDuration(execution.startedAt, execution.completedAt)}</small></div>}
        <div className="prototype-execution-footer"><span>선택된 작업 {shownTaskIds.length}건</span><div>
          <button disabled={viewLocked} onClick={saveConditions}>조건 저장</button>
          {canCreateWork ? <button className="primary" onClick={createNewWork}>다음 차수 생성</button>
            : <button className="primary" disabled={!canExecute || viewingPrevious} onClick={launchExecution}>문제 해결 실행</button>}</div></div>
        {(!canExecute || viewingPrevious) && <p className="prototype-muted">{viewingPrevious ? '이전 작업은 조회만 가능합니다.' : busy ? '작업 진행 중에는 중복 실행할 수 없습니다.'
          : inquiry.inquiryStatus === 'COMPLETED' ? '답변 완료 후에는 새 작업을 만들 수 없습니다.'
            : canCreateWork ? '새 작업을 생성한 뒤 실행할 수 있습니다.' : '실행할 작업을 선택하세요.'}</p>}
      </section>
    </div><aside className="ped-side">
      {stage === 'READY' ? <section className="ped-card"><h3>AI 분석 요약</h3><p className="ped-summary-text">{report.summary}</p>
        <h4>분석 결과 핵심</h4><p>{report.cause}</p><h4>권장 작업</h4><ol>{report.tasks.map(item => <li key={item.taskId}>{item.description}</li>)}</ol></section>
        : <><section className="ped-card"><h3>작업 목록 요약</h3><div className="ped-counts"><div><span>완료</span><strong>{completed}건</strong></div>
          <div><span>진행 중</span><strong>{running}건</strong></div><div><span>실패</span><strong>{failed}건</strong></div>
          <div><span>대기·제외</span><strong>{Math.max(0, tasks.length - completed - running - failed)}건</strong></div></div>
          <div className="ped-side-progress"><span>전체 진행률</span><strong>{progress}%</strong><progress max="100" value={progress} /></div>
          <p>전체 수행 시간 <strong>{mockDuration(execution.startedAt, execution.completedAt)}</strong></p></section>
          <section className="ped-card"><h3>처리 조건 요약</h3><p>{conditionOptions.filter(([key]) => shownConditions[key]).map(([, label]) => label).join(', ') || '허용된 작업 없음'}</p>
            <h4>추가 작업 지시</h4><p>{shownConditions.instructions || '없음'}</p></section>
          {stage === 'FAILED' && <section className="ped-card ped-failure-card"><h3>실패한 작업</h3>{tasks.filter(task => task.status === 'FAILED').map(task =>
            <p key={task.taskId}><strong>{task.description}</strong><br />{task.result}</p>)}</section>}
          {['COMPLETED', 'FAILED'].includes(stage) && <section className="ped-card"><h3>관련 이동</h3>
            <button onClick={showResult}>처리 결과 보기 →</button><button onClick={showHistory}>처리 이력 보기 →</button></section>}</>}
    </aside></div>
  </div>
}
