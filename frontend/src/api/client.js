const base = '/api/v1'

export async function request(path, { token, ...options } = {}) {
  const response = await fetch(`${base}${path}`, {
    ...options,
    headers: {
      ...(options.body instanceof FormData ? {} : { 'Content-Type': 'application/json' }),
      ...(token ? { Authorization: `Bearer ${token}` } : {}),
      ...options.headers
    }
  })
  const result = response.status === 204 ? null : await response.json()

  if (!response.ok) throw new Error(result?.message || `요청 실패 (${response.status})`)

  return result?.data ?? null
}
