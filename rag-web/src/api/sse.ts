import { fetchEventSource } from '@microsoft/fetch-event-source'
import type { EventSourceMessage } from '@microsoft/fetch-event-source'

export interface SseCallbacks {
  onMessage: (data: string) => void
  onComplete: () => void
  onError: (error: Error) => void
}

export function startPostSse(
  url: string,
  body: unknown,
  callbacks: SseCallbacks,
  signal?: AbortSignal
): void {
  fetchEventSource(url, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(body),
    credentials: 'include',
    signal,
    openWhenHidden: true,
    onmessage(msg: EventSourceMessage) {
      if (msg.data && msg.data.trim()) {
        callbacks.onMessage(msg.data)
      }
    },
    onclose() {
      callbacks.onComplete()
    },
    onerror(err) {
      if (err instanceof Error) {
        callbacks.onError(err)
      }
      throw err
    }
  })
}
