import { request } from './client.js'

export function login(userId, password) {
  return request('/auth/login', { method: 'POST', body: JSON.stringify({ userId, password }) })
}

export function settings(token) { return request('/me/settings', { token }) }

export function saveSettings(token, payload) {
  return request('/me/settings', { token, method: 'PUT', body: JSON.stringify(payload) })
}
