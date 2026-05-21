<template>
  <div :class="['message', msg.question ? 'user' : 'ai']">
    <div class="avatar" v-if="!msg.question"><span>AI</span></div>
    <div class="bubble-wrap">
      <div class="bubble">
        <StreamingText v-if="msg.question || msg.answer || isStreaming" :text="displayText" :is-streaming="isStreaming" />
        <CitationPanel v-if="!isStreaming && msg.retrieverResources?.length" :resources="msg.retrieverResources" />
      </div>
      <div class="time">{{ formatDate(msg.createdAt) }}</div>
    </div>
    <div class="avatar user-av" v-if="msg.question"><span>U</span></div>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import type { MessageVO } from '@/types'
import { formatDate } from '@/utils/format'
import StreamingText from './StreamingText.vue'
import CitationPanel from './CitationPanel.vue'

const props = defineProps<{ msg: MessageVO; isStreaming: boolean }>()
const displayText = computed(() => props.msg.question || props.msg.answer || '')
</script>

<style scoped>
.message { display: flex; gap: 12px; margin-bottom: 20px; padding: 0 24px; }
.message.user { flex-direction: row-reverse; }
.avatar {
  width: 32px; height: 32px; border-radius: 8px;
  background: linear-gradient(135deg, #6366F1, #8B5CF6);
  color: #fff; font-family: 'Space Grotesk', sans-serif; font-size: 11px; font-weight: 700;
  display: flex; align-items: center; justify-content: center; flex-shrink: 0;
}
.avatar.user-av { background: linear-gradient(135deg, #475569, #334155); }
.bubble-wrap { max-width: 78%; }
.bubble { padding: 12px 16px; border-radius: 10px; line-height: 1.68; font-size: 14px; }
.ai .bubble {
  background: #fff; border: 1px solid #E2E8F0; border-top-left-radius: 4px; color: #334155;
  box-shadow: 0 1px 3px rgba(0,0,0,0.04);
}
.user .bubble {
  background: linear-gradient(135deg, #6366F1, #5B21B6); color: #fff; border-top-right-radius: 4px;
  box-shadow: 0 2px 12px rgba(99,102,241,0.2);
}
.time { font-size: 11px; color: #94A3B8; margin-top: 4px; }
.user .time { text-align: right; }
</style>
