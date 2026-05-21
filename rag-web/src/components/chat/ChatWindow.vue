<template>
  <div class="chat-window">
    <div class="messages" ref="msgContainer" @scroll="onScroll">
      <ChatMessage v-for="msg in messages" :key="msg.id" :msg="msg"
        :is-streaming="isStreaming && msg === messages[messages.length - 1] && !msg.question" />
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, watch, nextTick } from 'vue'
import type { MessageVO } from '@/types'
import ChatMessage from './ChatMessage.vue'

const props = defineProps<{ messages: MessageVO[]; isStreaming: boolean }>()
defineEmits<{ send: [text: string]; stop: [] }>()

const msgContainer = ref<HTMLElement>()
let userScrolledUp = false

function onScroll() {
  if (!msgContainer.value) return
  const { scrollTop, scrollHeight, clientHeight } = msgContainer.value
  userScrolledUp = scrollTop + clientHeight < scrollHeight - 50
}

watch(() => props.messages.length, async () => {
  await nextTick()
  if (!userScrolledUp) scrollToBottom()
})

function scrollToBottom() {
  if (msgContainer.value) {
    msgContainer.value.scrollTop = msgContainer.value.scrollHeight
  }
}
</script>

<style scoped>
.chat-window { flex: 1; overflow: hidden; display: flex; flex-direction: column; }
.messages { flex: 1; overflow-y: auto; padding: 24px 0; }
</style>
