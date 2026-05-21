import { createRouter, createWebHistory } from 'vue-router'
import type { RouteRecordRaw } from 'vue-router'
import { setRouter } from '@/api/request'
import { setAuthRouter, useAuthStore } from '@/stores/auth'

const routes: RouteRecordRaw[] = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/LoginView.vue'),
    meta: { guest: true }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/RegisterView.vue'),
    meta: { guest: true }
  },
  {
    path: '/',
    redirect: '/knowledge-bases'
  },
  {
    path: '/knowledge-bases',
    name: 'KnowledgeBases',
    component: () => import('@/views/KnowledgeBaseView.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/knowledge-bases/:kbId/documents',
    name: 'Documents',
    component: () => import('@/views/DocumentView.vue'),
    meta: { requiresAuth: true },
    props: true
  },
  {
    path: '/chat',
    name: 'Chat',
    component: () => import('@/views/ChatView.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/chat/:conversationId',
    name: 'ChatConversation',
    component: () => import('@/views/ChatView.vue'),
    meta: { requiresAuth: true },
    props: true
  },
  {
    path: '/settings',
    name: 'Settings',
    component: () => import('@/views/SettingsView.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/:pathMatch(.*)*',
    redirect: '/knowledge-bases'
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// Wire router into axios interceptor
setRouter(router)
setAuthRouter(router)

router.beforeEach(async (to, _from, next) => {
  const authStore = useAuthStore()

  if (!authStore.initialized) {
    await authStore.checkAuth()
  }

  if (to.meta.requiresAuth && !authStore.isAuthenticated) {
    next({ name: 'Login', query: { redirect: to.fullPath } })
  } else if (to.meta.guest && authStore.isAuthenticated) {
    next({ path: '/knowledge-bases' })
  } else {
    next()
  }
})

export default router
