<template>
  <AppLayout>
    <div class="settings-page">
      <h2>账号设置</h2>
      <div class="section">
        <h3>修改密码</h3>
        <el-form ref="formRef" :model="form" :rules="rules" label-width="100px" label-position="left">
          <el-form-item label="原密码" prop="oldPassword">
            <el-input v-model="form.oldPassword" type="password" placeholder="输入当前密码" show-password />
          </el-form-item>
          <el-form-item label="新密码" prop="newPassword">
            <el-input v-model="form.newPassword" type="password" placeholder="至少6位" show-password />
          </el-form-item>
          <el-form-item label="确认密码" prop="confirm">
            <el-input v-model="form.confirm" type="password" placeholder="再次输入新密码" show-password />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" :loading="loading" @click="handleChange">修改密码</el-button>
          </el-form-item>
        </el-form>
      </div>
    </div>
  </AppLayout>
</template>

<script setup lang="ts">
import { reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { ApiError } from '@/api/request'
import request from '@/api/request'
import AppLayout from '@/components/layout/AppLayout.vue'

const loading = ref(false)
const formRef = ref()
const form = reactive({ oldPassword: '', newPassword: '', confirm: '' })

const validateConfirm = (_rule: any, value: string, callback: any) => {
  if (value !== form.newPassword) callback(new Error('两次密码不一致'))
  else callback()
}

const rules = {
  oldPassword: [{ required: true, message: '请输入原密码', trigger: 'blur' }],
  newPassword: [{ required: true, min: 6, message: '新密码至少6位', trigger: 'blur' }],
  confirm: [{ required: true, validator: validateConfirm, trigger: 'blur' }]
}

async function handleChange() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  loading.value = true
  try {
    await request.patch('/auth/password', { oldPassword: form.oldPassword, newPassword: form.newPassword })
    ElMessage.success('密码修改成功')
    form.oldPassword = ''; form.newPassword = ''; form.confirm = ''
  } catch (e) {
    if (e instanceof ApiError) ElMessage.error(e.message)
  } finally { loading.value = false }
}
</script>

<style scoped>
.settings-page { max-width: 600px; }
.settings-page h2 { font-family: 'Space Grotesk', sans-serif; font-size: 22px; font-weight: 700; color: #1E293B; margin-bottom: 24px; }
.section {
  background: rgba(255,255,255,0.75); backdrop-filter: blur(12px); -webkit-backdrop-filter: blur(12px);
  border-radius: 12px; padding: 24px 28px; border: 1px solid rgba(0,0,0,0.05);
  box-shadow: 0 1px 3px rgba(0,0,0,0.03);
}
.section h3 { font-family: 'Space Grotesk', sans-serif; font-size: 16px; font-weight: 600; color: #475569; margin-bottom: 16px; }
</style>
