export const navigation = {
  'HR 운영': [
    { label: '대시보드', path: '/dashboard' },
    { label: '전체 문의', path: '/inquiries/all' },
    { label: '내 문의', path: '/inquiries/my' },
    { label: '그룹 문의', path: '/inquiries/group' },
    { label: 'AI 대화방', path: '/chat' },
    { label: '고객사', path: '/catalog/customers' },
    { label: '프로젝트', path: '/catalog/projects' }
  ],
  'AI 관리': [
    { label: 'Agent 설정', path: '/planned/agent' },
    { label: 'AGENTS.md', path: '/planned/instructions' },
    { label: '가드레일', path: '/planned/guardrails' }
  ],
  '시스템 관리': [
    { label: '회원', path: '/catalog/users' },
    { label: '팀', path: '/catalog/teams' },
    { label: '담당 그룹', path: '/catalog/groups' },
    { label: '파일', path: '/planned/files' }
  ]
}

export const catalogLabels = { customers: '고객사', projects: '프로젝트', users: '회원', teams: '팀', groups: '담당 그룹' }
