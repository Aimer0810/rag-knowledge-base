import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { chatApi } from '@/api/chat'
import type { ConversationVO, MessageVO, DifySseEvent, RetrieverResource } from '@/types'
import { ElMessage } from 'element-plus'
import router from '@/router'

export const useChatStore = defineStore('chat', () => {
  const conversations = ref<ConversationVO[]>([])
  const activeConversationId = ref<number | null>(null)
  const messages = ref<MessageVO[]>([])
  const isStreaming = ref(false)
  const streamingAnswer = ref('')
  const streamingCitations = ref<RetrieverResource[]>([])
  const abortController = ref<AbortController | null>(null)
  const selectedKbIds = ref<number[]>([])

  const activeConversation = computed(() =>
    conversations.value.find(c => c.id === activeConversationId.value)
  )

  const hasActiveConversation = computed(() => activeConversationId.value !== null)

  async function fetchConversations() {
    try {
      const paged = await chatApi.listConversations()
      conversations.value = paged.items
    } catch (e) {
      console.error('Failed to fetch conversations', e)
      conversations.value = []
    }
  }

  async function selectConversation(id: number) {
    activeConversationId.value = id
    try {
      const serverMsgs = await chatApi.getMessages(id)
      const paired: MessageVO[] = []
      for (const m of serverMsgs) {
        paired.push({
          id: m.id * 100,
          conversationId: m.conversationId,
          question: m.question,
          answer: '',
          retrieverResources: [],
          createdAt: m.createdAt
        })
        paired.push({
          id: m.id * 100 + 1,
          conversationId: m.conversationId,
          question: '',
          answer: m.answer,
          retrieverResources: m.retrieverResources,
          createdAt: m.createdAt
        })
      }
      messages.value = paired
    } catch (e) {
      console.error('Failed to fetch messages', e)
      messages.value = []
    }
  }

  function newConversation() {
    activeConversationId.value = null
    messages.value = []
    streamingAnswer.value = ''
    streamingCitations.value = []
    isStreaming.value = false
  }

  async function sendMessage(question: string) {
    isStreaming.value = true
    streamingAnswer.value = ''
    streamingCitations.value = []

    const userMsg: MessageVO = {
      id: Date.now(),
      conversationId: activeConversationId.value ?? 0,
      question,
      answer: '',
      retrieverResources: [],
      createdAt: new Date().toISOString()
    }
    messages.value.push(userMsg)

    const aiMsg: MessageVO = {
      id: Date.now() + 1,
      conversationId: activeConversationId.value ?? 0,
      question: '',
      answer: '',
      retrieverResources: [],
      createdAt: new Date().toISOString()
    }
    messages.value.push(aiMsg)
    const aiIdx = messages.value.length - 1

    let capturedConversationId: string | undefined

    const ctrl = new AbortController()
    abortController.value = ctrl

    chatApi.sendMessage(
      question,
      activeConversationId.value,
      selectedKbIds.value,
      {
        onMessage(data: string) {
          try {
            const evt: DifySseEvent = JSON.parse(data)
            if ((evt.event === 'message' || evt.event === 'agent_message') && evt.answer) {
              streamingAnswer.value += evt.answer
              messages.value[aiIdx].answer = streamingAnswer.value
            } else if (evt.event === 'message_end' || evt.event === 'agent_message_end') {
              capturedConversationId = evt.conversation_id
              if (evt.retriever_resources) {
                streamingCitations.value = evt.retriever_resources
                messages.value[aiIdx].retrieverResources = evt.retriever_resources
              }
            }
          } catch {}
        },
        onComplete() {
          isStreaming.value = false
          abortController.value = null
          if (!activeConversationId.value) {
            fetchConversations().then(() => {
              if (capturedConversationId) {
                activeConversationId.value = Number(capturedConversationId)
              } else if (conversations.value.length > 0) {
                activeConversationId.value = conversations.value[0].id
              }
              if (activeConversationId.value) {
                router.replace(`/chat/${activeConversationId.value}`)
              }
            })
          }
        },
        onError(err: Error) {
          isStreaming.value = false
          abortController.value = null
          if (err.name === 'AbortError') {
            messages.value[aiIdx].answer = streamingAnswer.value + '\n\n[已停止]'
          } else {
            ElMessage.error('消息发送失败: ' + err.message)
            messages.value.pop()
            messages.value.pop()
          }
        }
      },
      ctrl.signal
    )
  }

  function cancelStreaming() {
    if (abortController.value) {
      abortController.value.abort()
      abortController.value = null
    }
  }

  return {
    conversations, activeConversationId, messages, isStreaming,
    streamingAnswer, streamingCitations, selectedKbIds,
    activeConversation, hasActiveConversation,
    fetchConversations, selectConversation, newConversation,
    sendMessage, cancelStreaming
  }
})
