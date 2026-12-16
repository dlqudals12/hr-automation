import { useEffect } from 'react'
import { useQueryClient } from '@tanstack/react-query'
import { streamEvents } from '../api/events.js'
import { sseEventType } from '../interfaces/sse.js'

export function useGlobalSse(token) {
  const queryClient = useQueryClient()

  useEffect(() => {
    if (!token) return undefined

    const controller = new AbortController()
    let retryTimer

    async function connect() {
      try {
        await streamEvents(token, message => {
          if (message.type === sseEventType.CONNECTED) return
          if (message.type === sseEventType.DATA_CHANGED) queryClient.invalidateQueries()
          window.dispatchEvent(new CustomEvent('hr:sse', { detail: message }))
        }, controller.signal)
      } catch (error) {
        if (error.message === 'SSE 연결 실패: 401' || error.message === 'SSE 연결 실패: 403') return
      }

      if (!controller.signal.aborted) retryTimer = window.setTimeout(connect, 3000)
    }

    connect()

    return () => {
      controller.abort()
      window.clearTimeout(retryTimer)
    }
  }, [token, queryClient])
}
