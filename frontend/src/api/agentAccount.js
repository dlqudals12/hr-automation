import { request } from './client.js'

export const agentAccountApi = {
  list: token => request('/agent-accounts', { token }),
  detail: (token, agentAccountId) => request('/agent-accounts/detail', {
    token, params: { agentAccountId }
  }),
  register: (token, accountName, accountScope) => request('/agent-accounts', {
    token, method: 'POST', body: { agentType: 'CODEX', accountName, accountScope }
  }),
  update: (token, id, accountName, accountScope) => request('/agent-accounts', {
    token, method: 'PUT', body: { id, accountName, accountScope }
  }),
  changeUse: (token, id, useYn) => request('/agent-accounts/use', {
    token, method: 'PATCH', body: { id, useYn }
  }),
  remove: (token, id) => request(`/agent-accounts/${id}`, { token, method: 'DELETE' }),
  startAuth: (token, agentAccountId) => request('/agent-accounts/auth', {
    token, method: 'POST', body: { agentAccountId }
  }),
  completeAuth: (token, agentAccountId) => request('/agent-accounts/auth/complete', {
    token, method: 'PUT', body: { agentAccountId }
  }),
  authStatus: (token, agentAccountId) => request('/agent-accounts/auth/status', {
    token, params: { agentAccountId }
  }),
  cancelAuth: (token, agentAccountId) => request('/agent-accounts/auth/cancel', {
    token, method: 'PUT', body: { agentAccountId }
  })
}
