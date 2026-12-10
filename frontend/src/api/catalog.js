import { request } from './client.js'

const paths = {
  customers: '/customers', projects: '/projects', users: '/users',
  teams: '/teams', groups: '/assignments/groups'
}

export function catalog(token, type) {
  if (!paths[type]) throw new Error('지원하지 않는 목록입니다.')
  return request(paths[type], { token })
}

export function saveCatalog(token, type, payload, id) {
  if (!paths[type]) throw new Error('지원하지 않는 항목입니다.')
  return request(id ? `${paths[type]}/${encodeURIComponent(id)}` : paths[type], {
    token, method: id ? 'PUT' : 'POST', body: JSON.stringify(payload)
  })
}
