import axios from 'axios'

const client = axios.create({ baseURL: '/api/v1', withCredentials: true })

let refreshPromise

client.interceptors.response.use(response => response, async failure => {
  const original = failure.config
  const authPath = ['/auth/login', '/auth/refresh', '/auth/logout'].includes(original?.url)

  if (failure.response?.status !== 401 || !original || original._retry || authPath) {
    return Promise.reject(failure)
  }

  original._retry = true

  try {
    refreshPromise ||= client.post('/auth/refresh').finally(() => { refreshPromise = null })
    await refreshPromise
    return client.request(original)
  } catch (refreshError) {
    window.dispatchEvent(new Event('hr:auth-expired'))
    return Promise.reject(refreshError)
  }
})

export async function request(path, { token, body, ...options } = {}) {
  try {
    const response = await client.request({
      url: path,
      ...options,
      data: typeof body === 'string' ? JSON.parse(body) : body,
      headers: { ...options.headers }
    })
    return response.data?.data ?? null
  } catch (failure) {
    const message = failure.response?.data?.message || (failure.response?.status === 413
      ? '첨부를 포함한 요청 크기는 최대 20MB입니다.' : failure.message || '요청에 실패했습니다.')
    throw new Error(message)
  }
}
