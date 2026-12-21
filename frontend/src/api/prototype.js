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
      accounts: (renamed.accounts || prototypeInitialState.accounts).map(account => ({
        ...prototypeInitialState.accounts.find(sample => sample.id === account.id), ...account
      })),
      chats: Object.fromEntries(Object.entries(renamed.chats || {}).map(([id, chat]) => [id,
        ['RUNNING', 'STOPPING'].includes(chat.status)
          ? { ...chat, status: 'FAILED', activeMode: null, messages: [...(chat.messages || []),
            { id: `interrupted-${Date.now()}-${id}`, role: 'system', kind: 'text',
              at: new Date().toLocaleTimeString('ko-KR'), text: '이전 요청이 중단되었습니다. 다시 전송해 주세요.' }] }
          : chat])),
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

/** 대화 화면에 표시할 최종 Mock 답변을 만든다. */
export function mockChatReply(inquiry, report, files) {
  const attachmentNote = files.length ? `\n\n첨부파일 ${files.length}건은 이 메시지에서 확인할 수 있어요.` : ''
  if (report) {
    return `현재 분석 요약은 다음과 같아요.\n\n${report.summary}\n\n어느 부분을 더 확인할까요?${attachmentNote}`
  }
  if (inquiry) {
    return `**${inquiry.title}** 문의에 추가 설명을 남겼어요. 문제가 발생한 시각과 화면을 알려주시면 확인 범위를 좁힐 수 있어요.${attachmentNote}`
  }
  return `요청을 확인했어요. 확인할 대상과 원하는 결과를 알려주세요.${attachmentNote}`
}
