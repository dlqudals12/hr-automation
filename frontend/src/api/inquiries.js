import { request } from './client.js'
import { inquiryPayload } from '../interfaces/inquiry.js'

export function inquiries(token, { scope, page, keyword, inquiryStatus }) {
  const params = new URLSearchParams({ scope, page: String(page), size: '20', keyword })
  if (inquiryStatus) params.set('inquiryStatus', inquiryStatus)
  return request(`/inquiries?${params}`, { token })
}

export function inquiry(token, id) { return request(`/inquiries/${encodeURIComponent(id)}`, { token }) }

export function inquiryStatusCounts(token, scope) {
  return request(`/inquiries/status-counts?${new URLSearchParams({ scope })}`, { token })
}

export function inquiryHistory(token, id) {
  return request(`/inquiries/${encodeURIComponent(id)}/history`, { token })
}

export function changeInquiryStatus(token, id, inquiryStatus) {
  return request(`/inquiries/${encodeURIComponent(id)}/status`, {
    token, method: 'PATCH', body: JSON.stringify({ inquiryStatus })
  })
}

export function registerInquiry(token, fields) {
  return request('/inquiries', { token, method: 'POST', body: JSON.stringify(inquiryPayload(fields)) })
}
