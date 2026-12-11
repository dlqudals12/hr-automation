export const catalogFields = {
  users: [
    { name: 'teamId', label: '팀 ID', required: true },
    { name: 'groupId', label: '그룹 ID' },
    { name: 'loginId', label: '로그인 ID', required: true, createOnly: true },
    { name: 'password', label: '초기 비밀번호', required: true, createOnly: true, type: 'password' },
    { name: 'userName', label: '이름', required: true },
    { name: 'email', label: '이메일', type: 'email' },
    { name: 'phoneNumber', label: '연락처' },
    { name: 'roleType', label: '권한', options: ['USER', 'ADMIN'] },
    { name: 'leaderYn', label: '팀 리더', type: 'checkbox' }
  ]
}

export function catalogPayload(type, fields, existing) {
  const payload = Object.fromEntries(fields)
  if (existing) {
    for (const field of catalogFields[type]) if (field.createOnly) delete payload[field.name]
  }
  payload.groupId = payload.groupId || null
  payload.leaderYn = fields.has('leaderYn')
  return payload
}
