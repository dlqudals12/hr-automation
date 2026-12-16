import { prototypeNavigation } from './prototypeNavigation.js'

export const navigation = Object.fromEntries(Object.entries(prototypeNavigation).map(([section, groups]) => [section,
  groups.map(group => ({ ...group, items: group.items.map(item => ({ ...item })) }))]))

navigation['HR 운영'][1].items.push({ label: '문의 등록', path: '/inquiries/new', icon: 'plus' })
navigation['시스템 관리'][2].items.splice(1, 0,
  { label: '설정 항목 관리', path: '/system/setting-codes', icon: 'settings' },
  { label: '프로젝트 설정', path: '/system/project-settings', icon: 'settings' })

export const menuItems = Object.entries(navigation).flatMap(([section, groups]) =>
  groups.flatMap(group => group.items.map(item => ({ ...item, section, group: group.group }))))
