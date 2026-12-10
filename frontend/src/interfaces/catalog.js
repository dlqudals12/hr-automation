export const catalogFields = {
  customers: [
    { name: 'customerCode', label: '고객사 코드', required: true, createOnly: true },
    { name: 'customerName', label: '고객사 이름', required: true },
    { name: 'externalId', label: 'ITSM 외부 ID' },
    { name: 'description', label: '설명' }
  ],
  projects: [
    { name: 'customerId', label: '고객사 ID', required: true, createOnly: true },
    { name: 'projectName', label: '프로젝트 이름', required: true },
    { name: 'gitUrl', label: 'Git 주소' },
    { name: 'description', label: '설명' }
  ],
  users: [
    { name: 'teamId', label: '팀 ID' },
    { name: 'userId', label: '로그인 ID', required: true, createOnly: true },
    { name: 'password', label: '초기 비밀번호', required: true, createOnly: true, type: 'password' },
    { name: 'userName', label: '이름', required: true },
    { name: 'email', label: '이메일', required: true, type: 'email' },
    { name: 'role', label: '권한', options: ['USER', 'ADMIN'] }
  ],
  teams: [
    { name: 'teamName', label: '팀 이름', required: true },
    { name: 'description', label: '설명' }
  ],
  groups: [
    { name: 'teamId', label: '팀 ID', required: true, createOnly: true },
    { name: 'groupName', label: '그룹 이름', required: true },
    { name: 'description', label: '설명' }
  ]
}

export function catalogPayload(type, fields, existing) {
  const payload = Object.fromEntries(fields)
  if (existing) {
    for (const field of catalogFields[type]) if (field.createOnly) delete payload[field.name]
    payload.enabledYn = fields.get('enabledYn') === 'on'
  }
  for (const key of ['teamId', 'customerId']) if (key in payload && !payload[key]) payload[key] = null
  return payload
}
