<template>
  <AppLayout>
    <div class="kb-page">
      <div class="page-hero">
        <div>
          <h2>我的知识库</h2>
          <p>管理文档知识，让 AI 精准回答你的问题</p>
        </div>
        <el-button type="primary" size="large" @click="showCreate = true">
          <el-icon style="margin-right:6px"><Plus /></el-icon>创建知识库
        </el-button>
      </div>
      <div class="stats-row">
        <div class="stat-card"><div class="stat-num">{{ stats.kbCount }}</div><div class="stat-label">知识库</div></div>
        <div class="stat-card"><div class="stat-num">{{ stats.convCount }}</div><div class="stat-label">对话</div></div>
      </div>
      <div v-if="kbStore.loading" class="loading-state"><div class="spinner"></div><p>加载中...</p></div>
      <div v-else-if="kbStore.list.length === 0" class="empty-state">
        <div class="empty-icon">
          <svg width="56" height="56" viewBox="0 0 24 24" fill="none" stroke="#94A3B8" stroke-width="1" stroke-linecap="round"><path d="M22 19a2 2 0 0 1-2 2H4a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h5l2 3h9a2 2 0 0 1 2 2z"/></svg>
        </div>
        <h3>还没有知识库</h3>
        <p>创建你的第一个知识库，开始上传文档吧</p>
        <el-button type="primary" @click="showCreate = true">立即创建</el-button>
      </div>
      <div v-else class="kb-grid">
        <KnowledgeBaseCard v-for="kb in kbStore.list" :key="kb.id" :kb="kb" @delete="handleDelete(kb)" @edit="openEdit(kb)" />
      </div>
      <CreateKbDialog v-model:visible="showCreate" @created="onCreated" />
      <EditKbDialog v-model:visible="showEdit" :kb="editingKb" @updated="onUpdated" />
    </div>
  </AppLayout>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useKbStore } from '@/stores/knowledgeBase'
import AppLayout from '@/components/layout/AppLayout.vue'
import KnowledgeBaseCard from '@/components/knowledge/KnowledgeBaseCard.vue'
import CreateKbDialog from '@/components/knowledge/CreateKbDialog.vue'
import EditKbDialog from '@/components/knowledge/EditKbDialog.vue'
import type { KnowledgeBaseVO } from '@/types'
import { ElMessageBox } from 'element-plus'

const router = useRouter()
const kbStore = useKbStore()
const showCreate = ref(false)
const showEdit = ref(false)
const editingKb = ref<KnowledgeBaseVO | null>(null)
const stats = reactive({ kbCount: 0, docCount: 0, convCount: 0 })

onMounted(async () => {
  kbStore.fetchList()
  try {
    const resp = await fetch('/api/dashboard/stats', { credentials: 'include' })
    const body = await resp.json()
    if (body.code === 0) Object.assign(stats, body.data)
  } catch {}
})

async function handleDelete(kb: KnowledgeBaseVO) {
  try {
    await ElMessageBox.confirm(`确定删除「${kb.name}」？`, '确认删除', { type: 'warning' })
    await kbStore.remove(kb.id)
  } catch {}
}

function openEdit(kb: KnowledgeBaseVO) { editingKb.value = kb; showEdit.value = true }
function onCreated(kb: KnowledgeBaseVO) { showCreate.value = false; router.push(`/knowledge-bases/${kb.id}/documents`) }
function onUpdated() { showEdit.value = false; kbStore.fetchList() }
</script>

<style scoped>
.kb-page { max-width: 1100px; }
.page-hero { display: flex; align-items: center; justify-content: space-between; margin-bottom: 24px; }
.page-hero h2 { font-family: 'Space Grotesk', sans-serif; font-size: 24px; font-weight: 700; color: #1E293B; letter-spacing: -0.3px; }
.page-hero p { color: #64748B; font-size: 14px; margin-top: 4px; }
.stats-row { display: flex; gap: 14px; margin-bottom: 28px; }
.stat-card {
  flex: 1; background: rgba(255,255,255,0.7); backdrop-filter: blur(12px); -webkit-backdrop-filter: blur(12px);
  border-radius: 12px; padding: 20px 24px; border: 1px solid rgba(0,0,0,0.05);
  box-shadow: 0 1px 3px rgba(0,0,0,0.03); text-align: center; transition: all 0.2s;
}
.stat-card:hover { border-color: #CBD5E1; box-shadow: 0 2px 8px rgba(0,0,0,0.06); }
.stat-num { font-family: 'Space Grotesk', sans-serif; font-size: 28px; font-weight: 700; color: #6366F1; }
.stat-label { font-size: 12px; color: #64748B; margin-top: 4px; }
.kb-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(320px, 1fr)); gap: 16px; }
.loading-state { text-align: center; padding: 100px 0; }
.spinner {
  width: 32px; height: 32px; border: 3px solid #E2E8F0; border-top-color: #6366F1;
  border-radius: 50%; animation: spin 0.8s linear infinite; margin: 0 auto 14px;
}
@keyframes spin { to { transform: rotate(360deg); } }
.loading-state p { color: #64748B; font-size: 14px; }
.empty-state { text-align: center; padding: 80px 0; }
.empty-icon { margin-bottom: 14px; }
.empty-state h3 { font-family: 'Space Grotesk', sans-serif; font-size: 17px; color: #475569; margin-bottom: 6px; }
.empty-state p { color: #64748B; font-size: 14px; margin-bottom: 20px; }
</style>
