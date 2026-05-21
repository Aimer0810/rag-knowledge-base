<template>
  <div class="uploader">
    <el-upload
      drag
      :auto-upload="false"
      :limit="1"
      :accept="'.txt,.pdf,.md,.docx,.xlsx,.csv,.html,.json'"
      :show-file-list="false"
      :before-upload="beforeUpload"
      @change="handleChange"
    >
      <el-icon :size="40"><UploadFilled /></el-icon>
      <div class="upload-text">拖拽文件到此处或点击上传</div>
      <template #tip>
        <div style="font-size:12px;color:#909399;margin-top:8px">
          支持 TXT, PDF, MD, DOCX, XLSX, CSV, HTML, JSON (最大 50MB)
        </div>
      </template>
    </el-upload>
    <div v-if="uploading" style="margin-top:12px">
      <el-progress :percentage="percent" />
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { docApi } from '@/api/document'
import { ElMessage } from 'element-plus'
import { ApiError } from '@/api/request'

const props = defineProps<{ kbId: number }>()
const emit = defineEmits<{ uploaded: [] }>()
const uploading = ref(false)
const percent = ref(0)

function beforeUpload(file: File) {
  if (file.size > 50 * 1024 * 1024) {
    ElMessage.error('文件大小超过 50MB 限制')
    return false
  }
  return true
}

async function handleChange(file: any) {
  if (!file || !file.raw) return
  uploading.value = true
  percent.value = 0
  try {
    await docApi.upload(props.kbId, file.raw)
    ElMessage.success(`「${file.name}」上传成功`)
    emit('uploaded')
  } catch (e) {
    if (e instanceof ApiError) ElMessage.error(e.message)
  } finally {
    uploading.value = false
    percent.value = 0
  }
}
</script>

<style scoped>
.uploader { margin-bottom: 24px; }
.upload-text { margin-top: 8px; color: #606266; font-size: 14px; }
</style>
