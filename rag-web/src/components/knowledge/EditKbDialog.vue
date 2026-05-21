<template>
  <el-dialog v-model="visible" title="编辑知识库" width="440px" @close="resetForm">
    <el-form ref="formRef" :model="form" label-position="top" v-if="kb">
      <el-form-item label="名称">
        <el-input v-model="form.name" placeholder="知识库名称" />
      </el-form-item>
      <el-form-item label="描述">
        <el-input v-model="form.description" type="textarea" :rows="3" placeholder="可选描述" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="visible = false">取消</el-button>
      <el-button type="primary" :loading="loading" @click="handleSave">保存</el-button>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
import { ref, reactive, watch } from 'vue'
import type { KnowledgeBaseVO } from '@/types'
import { kbApi } from '@/api/knowledgeBase'
import { ElMessage } from 'element-plus'

const props = defineProps<{ visible: boolean; kb: KnowledgeBaseVO | null }>()
const emit = defineEmits<{ 'update:visible': [v: boolean]; updated: [] }>()
const visible = ref(props.visible)
watch(() => props.visible, (v) => visible.value = v)
watch(visible, (v) => emit('update:visible', v))

const loading = ref(false)
const formRef = ref()
const form = reactive({ name: '', description: '' })

watch(() => props.kb, (kb) => {
  if (kb) { form.name = kb.name; form.description = kb.description || '' }
})

async function handleSave() {
  if (!props.kb || !form.name.trim()) return
  loading.value = true
  try {
    await kbApi.update(props.kb.id, { name: form.name, description: form.description })
    ElMessage.success('保存成功')
    emit('updated')
    visible.value = false
  } catch { ElMessage.error('保存失败') }
  finally { loading.value = false }
}

function resetForm() { form.name = ''; form.description = '' }
</script>
