<template>
  <aside class="sidebar">
    <button class="new-chat-btn" @click="$emit('newChat')">
      <el-icon :size="16"><Plus /></el-icon> 新对话
    </button>
    <div class="search-box">
      <el-input v-model="keyword" placeholder="搜索对话..." size="small" clearable @input="onSearch" />
    </div>
    <div class="conv-list">
      <div v-for="conv in conversations" :key="conv.id" :class="['conv-item', { active: conv.id === activeId }]" @click="$emit('select', conv.id)">
        <el-icon :size="14" class="conv-icon"><ChatDotRound /></el-icon>
        <div class="conv-info">
          <div class="conv-title">{{ conv.title || '新对话' }}</div>
          <div class="conv-date">{{ formatDate(conv.createdAt) }}</div>
        </div>
        <el-button class="del-btn" text type="danger" size="small" @click.stop="$emit('delete', conv.id)">
          <el-icon :size="14"><Close /></el-icon>
        </el-button>
      </div>
      <div v-if="!conversations.length" class="empty">暂无对话</div>
    </div>
  </aside>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import type { ConversationVO } from '@/types'
import { formatDate } from '@/utils/format'

defineProps<{ conversations: ConversationVO[]; activeId: number | null }>()
const emit = defineEmits<{ select: [id: number]; newChat: []; search: [keyword: string]; delete: [id: number] }>()
const keyword = ref('')
let timer: number
function onSearch() { clearTimeout(timer); timer = window.setTimeout(() => emit('search', keyword.value), 300) }
</script>

<style scoped>
.sidebar {
  width: 268px; background: rgba(255,255,255,0.6); backdrop-filter: blur(16px); -webkit-backdrop-filter: blur(16px);
  border-right: 1px solid rgba(0,0,0,0.05); display: flex; flex-direction: column; flex-shrink: 0;
}
.new-chat-btn {
  display: flex; align-items: center; justify-content: center; gap: 6px;
  margin: 14px 14px 10px; padding: 10px;
  background: linear-gradient(135deg, #6366F1, #8B5CF6);
  color: #fff; border: none; border-radius: 10px;
  font-size: 13px; font-weight: 600; cursor: pointer; transition: all 0.2s;
  font-family: inherit;
  box-shadow: 0 4px 14px rgba(99,102,241,0.2);
}
.new-chat-btn:hover { transform: translateY(-1px); box-shadow: 0 6px 24px rgba(99,102,241,0.3); }
.search-box { padding: 0 14px 10px; }
.conv-list { flex: 1; overflow-y: auto; padding: 0 6px 14px; }
.del-btn { opacity: 0; transition: opacity 0.15s; --el-button-text-color: #EF4444; }
.conv-item:hover .del-btn { opacity: 1; }
.conv-item {
  display: flex; align-items: center; gap: 10px;
  padding: 10px 12px; border-radius: 8px; cursor: pointer;
  transition: all 0.15s; margin-bottom: 1px;
}
.conv-item:hover { background: rgba(99,102,241,0.04); }
.conv-item.active { background: #EEF2FF; }
.conv-icon { color: #CBD5E1; flex-shrink: 0; }
.conv-item.active .conv-icon { color: #6366F1; }
.conv-info { flex: 1; min-width: 0; }
.conv-title { font-size: 13px; font-weight: 500; color: #475569; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
.conv-date { font-size: 11px; color: #94A3B8; margin-top: 2px; }
.empty { text-align: center; padding: 36px 14px; color: #94A3B8; font-size: 13px; }
</style>
