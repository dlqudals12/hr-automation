import { request } from './client.js'

/** 실제 문의 API만 호출한다. 프로토타입 저장소와 분리한다. */
export const inquiryApi = {
  dashboard: token => request('/inquiries/dashboard', { token }),
  list: (token, params) => request('/inquiries', { token, params }),
  detail: (token, inquiryId) => request('/inquiries/detail', { token, params: { inquiryId } }),
  register: (token, data, files = []) => {
    if (!files.length) return request('/inquiries', { token, method: 'POST', body: data })
    const body = new FormData()
    body.append('inquiry', new Blob([JSON.stringify(data)], { type: 'application/json' }))
    files.forEach(file => body.append('files', file))
    return request('/inquiries', { token, method: 'POST', body })
  },
  attachments: (token, inquiryId) => request('/inquiries/attachments', { token, params: { inquiryId } }),
  update: (token, data) => request('/inquiries', { token, method: 'PUT', body: data }),
  status: (token, data) => request('/inquiries/status', { token, method: 'PATCH', body: data }),
  reply: (token, data) => request('/inquiries/reply', { token, method: 'POST', body: data }),
  history: (token, inquiryId, page = 0) => request('/inquiries/history', { token, params: { inquiryId, page, size: 20 } }),
  categories: token => request('/inquiry-categories/options', { token }),
  customers: (token, params = {}) => request('/customers', { token, params }),
  projects: (token, params = {}) => request('/projects', { token, params }),
  users: token => request('/users/options', { token }),
  workNos: (token, inquiryId) => request('/processors/work-no', { token, params: { inquiryId } }),
  analysis: (token, processorId) => request('/processors/analysis', { token, params: { processorId } }),
  execution: (token, processorId) => request('/processors/execution', { token, params: { processorId } }),
  result: (token, processorId) => request('/processors/result', { token, params: { processorId } }),
  saveExecution: (token, data) => request('/processors/execution', { token, method: 'PUT', body: data })
}
