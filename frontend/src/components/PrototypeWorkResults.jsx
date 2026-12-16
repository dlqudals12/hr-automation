import React from 'react'
import { mockDuration } from '../api/prototypeAiWorkflow.js'
import { taskStatusLabels } from '../interfaces/prototypeWorkflow.js'

const resultFields = result => [
  ['처리 결과 요약', result.summary],
  ['실제 수행 작업 목록', result.performed?.map(item => `${item.description} (${item.status})`).join('\n')],
  ['변경된 소스 파일', result.files?.join(', ')],
  ['변경된 DB 객체', result.dbObjects?.join(', ')],
  ['데이터 변경 내용', result.dataChanges?.join(', ')],
  ['테스트 데이터 생성 결과', result.testData?.join(', ')],
  ['검증 결과', result.verification],
  ['미처리 사항 및 실패 내용', result.unresolved]
]

/** 작업 차수 전체를 보여주고 각 차수의 실제 수행 결과를 펼쳐 확인한다. */
export default function PrototypeWorkResults({ executionRuns = [], workResults = {}, fallbackResult }) {
  if (!executionRuns.length && !fallbackResult) {
    return <p className="prototype-muted">수행된 작업이 없습니다. 예상 작업은 처리 결과에 포함하지 않습니다.</p>
  }

  const runs = executionRuns.slice().reverse()
  return <><div className="prototype-info-note">Mock 처리 결과 · 실제 소스·DB·데이터는 변경하지 않았습니다.</div>
    {runs.map((run, index) => {
      const result = workResults[run.id]
      return <details key={run.id} className="prototype-work-result" defaultOpen={index === 0}>
        <summary><strong>{run.workNo || executionRuns.length - index}차 작업</strong>
          <span className={`ped-task-status status-${run.status.toLowerCase()}`}>{taskStatusLabels[run.status] || run.status}</span>
          <span>분석 v{run.reportVersion} · {mockDuration(run.startedAt, run.completedAt)}</span></summary>
        {run.followUpQuestion && <div className="prototype-result-row"><strong>추가 질문</strong><span>{run.followUpQuestion}</span></div>}
        <h3>작업 목록</h3>
        <div className="prototype-table-wrap"><table><thead><tr><th>순서</th><th>작업 유형</th><th>작업 내용</th><th>상태</th><th>수행 시간</th><th>작업 결과</th></tr></thead><tbody>
          {run.tasks.map((task, taskIndex) => <tr key={task.taskId}><td>{taskIndex + 1}</td><td>{task.type}</td>
            <td className="prototype-table-title">{task.description}</td><td>{taskStatusLabels[task.status] || task.status}</td>
            <td>{mockDuration(task.startedAt, task.completedAt)}</td><td>{task.result || '-'}</td></tr>)}
        </tbody></table></div>
        {result ? <div className="prototype-work-result-body"><h3>차수별 처리 결과</h3>{resultFields(result).map(([label, value]) =>
          <div className="prototype-result-row" key={label}><strong>{label}</strong><span>{value || '없음'}</span></div>)}</div>
          : <p className="prototype-muted">{run.status === 'RUNNING' ? '현재 작업을 수행 중입니다.' : '저장된 처리 결과가 없습니다.'}</p>}
      </details>
    })}
    {!runs.length && fallbackResult && resultFields(fallbackResult).map(([label, value]) =>
      <div className="prototype-result-row" key={label}><strong>{label}</strong><span>{value || '없음'}</span></div>)}
  </>
}
