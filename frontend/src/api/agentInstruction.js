import { request } from './client.js'

const companyPath = '/agent-instructions/company'
const projectPath = '/agent-instructions/company-project'

export function companyInstruction() {
  return request(companyPath)
}

export function saveCompanyInstruction(content) {
  return request(companyPath, { method: 'PUT', body: { content } })
}

export function projectInstructions() {
  return request(projectPath)
}

export function projectInstruction(id) {
  return request(`${projectPath}/detail`, { params: { id } })
}

export function instructionProjects(keyword) {
  return request(`${projectPath}/projects`, { params: { keyword: keyword || undefined } })
}

export function saveProjectInstruction(id, draft) {
  const body = { title: draft.title.trim(), content: draft.content, useYn: draft.useYn,
    projectIds: draft.projects.map(project => project.id) }
  return request(projectPath, { method: id ? 'PUT' : 'POST', body: id ? { ...body, id } : body })
}

export function deleteProjectInstruction(id) {
  return request(projectPath, { method: 'DELETE', body: { id } })
}
