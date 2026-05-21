import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { authApi } from '@/api/auth'
import type { UserVO } from '@/types'
import { ElMessage } from 'element-plus'
import type { Router } from 'vue-router'

let _router: Router | null = null
export function setAuthRouter(router: Router) { _router = router }

export const useAuthStore = defineStore('auth', () => {
  const user = ref<UserVO | null>(null)
  const initialized = ref(false)

  const isAuthenticated = computed(() => user.value !== null)
  const username = computed(() => user.value?.username ?? '')

  async function login(usernameVal: string, password: string) {
    const u = await authApi.login({ username: usernameVal, password })
    user.value = u
    initialized.value = true
    ElMessage.success(`欢迎, ${u.username}`)
  }

  async function register(usernameVal: string, password: string, email: string) {
    const u = await authApi.register({ username: usernameVal, password, email })
    user.value = u
    initialized.value = true
    ElMessage.success('注册成功')
  }

  async function logout() {
    try { await authApi.logout() } catch {}
    user.value = null
    initialized.value = false
    if (_router) _router.push({ name: 'Login' })
  }

  async function checkAuth(): Promise<boolean> {
    try {
      const resp = await fetch('/api/knowledge-bases', { credentials: 'include' })
      if (resp.ok) {
        const body = await resp.json()
        if (body.code === 0) {
          initialized.value = true
          return true
        }
      }
      throw new Error('not authenticated')
    } catch {
      user.value = null
      initialized.value = true
      return false
    }
  }

  function clearUser() {
    user.value = null
    initialized.value = false
  }

  return { user, initialized, isAuthenticated, username, login, register, logout, checkAuth, clearUser }
})
