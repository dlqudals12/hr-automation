import { request } from './client.js'

const paths = {
  users: '/users', teams: '/teams', groups: '/groups', customers: '/customers',
  managers: '/customer-managers', projects: '/projects', categories: '/inquiry-categories',
  settingCodes: '/setting-codes', projectSettings: '/project-settings'
}

export function catalog(token, type, params = {}) {
  return request(paths[type], { token, params })
}

export function catalogDetail(token, type, id, params = {}) {
  const path = type === 'projectSettings' ? `${paths[type]}/detail` : `${paths[type]}/${id}`
  return request(path, { token, params: type === 'projectSettings' ? { ...params, id } : params })
}

export function saveCatalog(token, type, payload, id) {
  return request(paths[type], { token, method: id ? 'PUT' : 'POST', body: id ? { ...payload, id } : payload })
}

export function changeCatalogUse(token, type, id, useYn, projectId) {
  return request(`${paths[type]}/use`, {
    token, method: 'PATCH', body: { id, useYn, ...(type === 'projectSettings' ? { projectId } : {}) }
  })
}
