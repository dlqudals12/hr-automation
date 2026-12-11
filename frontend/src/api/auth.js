import { request } from './client.js'

export function login(loginId, password) {
  return request('/auth/login', { method: 'POST', body: JSON.stringify({ loginId, password }) })
}

export function settings(token) { return request('/me/settings', { token }) }

export function saveSettings(token, payload) {
  return request('/me/settings', { token, method: 'PUT', body: JSON.stringify(payload) })
}
