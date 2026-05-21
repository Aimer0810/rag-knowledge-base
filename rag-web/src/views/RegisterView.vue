<template>
  <div class="auth-page">
    <div class="auth-card">
      <div class="card-header">
        <div class="logo-icon">R</div>
        <h1>创建账号</h1>
        <p>注册后即可使用知识库问答</p>
      </div>
      <el-form ref="formRef" :model="form" :rules="rules" label-position="top">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="form.username" placeholder="3-20位字符" size="large" />
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="form.email" placeholder="请输入邮箱" size="large" />
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input v-model="form.password" type="password" placeholder="至少6位" size="large" show-password />
        </el-form-item>
        <el-form-item label="确认密码" prop="confirm">
          <el-input v-model="form.confirm" type="password" placeholder="再次输入密码" size="large" show-password @keyup.enter="handleRegister" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="loading" size="large" class="submit-btn" @click="handleRegister">注 册</el-button>
        </el-form-item>
      </el-form>
      <div class="card-footer">已有账号？<router-link to="/login">去登录</router-link></div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { ElMessage } from 'element-plus'
import { ApiError } from '@/api/request'

const router = useRouter()
const authStore = useAuthStore()
const loading = ref(false)
const formRef = ref()
const form = reactive({ username: '', email: '', password: '', confirm: '' })

const validateConfirm = (_rule: any, value: string, callback: any) => {
  if (value !== form.password) callback(new Error('两次密码不一致'))
  else callback()
}

const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名3-20位', trigger: 'blur' }
  ],
  email: [{ type: 'email', message: '请输入有效邮箱', trigger: 'blur' }],
  password: [{ required: true, min: 6, message: '密码至少6位', trigger: 'blur' }],
  confirm: [{ required: true, validator: validateConfirm, trigger: 'blur' }]
}

async function handleRegister() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  loading.value = true
  try {
    await authStore.register(form.username, form.password, form.email)
    router.push('/knowledge-bases')
  } catch (e) {
    if (e instanceof ApiError) ElMessage.error(e.message)
  } finally { loading.value = false }
}
</script>

<style scoped>
.auth-page {
  display: flex; align-items: center; justify-content: center; min-height: 100vh;
  background: radial-gradient(ellipse at 30% 20%, rgba(99,102,241,0.06), transparent 70%),
              radial-gradient(ellipse at 70% 80%, rgba(139,92,246,0.05), transparent 70%),
              #F8FAFC;
}
.auth-card {
  width: 400px; padding: 36px 36px 28px;
  background: rgba(255,255,255,0.85); backdrop-filter: blur(20px); -webkit-backdrop-filter: blur(20px);
  border-radius: 16px;
  border: 1px solid rgba(0,0,0,0.06);
  box-shadow: 0 4px 32px rgba(0,0,0,0.06);
}
.card-header { text-align: center; margin-bottom: 24px; }
.logo-icon {
  width: 52px; height: 52px; border-radius: 14px;
  background: linear-gradient(135deg, #6366F1, #8B5CF6);
  color: #fff; font-family: 'Space Grotesk', sans-serif; font-size: 20px; font-weight: 800;
  display: flex; align-items: center; justify-content: center;
  margin: 0 auto 14px;
  box-shadow: 0 8px 24px rgba(99,102,241,0.2);
}
.card-header h1 { font-family: 'Space Grotesk', sans-serif; font-size: 20px; font-weight: 700; color: #1E293B; margin-bottom: 4px; }
.card-header p { font-size: 13px; color: #64748B; }
.submit-btn { width: 100%; height: 44px; font-size: 14px; letter-spacing: 2px; }
.card-footer { text-align: center; font-size: 13px; color: #64748B; margin-top: 18px; }
.card-footer a { color: #6366F1; font-weight: 600; text-decoration: none; }
</style>
