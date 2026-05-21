<template>
  <div class="kb-card" @click="$router.push(`/knowledge-bases/${kb.id}/documents`)">
    <div class="card-icon"><el-icon :size="20"><Folder /></el-icon></div>
    <div class="card-body">
      <h3>{{ kb.name }}</h3>
      <p>{{ kb.description || '暂无描述' }}</p>
      <span class="date">{{ formatDate(kb.createdAt) }}</span>
    </div>
    <div class="card-actions">
      <el-button text size="small" @click.stop="$emit('edit')"><el-icon><Edit /></el-icon></el-button>
      <el-button text type="danger" size="small" @click.stop="$emit('delete')"><el-icon><Delete /></el-icon></el-button>
    </div>
  </div>
</template>

<script setup lang="ts">
import type { KnowledgeBaseVO } from '@/types'
import { formatDate } from '@/utils/format'
defineProps<{ kb: KnowledgeBaseVO }>()
defineEmits<{ delete: []; edit: [] }>()
</script>

<style scoped>
.kb-card {
  position: relative; display: flex; gap: 14px;
  padding: 20px; background: rgba(255,255,255,0.75); backdrop-filter: blur(12px); -webkit-backdrop-filter: blur(12px);
  border-radius: 12px; border: 1px solid rgba(0,0,0,0.05);
  box-shadow: 0 1px 3px rgba(0,0,0,0.03);
  cursor: pointer; transition: all 0.2s;
}
.kb-card:hover {
  border-color: #C7D2FE;
  background: rgba(255,255,255,0.9);
  box-shadow: 0 4px 20px rgba(99,102,241,0.08);
}
.card-icon {
  width: 44px; height: 44px; border-radius: 10px;
  background: #EEF2FF; color: #6366F1;
  display: flex; align-items: center; justify-content: center; flex-shrink: 0;
}
.card-body { flex: 1; min-width: 0; }
.card-body h3 { font-family: 'Space Grotesk', sans-serif; font-size: 15px; font-weight: 600; color: #1E293B; margin-bottom: 4px; }
.card-body p { font-size: 13px; color: #64748B; margin-bottom: 10px; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
.date { font-size: 11px; color: #94A3B8; }
.card-actions { position: absolute; top: 10px; right: 10px; opacity: 0; transition: opacity 0.15s; display: flex; gap: 2px; }
.kb-card:hover .card-actions { opacity: 1; }
</style>
