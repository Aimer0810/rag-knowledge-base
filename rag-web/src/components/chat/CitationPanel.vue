<template>
  <div v-if="resources.length > 0" class="citation-panel">
    <el-collapse>
      <el-collapse-item :title="`引用的 ${resources.length} 个来源`">
        <div v-for="r in resources" :key="r.position" class="cite-item">
          <div class="cite-header">
            <span class="cite-pos">[{{ r.position }}]</span>
            <span class="cite-doc">{{ r.document_name }}</span>
            <el-tag size="small" type="success">{{ (r.score * 100).toFixed(0) }}%</el-tag>
          </div>
          <p class="cite-content">{{ r.content }}</p>
        </div>
      </el-collapse-item>
    </el-collapse>
  </div>
</template>

<script setup lang="ts">
import type { RetrieverResource } from '@/types'

defineProps<{ resources: RetrieverResource[] }>()
</script>

<style scoped>
.citation-panel { margin-top: 12px; }
.cite-item { padding: 8px 0; border-bottom: 1px solid #ebeef5; }
.cite-item:last-child { border-bottom: none; }
.cite-header { display: flex; align-items: center; gap: 8px; margin-bottom: 4px; }
.cite-pos { font-weight: 700; color: #409eff; }
.cite-doc { font-size: 13px; color: #606266; }
.cite-content { font-size: 12px; color: #909399; line-height: 1.6; max-height: 80px; overflow-y: auto; }
</style>
