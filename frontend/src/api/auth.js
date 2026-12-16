import { request } from './client.js'

export function login(loginId, password) {
  return request('/auth/login', { method: 'POST', body: JSON.stringify({ loginId, password }) })
}

export function logout() { return request('/auth/logout', { method: 'POST' }) }

export function refresh() { return request('/auth/refresh', { method: 'POST' }) }

export function settings(token) { return request('/me/settings', { token }) }

export function saveSettings(token, payload) {
  return request('/me/settings', { token, method: 'PUT', body: JSON.stringify(payload) })
}
