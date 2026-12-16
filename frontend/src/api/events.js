export async function streamEvents(token, onEvent, signal) {
  const open = () => fetch('/api/v1/events/stream', {
    headers: { Accept: 'text/event-stream' },
    credentials: 'include',
    cache: 'no-store',
    signal
  })

  let response = await open()

  if (response.status === 401) {
    const refreshed = await fetch('/api/v1/auth/refresh', {
      method: 'POST', credentials: 'include', signal
    })

    if (refreshed.ok) response = await open()
    else window.dispatchEvent(new Event('hr:auth-expired'))
  }

  if (!response.ok || !response.body) throw new Error(`SSE 연결 실패: ${response.status}`)

  const reader = response.body.getReader()
  const decoder = new TextDecoder()
  let buffer = ''

  try {
    while (!signal.aborted) {
      const { value, done } = await reader.read()
      if (done) break

      buffer = (buffer + decoder.decode(value, { stream: true })).replace(/\r\n/g, '\n')
      let boundary = buffer.indexOf('\n\n')

      while (boundary !== -1) {
        const frame = buffer.slice(0, boundary)
        buffer = buffer.slice(boundary + 2)
        const data = frame.split('\n').filter(line => line.startsWith('data:'))
          .map(line => line.slice(5).trimStart()).join('\n')

        if (data) {
          let message
          try { message = JSON.parse(data) } catch { message = null }
          if (message) onEvent(message)
        }

        boundary = buffer.indexOf('\n\n')
      }
    }
  } finally {
    reader.releaseLock()
  }
}
