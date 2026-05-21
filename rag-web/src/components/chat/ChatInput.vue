<template>
  <div class="chat-input-wrap">
    <div class="chat-input">
      <textarea v-model="text" :rows="1" placeholder="向知识库提问..." :disabled="isStreaming"
        @keydown.enter.exact.prevent="send" @input="autoResize" ref="textareaRef" />
      <button v-if="!isStreaming" class="send-btn" :disabled="!text.trim()" @click="send">
        <el-icon :size="20"><Promotion /></el-icon>
      </button>
      <button v-else class="stop-btn" @click="$emit('stop')">
        <el-icon :size="20"><Close /></el-icon>
      </button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, nextTick } from 'vue'
defineProps<{ isStreaming: boolean }>()
const emit = defineEmits<{ send: [text: string]; stop: [] }>()
const text = ref('')
const textareaRef = ref()
function autoResize() { const el = textareaRef.value; if (el) { el.style.height = 'auto'; el.style.height = el.scrollHeight + 'px' } }
function send() { const q = text.value.trim(); if (!q) return; emit('send', q); text.value = ''; nextTick(autoResize) }
</script>

<style scoped>
.chat-input-wrap { padding: 16px 24px 24px; }
.chat-input {
  display: flex; align-items: flex-end; gap: 10px;
  background: #fff; border-radius: 12px; padding: 10px 14px;
  border: 1px solid #E2E8F0; box-shadow: 0 1px 4px rgba(0,0,0,0.04);
  transition: border-color 0.2s, box-shadow 0.2s;
}
.chat-input:focus-within { border-color: #6366F1; box-shadow: 0 0 0 3px rgba(99,102,241,0.1); }
textarea {
  flex: 1; border: none; outline: none; resize: none; font-size: 14px;
  font-family: inherit; line-height: 1.5; max-height: 120px;
  color: #334155; padding: 4px 0;
}
textarea::placeholder { color: #94A3B8; }
.send-btn, .stop-btn {
  width: 38px; height: 38px; border-radius: 8px; border: none;
  cursor: pointer; display: flex; align-items: center; justify-content: center;
  flex-shrink: 0; transition: all 0.15s;
}
.send-btn {
  background: linear-gradient(135deg, #6366F1, #8B5CF6); color: #fff;
  box-shadow: 0 2px 10px rgba(99,102,241,0.25);
}
.send-btn:hover:not(:disabled) { transform: scale(1.05); }
.send-btn:disabled { background: #E2E8F0; color: #94A3B8; cursor: not-allowed; box-shadow: none; }
.stop-btn { background: #FEE2E2; color: #EF4444; }
</style>
