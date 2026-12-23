import { request } from './client.js'

export const agentSessionApi = {
  session: inquiryId => request('/agent-sessions/inquiry', { params: { inquiryId } }),
  messages: (inquiryId, beforeMessageId) => request('/agent-sessions/messages', {
    params: { inquiryId, beforeMessageId }
  }),
  message: messageId => request(`/agent-sessions/messages/${encodeURIComponent(messageId)}`),
  send: (inquiryId, content, files) => {
    const body = new FormData()
    body.append('message', new Blob([JSON.stringify({ inquiryId, content })], { type: 'application/json' }))
    files.forEach(file => body.append('files', file))
    return request('/agent-sessions/messages', { method: 'POST', body })
  },
  reanalyze: (processorId, additionalInstructions) => request('/processors/reanalyze', {
    method: 'POST', body: { processorId, ...(additionalInstructions ? { additionalInstructions } : {}) }
  })
}
