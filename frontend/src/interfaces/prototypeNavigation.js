export const prototypeNavigation = {
  'HR 운영': [
    { group: '업무 현황', items: [{ label: '대시보드', path: '/dashboard', icon: 'dashboard' }] },
    { group: '문의 관리', items: [
      { label: '전체 문의', path: '/inquiries/all', icon: 'inbox' },
      { label: '내 문의', path: '/inquiries/my', icon: 'user' },
      { label: '그룹 문의', path: '/inquiries/group', icon: 'users' }
    ] },
    { group: 'AI 작업', items: [
      { label: '대화방 관리', path: '/chats', icon: 'chat' },
      { label: '작업 실행 이력', path: '/executions', icon: 'history' }
    ] },
    { group: '기준 정보', items: [
      { label: '고객사 조회', path: '/catalog/customers', icon: 'building' },
      { label: '프로젝트 조회', path: '/catalog/projects', icon: 'folder' }
    ] }
  ],
  'AI 관리': [
    { group: 'Agent 관리', items: [
      { label: 'AI Agent 설정', path: '/ai/agents', icon: 'settings' },
      { label: 'AI 계정 관리', path: '/ai/accounts', icon: 'key' },
      { label: '모델 설정', path: '/ai/models', icon: 'sliders' }
    ] },
    { group: 'AI 컨텍스트 관리', items: [
      { label: '공통 지침 관리', path: '/ai/instructions/company', icon: 'file' },
      { label: '프로젝트 지침 관리', path: '/ai/instructions/project', icon: 'file' },
      { label: '개인 지침 관리', path: '/ai/instructions/personal', icon: 'file' }
    ] },
    { group: '도구 관리', items: [
      { label: 'MCP 설정', path: '/ai/mcp', icon: 'terminal' },
      { label: '가드레일 관리', path: '/ai/guardrails', icon: 'shield' }
    ] },
    { group: '운영 관리', items: [
      { label: 'AI 실행 현황', path: '/ai/runs', icon: 'activity' },
      { label: 'AI 사용 이력', path: '/ai/usage', icon: 'history' },
      { label: '토큰 사용량', path: '/ai/tokens', icon: 'chart' }
    ] }
  ],
  '시스템 관리': [
    { group: '조직 관리', items: [
      { label: '회원 관리', path: '/catalog/users', icon: 'user' },
      { label: '팀 관리', path: '/catalog/teams', icon: 'users' },
      { label: '고객사 그룹 관리', path: '/catalog/groups', icon: 'building' }
    ] },
    { group: '고객사 관리', items: [
      { label: '고객사 관리', path: '/manage/customers', icon: 'building' },
      { label: '담당자 관리', path: '/manage/managers', icon: 'user' },
      { label: '프로젝트 관리', path: '/manage/projects', icon: 'folder' }
    ] },
    { group: '연동 관리', items: [
      { label: 'Git 연동 설정', path: '/integrations/git', icon: 'git' },
      { label: 'ITSM 연동 설정', path: '/integrations/itsm', icon: 'link' },
      { label: 'Jenkins 연동 설정', path: '/integrations/jenkins', icon: 'link' },
      { label: '파일 서버 설정', path: '/integrations/files', icon: 'folder' }
    ] },
    { group: '시스템 설정', items: [
      { label: '공통 설정', path: '/system/settings', icon: 'settings' },
      { label: '파일 관리', path: '/catalog/files', icon: 'file' },
      { label: '시스템 이력', path: '/system/history', icon: 'history' }
    ] }
  ]
}

export const prototypeMenu = Object.entries(prototypeNavigation).flatMap(([section, groups]) =>
  groups.flatMap(group => group.items.map(item => ({ ...item, group: group.group, section }))))
