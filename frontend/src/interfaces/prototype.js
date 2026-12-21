import { defaultConditions, defaultPrompts, initialReports, initialResults } from './prototypeWorkflow.js'

/** 로그인이나 백엔드 연결 없이 살펴볼 수 있는 화면 샘플이다. */
export const prototypeInquiries = [
  { id: '1001', customer: 'OO전자', project: '인사 포털', categoryId: 'cat-3', assignee: '김담당', aiStatus: 'IDLE', title: '급여 명세서 조회가 지연됩니다',
    inquiryStatus: 'RECEIVED', sourceType: 'PHONE', receivedAt: '2026-12-10 09:20',
    statusChangedAt: '2026-12-10 09:20', content: '급여 명세서 조회 화면에서 로딩이 오래 걸립니다. 재현 조건을 확인해 주세요.',
    history: [{ previousStatus: null, inquiryStatus: 'RECEIVED', changedBy: 'sample.user', changedAt: '2026-12-10 09:20' }] },
  { id: '1002', customer: '새봄서비스', project: '근태 관리', categoryId: 'cat-4', assignee: '이관리', aiStatus: 'IDLE', title: '근태 승인 알림이 도착하지 않습니다',
    inquiryStatus: 'IN_PROGRESS', sourceType: 'EMAIL', receivedAt: '2026-12-09 14:05',
    statusChangedAt: '2026-12-10 10:20', content: '팀장의 근태 승인 요청 알림이 발송되지 않는 사례가 있습니다.',
    history: [{ previousStatus: 'IN_PROGRESS', inquiryStatus: 'IN_PROGRESS', changedBy: 'sample.manager', changedAt: '2026-12-10 10:20', action: '1차 작업 실패' },
      { previousStatus: 'IN_PROGRESS', inquiryStatus: 'IN_PROGRESS', changedBy: 'sample.manager', changedAt: '2026-12-10 10:17', action: '1차 작업 실행' },
      { previousStatus: 'IN_PROGRESS', inquiryStatus: 'IN_PROGRESS', changedBy: 'sample.manager', changedAt: '2026-12-10 10:15', action: 'AI 분석' },
      { previousStatus: 'RECEIVED', inquiryStatus: 'IN_PROGRESS', changedBy: 'sample.manager', changedAt: '2026-12-10 10:10', action: '문의 접수' },
      { previousStatus: null, inquiryStatus: 'RECEIVED', changedBy: 'sample.user', changedAt: '2026-12-09 14:05' }] },
  { id: '1003', customer: 'OO전자', project: '인사 포털', categoryId: 'cat-8', assignee: '김담당', aiStatus: 'COMPLETED', title: '증명서 발급 방법 안내',
    inquiryStatus: 'IN_PROGRESS', sourceType: 'ETC', receivedAt: '2026-12-08 11:40', repliedAt: null,
    statusChangedAt: '2026-12-08 12:02', content: '재직 증명서 발급 위치를 안내했습니다.',
    history: [{ previousStatus: 'IN_PROGRESS', inquiryStatus: 'IN_PROGRESS', changedBy: 'sample.manager', changedAt: '2026-12-08 12:02', action: '재실행 완료' },
      { previousStatus: 'IN_PROGRESS', inquiryStatus: 'IN_PROGRESS', changedBy: 'sample.manager', changedAt: '2026-12-08 11:58', action: '재실행' },
      { previousStatus: 'IN_PROGRESS', inquiryStatus: 'IN_PROGRESS', changedBy: 'sample.manager', changedAt: '2026-12-08 11:55', action: '실행 실패' },
      { previousStatus: 'IN_PROGRESS', inquiryStatus: 'IN_PROGRESS', changedBy: 'sample.manager', changedAt: '2026-12-08 11:52', action: '문제 해결 실행' },
      { previousStatus: 'IN_PROGRESS', inquiryStatus: 'IN_PROGRESS', changedBy: 'sample.manager', changedAt: '2026-12-08 11:48', action: '최초 분석' },
      { previousStatus: 'RECEIVED', inquiryStatus: 'IN_PROGRESS', changedBy: 'sample.manager', changedAt: '2026-12-08 11:45', action: '문의 접수' },
      { previousStatus: null, inquiryStatus: 'RECEIVED', changedBy: 'sample.user', changedAt: '2026-12-08 11:40' }] }
]

export const prototypeCatalog = {
  customers: [
    { id: '201', name: 'OO전자', code: 'OO', externalId: 'ITSM-OO', group: '급여·근태 담당', manager: '김담당', enabledYn: true, description: '인사·급여 시스템 운영' },
    { id: '202', name: '새봄서비스', code: 'SB', externalId: 'ITSM-SB', group: '급여·근태 담당', manager: '이관리', enabledYn: true, description: '근태 시스템 운영' }
  ],
  projects: [
    { id: '301', name: '인사 포털', customer: 'OO전자', environments: 'DEV, PROD', gitUrl: 'https://example.invalid/hr-portal.git', branch: 'main', gitStatus: 'READY', enabledYn: true },
    { id: '302', name: '근태 관리', customer: '새봄서비스', environments: 'DEV, PROD', gitUrl: 'https://example.invalid/attendance.git', branch: 'main', gitStatus: 'FAILED', enabledYn: true }
  ],
  users: [
    { id: '401', name: '김담당', loginId: 'sample.user', team: 'HR 운영팀', role: 'USER', enabledYn: true },
    { id: '402', name: '이관리', loginId: 'sample.manager', team: 'HR 운영팀', role: 'ADMIN', enabledYn: true }
  ],
  teams: [{ id: '501', name: 'HR 운영팀', description: '인사 업무 문의 대응', enabledYn: true }],
  groups: [{ id: '601', name: '급여·근태 담당', team: 'HR 운영팀', members: '김담당, 이관리', customers: 'OO전자, 새봄서비스', enabledYn: true }],
  files: [{ id: '701', name: '문의_재현절차.md', owner: 'sample.user', size: '2.4 KB', enabledYn: true }]
}

