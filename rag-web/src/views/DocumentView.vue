<template>
  <AppLayout>
    <div class="doc-page">
      <el-breadcrumb separator="/">
        <el-breadcrumb-item :to="{ path: '/knowledge-bases' }">知识库</el-breadcrumb-item>
        <el-breadcrumb-item>{{ kbName }}</el-breadcrumb-item>
      </el-breadcrumb>
      <div class="import-section">
        <div class="import-tabs">
          <button :class="['tab-btn', { active: activeTab === 'file' }]" @click="activeTab = 'file'">
            <el-icon><UploadFilled /></el-icon> 本地上传
          </button>
          <button :class="['tab-btn', { active: activeTab === 'url' }]" @click="activeTab = 'url'">
            <el-icon><Link /></el-icon> 在线引用
          </button>
        </div>
        <div v-show="activeTab === 'file'">
          <DocumentUploader :kb-id="kbId" @uploaded="refreshList" />
        </div>
        <div v-show="activeTab === 'url'" class="url-import">
          <div class="url-row">
            <el-input v-model="importUrl" placeholder="粘贴网页 URL，例如 https://example.com/article" size="large" clearable @keyup.enter="handleImportUrl" />
            <el-input v-model="importTitle" placeholder="文档标题（可选）" size="large" class="title-input" clearable @keyup.enter="handleImportUrl" />
            <el-button type="primary" size="large" :loading="urlImporting" @click="handleImportUrl">
              <el-icon style="margin-right:4px"><Download /></el-icon>抓取
            </el-button>
          </div>
          <p class="url-hint">输入在线文章或文档链接，系统将自动抓取内容并加入知识库</p>
        </div>
      </div>
      <DocumentList :kb-id="kbId" ref="listRef" />
    </div>
  </AppLayout>
</template>

<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { useRoute } from 'vue-router'
import { useKbStore } from '@/stores/knowledgeBase'
import { docApi } from '@/api/document'
import { ElMessage } from 'element-plus'
import { ApiError } from '@/api/request'
import AppLayout from '@/components/layout/AppLayout.vue'
import DocumentUploader from '@/components/document/DocumentUploader.vue'
import DocumentList from '@/components/document/DocumentList.vue'

const route = useRoute()
const kbStore = useKbStore()
const kbId = computed(() => Number(route.params.kbId))
const listRef = ref()
const kbName = ref('...')
const activeTab = ref('file')

const importUrl = ref('')
const importTitle = ref('')
const urlImporting = ref(false)

onMounted(async () => {
  const kb = await kbStore.getById(kbId.value)
  kbName.value = kb?.name ?? '未知知识库'
})

function refreshList() { listRef.value?.fetchList() }

async function handleImportUrl() {
  const url = importUrl.value.trim()
  if (!url) { ElMessage.warning('请输入URL'); return }
  if (!url.startsWith('http://') && !url.startsWith('https://')) {
    ElMessage.warning('请输入有效的 http/https 链接'); return
  }
  urlImporting.value = true
  try {
    await docApi.importFromUrl(kbId.value, url, importTitle.value.trim() || undefined)
    ElMessage.success('URL内容已导入知识库')
    importUrl.value = ''
    importTitle.value = ''
    refreshList()
  } catch (e) {
    if (e instanceof ApiError) ElMessage.error(e.message)
  } finally { urlImporting.value = false }
}
</script>

<style scoped>
.doc-page { max-width: 1000px; }
.el-breadcrumb { margin-bottom: 20px; }
.import-section { margin-bottom: 24px; }
.import-tabs { display: flex; gap: 6px; margin-bottom: 16px; }
.tab-btn {
  display: flex; align-items: center; gap: 6px;
  padding: 8px 18px; border-radius: 8px;
  border: 1px solid #E2E8F0; background: #fff;
  font-size: 13px; font-weight: 500; color: #64748B;
  cursor: pointer; transition: all 0.15s; font-family: inherit;
}
.tab-btn:hover { border-color: #CBD5E1; color: #475569; }
.tab-btn.active {
  background: #EEF2FF; border-color: #6366F1; color: #6366F1;
  font-weight: 600;
}
.url-import {
  background: rgba(255,255,255,0.75); backdrop-filter: blur(12px); -webkit-backdrop-filter: blur(12px);
  padding: 18px; border-radius: 12px;
  border: 1px solid rgba(0,0,0,0.05);
}
.url-row { display: flex; gap: 10px; }
.url-row .el-input:first-child { flex: 2; }
.title-input { flex: 1; }
.url-hint { font-size: 12px; color: #94A3B8; margin-top: 8px; }
</style>
