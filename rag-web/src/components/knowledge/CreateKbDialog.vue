<template>
  <el-dialog v-model="visible" title="创建知识库" width="480px" @close="resetForm">
    <el-form ref="formRef" :model="form" :rules="rules" label-position="top">
      <el-form-item label="名称" prop="name">
        <el-input v-model="form.name" placeholder="输入知识库名称" />
      </el-form-item>
      <el-form-item label="描述" prop="description">
        <el-input v-model="form.description" type="textarea" :rows="3" placeholder="可选描述" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="visible = false">取消</el-button>
      <el-button type="primary" :loading="loading" @click="handleCreate">创建</el-button>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
import { ref, reactive, watch } from 'vue'
import { useKbStore } from '@/stores/knowledgeBase'
import { ElMessage } from 'element-plus'
import { ApiError } from '@/api/request'
import type { KnowledgeBaseVO } from '@/types'

const props = defineProps<{ visible: boolean }>()
const emit = defineEmits<{ 'update:visible': [v: boolean]; created: [kb: KnowledgeBaseVO] }>()
const visible = ref(props.visible)
watch(() => props.visible, (v) => visible.value = v)
watch(visible, (v) => emit('update:visible', v))

const kbStore = useKbStore()
const loading = ref(false)
const formRef = ref()
const form = reactive({ name: '', description: '' })
const rules = { name: [{ required: true, message: '请输入名称', trigger: 'blur' }] }

async function handleCreate() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  loading.value = true
  try {
    const kb = await kbStore.create(form.name, form.description || undefined)
    ElMessage.success('知识库创建成功')
    emit('created', kb)
    resetForm()
  } catch (e) {
    if (e instanceof ApiError) ElMessage.error(e.message)
  } finally {
    loading.value = false
  }
}

function resetForm() {
  form.name = ''
  form.description = ''
  formRef.value?.resetFields()
}
</script>
