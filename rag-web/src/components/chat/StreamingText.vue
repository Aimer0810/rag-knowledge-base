<template>
  <div class="streaming-text">
    <div class="markdown-body" v-html="rendered"></div>
    <span v-if="isStreaming" class="cursor">|</span>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { marked } from 'marked'
import DOMPurify from 'dompurify'
import { highlightCitations, stripThinking } from '@/utils/citation'

const props = defineProps<{ text: string; isStreaming: boolean }>()
marked.setOptions({ gfm: true, breaks: true })

const rendered = computed(() => {
  if (!props.text) return ''
  const cleaned = stripThinking(props.text)
  const raw = marked.parse(cleaned) as string
  return DOMPurify.sanitize(highlightCitations(raw))
})
</script>

<style scoped>
.streaming-text { position: relative; }
.markdown-body { word-break: break-word; line-height: 1.7; }
.markdown-body :deep(p) { margin-bottom: 8px; }
.markdown-body :deep(p:last-child) { margin-bottom: 0; }
.markdown-body :deep(pre) { background: #F1F5F9; padding: 12px; border-radius: 8px; overflow-x: auto; margin: 8px 0; }
.markdown-body :deep(code) { font-size: 13px; color: #475569; }
.markdown-body :deep(.citation-badge) { color: #6366F1; cursor: pointer; font-weight: 600; margin: 0 1px; }
.cursor { animation: blink 1s infinite; color: #6366F1; font-weight: 700; }
@keyframes blink { 0%, 50% { opacity: 1; } 51%, 100% { opacity: 0; } }
</style>
