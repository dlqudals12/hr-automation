import { request } from './client.js'

const paths = { users: '/users' }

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

export function changeCatalogUse(token, type, id, useYn) {
  if (!paths[type]) throw new Error('지원하지 않는 항목입니다.')
  return request(`${paths[type]}/${encodeURIComponent(id)}/use`, {
    token, method: 'PATCH', body: JSON.stringify({ useYn })
  })
}
