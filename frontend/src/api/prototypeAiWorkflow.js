import { initialReports } from '../interfaces/prototypeWorkflow.js'

const timestamp = () => new Date().toLocaleString('sv-SE').slice(0, 16)

/** 선택된 작업의 Mock 실행 기록을 만든다. */
const conditionByType = { '소스 수정': 'source', 'DB Routine 수정': 'routine', 'DB Schema 수정': 'schema',
  '데이터 수정': 'data', '로그 확인': 'logs', '테스트 데이터 생성': 'testData', '검증 수행': 'verify' }

export function mockAllowedTasks(report, selectedIds, conditions) {
  return (report?.tasks || []).filter(item => selectedIds.includes(item.taskId)
    && (!conditionByType[item.type] || conditions[conditionByType[item.type]]))
}

export function createMockExecution(report, selectedIds, conditions, simulateFailure = false,
  id = `mock-run-${Date.now()}`, workNo = 1, followUpQuestion = '') {
  return { id, workNo, reportVersion: report.version, status: 'RUNNING',
    startedAt: new Date().toISOString(), completedAt: null, simulateFailure,
    conditions: { ...conditions }, followUpQuestion,
    tasks: report.tasks.filter(item => selectedIds.includes(item.taskId)).map(item => ({
      ...item, status: mockAllowedTasks(report, [item.taskId], conditions).length ? 'PENDING' : 'SKIPPED',
      startedAt: null, completedAt: null,
      result: mockAllowedTasks(report, [item.taskId], conditions).length ? '' : '처리 조건에서 허용하지 않음'
    })) }
}

/** Mock 실행의 시작·종료 시각으로 경과 시간을 표시한다. */
export function mockDuration(startedAt, completedAt) {
  if (!startedAt) return '-'
  const seconds = Math.max(0, Math.floor((new Date(completedAt || Date.now()) - new Date(startedAt)) / 1000))
  return `${Math.floor(seconds / 60)}분 ${String(seconds % 60).padStart(2, '0')}초`
}

/** 기존 대화를 반영해 동일한 양식의 Mock 분석 버전을 만든다. */
export function mockAnalysis(inquiry, previous, messages = [], followUpQuestion = '') {
  const version = (previous?.version || 0) + 1
  const base = previous || initialReports[inquiry.id]?.[0]
  const note = followUpQuestion || messages.filter(item => item.role === 'user').slice(-2).map(item => item.text).join(' / ')
  const report = base || {
    summary: inquiry.title, interpretation: inquiry.content,
    cause: '확인된 원인 없음. Mock 환경에서는 실제 소스·DB·로그를 조회하지 않았습니다.',
    evidence: '문의 제목과 내용만 확인했습니다. 실제 도구 조회 근거는 없습니다.',
    objects: '실제 연결 전이라 특정 소스와 DB 객체를 확인할 수 없습니다.',
    impact: '영향 범위 확인 전입니다.',
    tasks: [{ taskId: `mock-${inquiry.id}-t1`, type: '검증 수행', description: '문의 재현 조건과 처리 방향 검증' }],
    questions: '고객사의 재현 시각과 영향 사용자를 확인해야 합니다.'
  }
  return { ...base, version, analyzedAt: timestamp(),
    status: inquiry.id === '1002' ? 'NEED_MORE_INFORMATION' : base?.status || 'SUSPECTED',
    cause: note ? `${base.cause}\n추가 대화 반영: ${note}` : base.cause,
    evidence: note ? `${base.evidence}\n담당자 추가 설명: ${note}` : base.evidence,
    impact: note ? `${base.impact}\n추가 대화에 따른 확인 범위 갱신.` : base.impact,
    tasks: [...base.tasks.map(item => ({ ...item })), ...(followUpQuestion ? [{
      taskId: `mock-${inquiry.id}-v${version}-follow-up`, type: '검증 수행',
      description: `추가 질문에 따른 확인: ${followUpQuestion}`
    }] : [])] }
}

/** 선택한 작업만 Mock 결과에 기록하고 수행하지 않은 작업은 제외한다. */
export function mockResolution(report, selectedIds, conditions, instructions) {
  const selected = (report?.tasks || []).filter(item => selectedIds.includes(item.taskId))
  const allowed = selected.filter(item => !conditionByType[item.type] || conditions[conditionByType[item.type]])
  const skipped = selected.filter(item => conditionByType[item.type] && !conditions[conditionByType[item.type]])
  const performed = allowed
    .map(item => ({ taskId: item.taskId, description: item.description, status: 'COMPLETED' }))
  return { status: 'COMPLETED', completedAt: timestamp(),
    summary: `선택한 작업 중 허용 범위에 있는 ${performed.length}건을 Mock 처리했습니다. 실제 파일·DB·운영 시스템은 변경하지 않았습니다.`,
    performed, files: [], dbObjects: [], dataChanges: [], testData: [],
    verification: conditions.verify ? 'Mock 검증 결과: 예시 처리 완료' : '검증 수행 조건을 허용하지 않음',
    unresolved: [...report.tasks.filter(item => !selectedIds.includes(item.taskId)).map(item => `선택 제외: ${item.description}`),
      ...skipped.map(item => `처리 조건에서 허용하지 않음: ${item.description}`)].join(', ') || '없음',
    instructions: instructions || '' }
}
