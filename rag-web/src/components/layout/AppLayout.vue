<template>
  <el-container class="app-layout">
    <AppHeader />
    <el-main>
      <slot />
    </el-main>
  </el-container>
</template>

<script setup lang="ts">
import AppHeader from './AppHeader.vue'
</script>

<style scoped>
.app-layout { min-height: 100vh; flex-direction: column; }
.el-main { padding: 24px 28px; max-width: 1200px; margin: 0 auto; width: 100%; }
</style>
