import { request } from './client.js'

export function agentSettings() {
  return request('/agents')
}

export function saveDefaultAgent(agentType) {
  return request('/agents/default', { method: 'PATCH', body: { agentType } })
}
