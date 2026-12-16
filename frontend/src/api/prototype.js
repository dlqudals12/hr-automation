import { prototypeInitialState } from '../interfaces/prototype.js'

const storageKey = 'hr-prototype-preview-v3'
const inquiryStatus = value => ['ANALYZING', 'ANALYZED', 'RESOLVING', 'VERIFYING', 'RESOLVED', 'ON_HOLD'].includes(value)
  ? 'IN_PROGRESS' : value
const inquiryHistory = history => (history || []).map(entry => ({ ...entry,
  previousStatus: entry.previousStatus ? inquiryStatus(entry.previousStatus) : null,
  inquiryStatus: inquiryStatus(entry.inquiryStatus) }))

/** 프로토타입 전용 저장소. 실제 API와 인증을 호출하지 않는다. */
export function loadPrototype() {
  try {
    const stored = JSON.parse(localStorage.getItem(storageKey))
    // 이전 프로토타입을 열었던 브라우저에도 새 예시 고객사명이 보이도록 갱신한다.
    const renamed = stored && typeof stored === 'object'
      ? JSON.parse(JSON.stringify(stored).replaceAll('한빛전자', 'OO전자')) : null
    const sampleCustomer = renamed?.catalog?.customers?.find(customer => customer.id === '201')
    if (sampleCustomer?.code === 'HB') sampleCustomer.code = 'OO'
    if (sampleCustomer?.externalId === 'ITSM-HB') sampleCustomer.externalId = 'ITSM-OO'
    if (!renamed) return prototypeInitialState
    const workResults = { ...prototypeInitialState.workResults, ...renamed.workResults }
    Object.entries(renamed.results || {}).forEach(([inquiryId, result]) => {
      const runs = renamed.executionRuns?.[inquiryId] || prototypeInitialState.executionRuns?.[inquiryId] || []
      const lastRun = runs.at(-1)
      if (lastRun && !renamed.workResults?.[inquiryId]?.[lastRun.id]) {
        workResults[inquiryId] = { ...workResults[inquiryId], [lastRun.id]: result }
      }
    })
    // 이전 브라우저 저장값에 없는 새 화면 항목만 기본 예시로 채운다.
    return { ...prototypeInitialState, ...renamed,
      inquiries: (renamed.inquiries || prototypeInitialState.inquiries).map(item => {
        const sample = prototypeInitialState.inquiries.find(value => value.id === item.id)
        const oldSampleCompletion = item.id === '1003' && (
          (item.inquiryStatus === 'COMPLETED' && item.repliedAt === '2026-12-08 12:05'
            && item.history?.some(entry => entry.action === '답변 완료' && entry.changedAt === '2026-12-08 12:05'))
          || (item.inquiryStatus === 'RESOLVED' && !item.repliedAt && item.statusChangedAt === '2026-12-08 12:02'
            && item.history?.some(entry => entry.action === '재실행 완료' && entry.changedAt === '2026-12-08 12:02')))
        if (oldSampleCompletion) return { ...item, categoryId: item.categoryId || sample?.categoryId,
          inquiryStatus: 'IN_PROGRESS', repliedAt: null, statusChangedAt: '2026-12-08 12:02',
          history: inquiryHistory(item.history.filter(entry => !(entry.action === '답변 완료' && entry.changedAt === '2026-12-08 12:05')))
            .map(entry => entry.action === '재실행 완료' && entry.changedAt === '2026-12-08 12:02'
              ? { ...entry, inquiryStatus: 'IN_PROGRESS' } : entry) }

        return { ...item, inquiryStatus: inquiryStatus(item.inquiryStatus), categoryId: item.categoryId || sample?.categoryId,
          repliedAt: item.repliedAt || item.history?.find(entry => entry.action === '답변 완료')?.changedAt || null,
          history: inquiryHistory(item.history) }
      }),
      reports: { ...prototypeInitialState.reports, ...renamed.reports },
      results: { ...prototypeInitialState.results, ...renamed.results },
      workResults,
      workDrafts: { ...prototypeInitialState.workDrafts, ...renamed.workDrafts },
      executionRuns: { ...prototypeInitialState.executionRuns, ...renamed.executionRuns },
      prompts: { ...prototypeInitialState.prompts, ...renamed.prompts },
      globalConditions: prototypeInitialState.globalConditions,
      inquiryConditions: Object.fromEntries((renamed.inquiries || prototypeInitialState.inquiries).map(item =>
        [item.id, { ...prototypeInitialState.globalConditions, ...renamed.inquiryConditions?.[item.id],
          instructions: renamed.inquiryConditions?.[item.id]?.instructions || '' }])),
      projectInstructions: renamed.projectInstructions || prototypeInitialState.projectInstructions,
      categories: renamed.categories || prototypeInitialState.categories }
  } catch {
    return prototypeInitialState
  }
}

export function savePrototype(data) { localStorage.setItem(storageKey, JSON.stringify(data)) }
export function resetPrototype() { localStorage.removeItem(storageKey) }
export const prototypeStorageKey = storageKey

/** 실제 AI 연결 대신 화면 흐름을 재현할 응답 조각을 반환한다. */
export function mockAiSteps(message, inquiry, mode = 'chat') {
  const subject = inquiry?.title || '독립 작업'
  return [
    { kind: 'tool', text: `컨텍스트 확인 · ${subject}` },
    { kind: 'tool', text: '연결된 프로젝트와 지침 확인 (시뮬레이션)' },
    { kind: 'text', text: `### 분석 초안\n${message} 요청을 확인했습니다. 실제 소스·DB·외부 시스템에는 접속하지 않았습니다.` },
    { kind: 'code', text: `# Mock 확인 항목\n- 확인된 사실과 추정 구분\n- 재현 조건 정리\n- 영향 범위 확인` },
    { kind: 'sql', text: `-- 예시 SQL · 실행하지 않음\nSELECT inquiryStatus FROM inquiry WHERE id = ?;` },
    ...(['resolution', 'custom'].includes(mode) ? [{ kind: 'diff', text: `--- a/src/example/Service.java\n+++ b/src/example/Service.java\n@@ 화면 예시: 실제 파일 변경 없음 @@\n- 이전 구현 예시\n+ 검토할 변경안 예시` }] : [])
  ]
}
