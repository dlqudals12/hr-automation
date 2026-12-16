/** 프로토타입의 보고서 형식과 기본 작업 허용 범위다. */
export const reportSections = [
  ['summary', '문의 요약'], ['interpretation', '업무 해석'], ['cause', '발생 원인'],
  ['evidence', '분석 근거'], ['objects', '관련 소스 및 DB 객체'], ['impact', '영향 범위'],
  ['tasks', '예상 작업 목록'], ['questions', '추가 확인 필요 사항']
]

export const conditionOptions = [
  ['source', '소스 수정'], ['routine', 'DB Routine 수정'], ['schema', 'DB Schema 수정'],
  ['data', '데이터 수정'], ['logs', '로그 확인'], ['testData', '테스트 데이터 생성'],
  ['verify', '검증 수행']
]

export const defaultConditions = Object.fromEntries(conditionOptions.map(([key]) => [key, true]))

export const analysisStatusLabels = {
  NOT_STARTED: '분석 전', RUNNING: '분석 중', IDENTIFIED: '원인 파악',
  SUSPECTED: '원인 추정', NEED_MORE_INFORMATION: '추가 정보 필요',
  UNIDENTIFIED: '원인 파악 불가', FAILED: '분석 실패'
}

export const taskStatusLabels = { PENDING: '대기', RUNNING: '진행 중', COMPLETED: '완료', FAILED: '실패', SKIPPED: '조건 제외' }

export const promptTypes = [
  ['ANALYZE', '최초 문의 분석'], ['REANALYZE', '문제점 재분석'],
  ['RESOLVE', '문제 해결 실행'], ['SUMMARIZE_RESULT', '처리 결과 정리'],
  ['GENERATE_REPLY', '고객사 답변 생성']
]

export const defaultPrompts = Object.fromEntries(promptTypes.map(([code, label]) =>
  [code, { text: `# ${label}\n현재 문의와 프로젝트의 허용된 컨텍스트를 확인하고, 확인된 사실과 추정을 구분하세요.\n회사 보안 정책과 실행 권한을 준수하세요.`, version: 1, updatedAt: '2026-12-10' }]))

const task = (id, type, description) => ({ taskId: id, type, description })

/** 기존 화면 예시는 실제 소스와 DB를 조사한 결과가 아님을 보고서에 명시한다. */
export const initialReports = {
  '1002': [{ version: 1, status: 'NEED_MORE_INFORMATION', analyzedAt: '2026-12-10 10:15',
    summary: '근태 승인 알림이 일부 팀장에게 전달되지 않습니다.',
    interpretation: '승인 요청은 등록되지만 대상자 알림 수신 여부가 불명확합니다.',
    cause: '확인된 원인 없음. 수신 대상 설정 또는 발송 조건 문제로 추정합니다.',
    evidence: '문의 내용과 예시 접수 정보만 확인했습니다. 실제 로그·DB 조회 결과는 없습니다.',
    objects: '근태 승인 알림 서비스·발송 설정 (예상 대상, 실제 확인 전)',
    impact: '해당 팀장의 승인 지연 가능성. 대상 범위는 미확인입니다.',
    tasks: [task('mock-1002-t1', '소스 수정', '승인 알림 수신 대상 결정 로직 점검 및 필요 시 수정'),
      task('mock-1002-t2', '검증 수행', '재현 조건에 따른 알림 발송 결과 비교')],
    questions: '고객사에서 알림이 누락된 계정과 발생 시각을 확인해야 합니다.' }],
  '1003': [{ version: 1, status: 'IDENTIFIED', analyzedAt: '2026-12-08 11:48',
    summary: '재직 증명서 발급 위치 안내 문의입니다.',
    interpretation: '시스템 오류가 아니라 발급 경로 안내가 필요한 단순 문의입니다.',
    cause: '발급 메뉴 위치를 사용자가 확인하지 못했습니다. 실제 시스템 장애는 확인되지 않았습니다.',
    evidence: '문의 내용과 예시 업무 안내만 확인했습니다. 실제 시스템 조회 결과는 없습니다.',
    objects: '증명서 발급 화면 안내', impact: '문의 사용자 1명. 소스와 DB 변경은 예상되지 않습니다.',
    tasks: [task('mock-1003-t1', '검증 수행', '안내한 발급 경로를 화면 예시로 확인')],
    questions: '없음' }]
}

export const initialResults = {
  '1003': { status: 'COMPLETED', summary: '발급 경로를 안내했습니다. 실제 외부 작업은 수행하지 않은 예시입니다.',
    performed: [{ taskId: 'mock-1003-t1', description: '발급 메뉴 경로 안내', status: 'COMPLETED' }],
    files: [], dbObjects: [], dataChanges: [], testData: [], verification: '화면 예시에서 안내 문구 확인',
    unresolved: '없음', completedAt: '2026-12-08 12:05' }
}
