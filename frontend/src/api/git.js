import { request } from './client.js'

export function gitRepositories(token, projectId) {
  return request('/git-repositories', { token, params: { projectId } })
}

export function gitRepository(token, projectId, gitRepositoryId) {
  return request('/git-repositories/detail', { token, params: { projectId, gitRepositoryId } })
}

export function gitHistory(token, projectId, gitRepositoryId) {
  return request('/git-repositories/history', { token, params: { projectId, gitRepositoryId } })
}

export function saveGitRepository(token, body) {
  return request('/git-repositories', { token, method: body.id ? 'PUT' : 'POST', body })
}

export function changeGitRepositoryUse(token, body) {
  return request('/git-repositories/use', { token, method: 'PATCH', body })
}

export function cloneGitRepository(token, body) {
  return request('/git-repositories/clone', { token, method: 'POST', body })
}
