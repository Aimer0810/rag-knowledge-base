import request from './request'
import type { ConversationVO, MessageVO } from '@/types'
import { startPostSse } from './sse'
import type { SseCallbacks } from './sse'

export interface PagedResult<T> {
  items: T[]
  total: number
  page: number
  size: number
}

export const chatApi = {
  listConversations(keyword?: string, page = 0, size = 50): Promise<PagedResult<ConversationVO>> {
    const params: any = { page, size }
    if (keyword) params.keyword = keyword
    return request.get('/chat/conversations', { params })
  },
  deleteConversation(id: number): Promise<void> {
    return request.delete(`/chat/conversations/${id}`)
  },
  getMessages(conversationId: number): Promise<MessageVO[]> {
    return request.get(`/chat/conversations/${conversationId}`)
  },
  sendMessage(
    question: string,
    conversationId: number | null,
    kbIds: number[] | null,
    callbacks: SseCallbacks,
    signal?: AbortSignal
  ): void {
    startPostSse('/api/chat/messages', {
      question,
      conversationId: conversationId ? String(conversationId) : undefined,
      kbIds: kbIds && kbIds.length > 0 ? kbIds : undefined
    }, callbacks, signal)
  }
}
