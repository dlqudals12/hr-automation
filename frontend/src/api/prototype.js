import { prototypeInitialState } from '../interfaces/prototype.js'

const storageKey = 'hr-prototype-preview-v3'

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
    return renamed ? { ...prototypeInitialState, ...renamed } : prototypeInitialState
  } catch {
    return prototypeInitialState
  }
}

export function savePrototype(data) { localStorage.setItem(storageKey, JSON.stringify(data)) }
export function resetPrototype() { localStorage.removeItem(storageKey) }
export const prototypeStorageKey = storageKey

/** 실제 AI 연결 대신 화면 흐름을 재현할 응답 조각을 반환한다. */
export function mockAiSteps(message, inquiry) {
  const subject = inquiry?.title || '독립 작업'
  return [
    { kind: 'tool', text: `컨텍스트 확인 · ${subject}` },
    { kind: 'tool', text: '연결된 프로젝트와 지침 확인 (시뮬레이션)' },
    { kind: 'text', text: `### 분석 초안\n${message} 요청을 확인했습니다. 실제 소스·DB·외부 시스템에는 접속하지 않았습니다.` },
    { kind: 'code', text: `# 확인 예정 항목\n- 재현 조건 정리\n- 영향 범위 확인\n- 작업 계획 검토` },
    { kind: 'sql', text: `-- 예시 SQL · 실행하지 않음\nSELECT status FROM inquiry WHERE id = ?;` },
    { kind: 'diff', text: `--- a/src/example/Service.java\n+++ b/src/example/Service.java\n@@ 화면 예시: 실제 파일 변경 없음 @@\n- 이전 구현 예시\n+ 검토할 변경안 예시` }
  ]
}
