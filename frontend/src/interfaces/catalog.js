const text = (name, label, required = false) => ({ name, label, required })
const select = (name, label, source, required = false) => ({ name, label, source, required })

export const catalogConfigs = {
  users: { label: '사용자', name: 'userName', path: '/catalog/users', fields: [
    select('teamId', '팀', 'teams', true), select('groupId', '담당 그룹', 'groups'),
    { ...text('loginId', '로그인 ID', true), createOnly: true },
    { ...text('password', '초기 비밀번호 직접 지정', true), createOnly: true, type: 'password' },
    text('userName', '이름', true),
    { ...text('passwordConfirm', '비밀번호 확인', true), createOnly: true, type: 'password' },
    { ...text('email', '이메일'), type: 'email' },
    text('phoneNumber', '연락처'), { name: 'roleType', label: '권한', options: ['USER', 'ADMIN'] },
    { name: 'leaderYn', label: '팀 리더', type: 'checkbox' }
  ] },
  teams: { label: '팀', name: 'teamName', path: '/catalog/teams', fields: [text('teamName', '팀명', true), text('description', '설명')] },
  groups: { label: '그룹', name: 'groupName', path: '/catalog/groups', parent: 'teamId', parentSource: 'teams', fields: [
    select('teamId', '소속 팀', 'teams', true), text('groupName', '그룹명', true), text('description', '설명')
  ] },
  customers: { label: '고객사', name: 'customerName', path: '/manage/customers', fields: [
    text('customerCode', '고객사 코드', true), text('customerName', '고객사명', true), text('description', '설명')
  ] },
  managers: { label: '담당자', name: 'managerName', path: '/manage/managers', parent: 'customerId', parentSource: 'customers', fields: [
    select('customerId', '고객사', 'customers', true), text('externalPid', '외부 담당자 키'),
    text('managerName', '담당자명', true), text('departmentName', '부서'), text('positionName', '직책'),
    { ...text('email', '이메일'), type: 'email' }, text('phoneNumber', '연락처'), text('description', '설명')
  ] },
  projects: { label: '프로젝트', name: 'projectName', path: '/manage/projects', fields: [
    select('customerId', '고객사', 'customers', true), select('customerManagerId', '고객사 담당자', 'managers'),
    select('teamId', '담당 팀', 'teams', true), select('groupId', '담당 그룹', 'groups', true),
    select('userId', '담당 사용자', 'users', true),
    text('projectCode', '프로젝트 코드', true), text('projectName', '프로젝트명', true), text('description', '설명')
  ] },
  categories: { label: '카테고리', name: 'categoryName', path: '/ai/categories', paged: true, fields: [
    select('parentId', '상위 카테고리', 'categories'), { ...text('categoryCode', '카테고리 코드', true), createOnly: true },
    text('categoryName', '카테고리명', true), text('description', '설명')
  ] },
  settingCodes: { label: '설정 항목', name: 'settingName', path: '/system/setting-codes', fields: [
    text('settingType', '설정 유형', true), text('settingCode', '설정 코드', true),
    text('settingName', '설정 항목명', true), text('valueType', '값 유형', true),
    text('defaultValue', '기본값'), text('description', '설명'),
    { ...text('sortOrder', '표시 순서'), type: 'number' },
    { name: 'requiredYn', label: '필수', type: 'checkbox' }, { name: 'encryptYn', label: '암호화', type: 'checkbox' }
  ] },
  projectSettings: { label: '프로젝트 설정', name: 'settingGroupCode', path: '/system/project-settings', parent: 'projectId', parentSource: 'projects', fields: [
    select('projectId', '프로젝트', 'projects', true), select('settingCodeId', '설정 항목', 'settingCodes', true),
    { name: 'environmentType', label: '환경', options: ['COMMON', 'DEV', 'PROD'] },
    text('settingGroupCode', '설정 그룹 코드', true), text('settingValue', '설정값')
  ] }
}

export const catalogFields = Object.fromEntries(Object.entries(catalogConfigs).map(([key, value]) => [key, value.fields]))

export function catalogPayload(type, fields, existing) {
  const payload = Object.fromEntries(fields)
  for (const field of catalogFields[type]) {
    if (field.createOnly && existing) delete payload[field.name]
    else if (field.type === 'checkbox') payload[field.name] = fields.has(field.name)
    else if (field.source && !payload[field.name]) payload[field.name] = null
  }
  if (existing && type === 'groups') delete payload.teamId
  if (existing && type === 'managers') delete payload.customerId
  if (type === 'projects') delete payload.teamId
  return payload
}