export const prototypeInitialState = {
  inquiries: prototypeInquiries,
  reports: initialReports,
  results: initialResults,
  globalConditions: defaultConditions,
  inquiryConditions: Object.fromEntries(prototypeInquiries.map(item => [item.id, { ...defaultConditions, instructions: '' }])),
  selectedTasks: {},
  workDrafts: {},
  executionRuns: {
    '1002': [{ id: 'mock-run-1002', workNo: 1, reportVersion: 1, status: 'FAILED',
      startedAt: '2026-12-10T10:17:00', completedAt: '2026-12-10T10:20:00',
      conditions: { ...defaultConditions, instructions: '' },
      tasks: [{ taskId: 'mock-1002-t1', type: '소스 수정', description: '승인 알림 수신 대상 결정 로직 점검 및 필요 시 수정',
        status: 'FAILED', startedAt: '2026-12-10T10:17:00', completedAt: '2026-12-10T10:20:00', result: '추가 재현 조건이 없어 원인 특정에 실패했습니다.' }] }],
    '1003': [{ id: 'mock-run-1003', workNo: 1, reportVersion: 1, status: 'COMPLETED',
      startedAt: '2026-12-08T11:52:00', completedAt: '2026-12-08T12:02:00',
      tasks: [{ taskId: 'mock-1003-t1', type: '검증 수행', description: '안내한 발급 경로를 화면 예시로 확인',
        status: 'COMPLETED', startedAt: '2026-12-08T11:58:00', completedAt: '2026-12-08T12:02:00', result: '화면 예시에서 발급 경로 확인' }] }]
  },
  workResults: { '1003': { 'mock-run-1003': initialResults['1003'] } },
  prompts: defaultPrompts,
  instructionDocs: { COMPANY_GLOBAL: { text: '# 회사 공통 지침\n회사 보안 정책과 실행 권한을 준수합니다.', enabledYn: true, updatedAt: '2026-12-10' },
    PERSONAL_GLOBAL: { text: '# 개인 지침\n분석 결과의 근거를 먼저 확인합니다.', enabledYn: true, updatedAt: '2026-12-10' } },
  projectInstructions: [
    { id: 'pi-1', ownerType: 'COMPANY', scopeType: 'PROJECT', name: 'HR 프로젝트 지침', text: '# HR 프로젝트\n소스 변경 전 영향 범위를 확인합니다.', projectIds: ['301'], enabledYn: true, updatedAt: '2026-12-10' },
    { id: 'pi-2', ownerType: 'PERSONAL', scopeType: 'PROJECT', owner: '이관리', name: '근태 분석 지침', text: '# 근태 프로젝트\n재현 조건을 기록합니다.', projectIds: ['302'], enabledYn: true, updatedAt: '2026-12-10' }
  ],
  categories: ['인사', '조직', '급여', '근태', '복리후생', '전자결재', '시스템 관리', '기타/미분류']
    .map((name, index) => ({ id: `cat-${index + 1}`, code: `CAT_${index + 1}`, name,
      parentId: null, level: 1, description: '', enabledYn: true, order: index + 1 })),
  catalog: prototypeCatalog,
  chats: {},
  executionQueue: [
    { id: 'q-1001', inquiryId: '1001', project: '인사 포털', categoryId: 'cat-3', status: 'QUEUED' },
    { id: 'q-1002', inquiryId: '1002', project: '근태 관리', categoryId: 'cat-4', status: 'QUEUED' }
  ],
  accounts: [
    { id: 'a1', name: '회사 공통 Codex', agent: 'CODEX', scope: 'COMPANY', owner: '회사', auth: '인증됨 (예시)', enabledYn: true, runs: 0, lastUsed: '2026-12-09 14:10',
      primaryUsedPercent: 32, primaryResetAt: '2026-12-18 18:00', secondaryUsedPercent: 18, secondaryResetAt: '2026-12-22 09:00' },
    { id: 'a2', name: '개인 Claude Code', agent: 'CLAUDE_CODE', scope: 'PERSONAL', owner: '이관리', auth: '미인증', enabledYn: true, runs: 0, lastUsed: '-' }
  ],
  preferences: { theme: 'LIGHT', agent: 'CODEX', model: '기본 모델', reasoning: 'MEDIUM' },
  selectedAgent: 'CODEX',
  instructions: '고객사 정보를 확인하고 재현 조건을 먼저 정리합니다. 운영 환경 변경은 승인 전까지 수행하지 않습니다.',
  guardrails: [
    { id: 'g1', name: '이메일 주소 마스킹', target: '이메일', type: 'REGEX', pattern: 'email', action: 'MASK', priority: 10, enabledYn: true, updatedAt: '2026-12-10' },
    { id: 'g2', name: '비밀번호 차단', target: '인증정보', type: 'KEYWORD', pattern: 'password', action: 'BLOCK', priority: 1, enabledYn: true, updatedAt: '2026-12-10' }
  ]
}
