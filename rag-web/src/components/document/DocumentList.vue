<template>
  <div>
    <el-table :data="docs" stripe v-loading="loading">
      <el-table-column label="文件名" min-width="200"><template #default="{ row }"><el-button link type="primary" @click="preview(row)">{{ row.filename }}</el-button></template></el-table-column>
      <el-table-column label="类型" width="80"><template #default="{ row }"><el-tag size="small">{{ row.fileType }}</el-tag></template></el-table-column>
      <el-table-column label="大小" width="100"><template #default="{ row }">{{ formatFileSize(row.fileSize) }}</template></el-table-column>
      <el-table-column label="状态" width="100"><template #default="{ row }"><el-tag :type="statusType(row.status)" size="small">{{ statusLabel(row.status) }}</el-tag></template></el-table-column>
      <el-table-column prop="createdAt" label="上传时间" width="160"><template #default="{ row }">{{ formatDate(row.createdAt) }}</template></el-table-column>
      <el-table-column label="操作" width="80"><template #default="{ row }"><el-button text type="danger" size="small" @click="handleDelete(row)">删除</el-button></template></el-table-column>
    </el-table>
    <div class="pagination-wrap" v-if="total > pageSize">
      <el-pagination
        v-model:current-page="currentPage"
        :page-size="pageSize"
        :total="total"
        layout="prev, pager, next, total"
        @current-change="fetchList"
      />
    </div>
    <el-dialog v-model="previewVisible" :title="previewTitle" width="700px">
      <div v-if="previewLoading" style="text-align:center;padding:40px;color:#94A3B8">加载中...</div>
      <div class="preview-content" v-else-if="previewText">{{ previewText }}</div>
      <div v-else class="preview-meta">
        <p>文件类型：{{ previewMeta.fileType }}</p>
        <p>文件大小：{{ formatFileSize(previewMeta.fileSize) }}</p>
        <p>上传时间：{{ previewMeta.createdAt }}</p>
        <p v-if="previewMeta.sourceUrl">来源：<a :href="previewMeta.sourceUrl" target="_blank">{{ previewMeta.sourceUrl }}</a></p>
        <p>暂无文本内容</p>
      </div>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, watch, onUnmounted } from 'vue'
import { docApi } from '@/api/document'
import type { DocumentVO } from '@/types'
import { formatDate, formatFileSize } from '@/utils/format'
import { ElMessageBox } from 'element-plus'
import request from '@/api/request'

const props = defineProps<{ kbId: number }>()
const docs = ref<DocumentVO[]>([])
const loading = ref(false)
const currentPage = ref(1)
const pageSize = 20
const total = ref(0)
let pollTimer: number | null = null

function statusType(s: string): 'info' | 'warning' | 'success' | 'danger' {
  const map: Record<string, 'info' | 'warning' | 'success' | 'danger'> = { pending: 'info', indexing: 'warning', completed: 'success', error: 'danger' }
  return map[s] ?? 'info'
}
function statusLabel(s: string) { const map: Record<string, string> = { pending: '等待中', indexing: '索引中', completed: '已完成', error: '失败' }; return map[s] ?? s }

async function fetchList() {
  loading.value = true
  try {
    const paged = await docApi.listByKb(props.kbId, currentPage.value - 1, pageSize)
    docs.value = paged.items
    total.value = paged.total
    startPolling()
  } finally { loading.value = false }
}
function startPolling() {
  stopPolling()
  const needsPoll = docs.value.filter(d => d.status === 'pending' || d.status === 'indexing')
  if (needsPoll.length === 0) return
  pollTimer = window.setInterval(async () => {
    for (const doc of needsPoll) {
      try { const updated = await docApi.getStatus(doc.id); const idx = docs.value.findIndex(d => d.id === doc.id); if (idx !== -1) docs.value[idx] = updated } catch {}
    }
    if (docs.value.every(d => d.status === 'completed' || d.status === 'error')) stopPolling()
  }, 3000)
}
function stopPolling() { if (pollTimer !== null) { clearInterval(pollTimer); pollTimer = null } }
async function handleDelete(row: DocumentVO) {
  try { await ElMessageBox.confirm(`确定删除「${row.filename}」？`, '确认删除', { type: 'warning' }); await docApi.remove(row.id); fetchList() } catch {}
}
watch(() => props.kbId, () => { currentPage.value = 1; fetchList() })
fetchList()
onUnmounted(stopPolling)

const previewVisible = ref(false), previewTitle = ref(''), previewText = ref(''), previewLoading = ref(false), previewMeta = ref<DocumentVO>({} as DocumentVO)
async function preview(row: DocumentVO) {
  previewTitle.value = row.filename; previewMeta.value = row
  previewVisible.value = true; previewLoading.value = true; previewText.value = ''
  try { const resp: any = await request.get(`/documents/${row.id}/content`); previewText.value = resp?.text || '' }
  catch { previewText.value = '' }
  finally { previewLoading.value = false }
}
defineExpose({ fetchList })
</script>

<style scoped>
.pagination-wrap { display: flex; justify-content: center; margin-top: 16px; }
.preview-content { max-height: 400px; overflow-y: auto; white-space: pre-wrap; font-size: 13px; line-height: 1.7; color: #334155; background: #F8FAFC; padding: 14px; border-radius: 8px; }
.preview-meta p { color: #64748B; margin-bottom: 8px; }
</style>
