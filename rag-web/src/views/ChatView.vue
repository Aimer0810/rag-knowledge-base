<template>
  <div class="chat-page">
    <AppHeader />
    <div class="chat-body">
      <ConversationSidebar
        :conversations="chatStore.conversations"
        :active-id="chatStore.activeConversationId"
        @select="handleSelect"
        @new-chat="handleNewChat"
        @search="handleSearch"
        @delete="handleDeleteConv"
      />
      <div class="chat-main">
        <div class="chat-welcome" v-if="!chatStore.messages.length && !chatStore.isStreaming">
          <div class="welcome-icon">
            <svg width="36" height="36" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M12 2a4 4 0 0 1 4 4v1h2a2 2 0 0 1 2 2v10a2 2 0 0 1-2 2H6a2 2 0 0 1-2-2V9a2 2 0 0 1 2-2h2V6a4 4 0 0 1 4-4z"/><circle cx="12" cy="14" r="2"/></svg>
          </div>
          <h2>向 AI 知识库提问</h2>
          <p>基于你的文档，AI 精准回答每一个问题</p>
        </div>
        <ChatWindow v-else :messages="chatStore.messages" :is-streaming="chatStore.isStreaming" />
        <div class="kb-selector" v-if="chatStore.hasActiveConversation || !chatStore.messages.length">
          <el-select v-model="chatStore.selectedKbIds" multiple placeholder="选择知识库（空=全部）" size="small" clearable popper-class="kb-popper">
            <el-option v-for="kb in kbList" :key="kb.id" :label="kb.name" :value="kb.id" />
          </el-select>
        </div>
        <ChatInput v-if="chatStore.hasActiveConversation || !chatStore.messages.length" :is-streaming="chatStore.isStreaming" @send="handleSend" @stop="chatStore.cancelStreaming()" />
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { onMounted, watch, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useChatStore } from '@/stores/chat'
import { kbApi } from '@/api/knowledgeBase'
import type { KnowledgeBaseVO } from '@/types'
import AppHeader from '@/components/layout/AppHeader.vue'
import ConversationSidebar from '@/components/chat/ConversationSidebar.vue'
import ChatWindow from '@/components/chat/ChatWindow.vue'
import ChatInput from '@/components/chat/ChatInput.vue'

const route = useRoute()
const router = useRouter()
const chatStore = useChatStore()
const kbList = ref<KnowledgeBaseVO[]>([])

onMounted(async () => {
  try { kbList.value = await kbApi.list() } catch {}
})

async function loadCurrentConversation() {
  try {
    await chatStore.fetchConversations()
    const id = route.params.conversationId
    if (id) { await chatStore.selectConversation(Number(id)) }
    else if (chatStore.conversations.length > 0) { router.replace(`/chat/${chatStore.conversations[0].id}`) }
  } catch (e) { console.error('Failed to load conversation', e) }
}

onMounted(loadCurrentConversation)
watch(() => route.params.conversationId, async (id) => {
  if (id) { await chatStore.selectConversation(Number(id)) }
  else { chatStore.newConversation() }
})

function handleSelect(id: number) { router.push(`/chat/${id}`) }
function handleNewChat() { chatStore.newConversation(); router.push('/chat') }
function handleSend(question: string) { chatStore.sendMessage(question) }
async function handleSearch(keyword: string) {
  const { chatApi } = await import('@/api/chat')
  chatStore.conversations = keyword
    ? (await chatApi.listConversations(keyword)).items
    : (await chatApi.listConversations()).items
}
async function handleDeleteConv(id: number) {
  try {
    const { ElMessageBox } = await import('element-plus')
    await ElMessageBox.confirm('确定删除此对话？', '确认', { type: 'warning' })
    const { chatApi } = await import('@/api/chat')
    await chatApi.deleteConversation(id)
    chatStore.conversations = chatStore.conversations.filter(c => c.id !== id)
    if (chatStore.activeConversationId === id) { chatStore.newConversation() }
  } catch {}
}
</script>

<style scoped>
.chat-page { display: flex; flex-direction: column; height: 100vh; }
.chat-body { display: flex; flex: 1; min-height: 0; }
.chat-main { flex: 1; display: flex; flex-direction: column; min-height: 0; position: relative; }
.chat-welcome {
  flex: 1; display: flex; flex-direction: column; align-items: center; justify-content: center;
  padding-bottom: 80px;
}
.welcome-icon {
  width: 72px; height: 72px; border-radius: 20px;
  background: linear-gradient(135deg, #6366F1, #8B5CF6);
  color: #fff;
  display: flex; align-items: center; justify-content: center;
  margin-bottom: 20px;
  box-shadow: 0 8px 32px rgba(99,102,241,0.2);
}
.chat-welcome h2 { font-family: 'Space Grotesk', sans-serif; font-size: 22px; font-weight: 700; color: #1E293B; margin-bottom: 6px; }
.chat-welcome p { color: #64748B; font-size: 14px; }
.kb-selector { padding: 0 24px 4px; }
</style>
<style>
/* 非 scoped 让 el-select 下拉框透明背景生效 */
.kb-popper { background: rgba(255,255,255,0.9) !important; backdrop-filter: blur(12px) !important; }
</style>
