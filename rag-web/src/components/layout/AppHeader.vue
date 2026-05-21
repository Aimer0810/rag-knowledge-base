<template>
  <header class="app-header">
    <div class="header-left">
      <div class="brand">
        <span class="brand-icon">R</span>
        <span class="brand-text">智能知识库</span>
      </div>
      <nav class="header-nav">
        <router-link to="/knowledge-bases" class="nav-item" :class="{ active: $route.path.startsWith('/knowledge-bases') }">
          <el-icon><Folder /></el-icon> 知识库
        </router-link>
        <router-link :to="chatRoute" class="nav-item" :class="{ active: $route.path.startsWith('/chat') }">
          <el-icon><ChatDotRound /></el-icon> 智能问答
        </router-link>
      </nav>
    </div>
    <div class="header-right">
      <router-link to="/settings" class="settings-link" :class="{ active: $route.path === '/settings' }">
        <el-icon :size="16"><Setting /></el-icon>
      </router-link>
      <span class="user-avatar">{{ authStore.username.charAt(0).toUpperCase() }}</span>
      <span class="username">{{ authStore.username }}</span>
      <el-button text class="logout-btn" @click="authStore.logout()">退出</el-button>
    </div>
  </header>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useAuthStore } from '@/stores/auth'
import { useChatStore } from '@/stores/chat'

const authStore = useAuthStore()
const chatStore = useChatStore()

const chatRoute = computed(() => {
  if (chatStore.activeConversationId) {
    return `/chat/${chatStore.activeConversationId}`
  }
  return '/chat'
})
</script>

<style scoped>
.app-header {
  display: flex; align-items: center; justify-content: space-between;
  height: 56px; padding: 0 24px;
  background: rgba(255,255,255,0.8); backdrop-filter: blur(16px); -webkit-backdrop-filter: blur(16px);
  border-bottom: 1px solid rgba(0,0,0,0.05);
  position: sticky; top: 0; z-index: 100;
}
.header-left { display: flex; align-items: center; gap: 32px; }
.brand { display: flex; align-items: center; gap: 10px; }
.brand-icon {
  width: 32px; height: 32px; border-radius: 8px;
  background: linear-gradient(135deg, #6366F1, #8B5CF6);
  color: #fff; font-family: 'Space Grotesk', sans-serif; font-size: 13px; font-weight: 700;
  display: flex; align-items: center; justify-content: center;
  box-shadow: 0 4px 12px rgba(99,102,241,0.25);
}
.brand-text { font-family: 'Space Grotesk', sans-serif; font-size: 15px; font-weight: 600; color: #1E293B; letter-spacing: -0.3px; }
.header-nav { display: flex; gap: 2px; }
.nav-item {
  display: flex; align-items: center; gap: 6px;
  padding: 6px 14px; border-radius: 8px;
  font-size: 13px; font-weight: 500; color: #64748B;
  text-decoration: none; transition: all 0.15s;
}
.nav-item:hover { color: #6366F1; background: #EEF2FF; }
.nav-item.active { color: #6366F1; background: #E0E7FF; font-weight: 600; }
.header-right { display: flex; align-items: center; gap: 10px; }
.user-avatar {
  width: 30px; height: 30px; border-radius: 8px;
  background: linear-gradient(135deg, #6366F1, #8B5CF6);
  color: #fff; font-family: 'Space Grotesk', sans-serif; font-size: 12px; font-weight: 700;
  display: flex; align-items: center; justify-content: center;
}
.username { font-size: 13px; color: #475569; font-weight: 500; }
.logout-btn { color: #94A3B8; font-size: 13px; }
</style>
