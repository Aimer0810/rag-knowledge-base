import { defineStore } from 'pinia'
import { ref } from 'vue'
import { kbApi } from '@/api/knowledgeBase'
import type { KnowledgeBaseVO } from '@/types'

export const useKbStore = defineStore('knowledgeBase', () => {
  const list = ref<KnowledgeBaseVO[]>([])
  const loading = ref(false)
  const current = ref<KnowledgeBaseVO | null>(null)

  async function fetchList() {
    loading.value = true
    try {
      list.value = await kbApi.list()
    } finally {
      loading.value = false
    }
  }

  async function create(name: string, description?: string) {
    const kb = await kbApi.create({ name, description })
    list.value.unshift(kb)
    return kb
  }

  async function getById(id: number) {
    current.value = await kbApi.getById(id)
    return current.value
  }

  async function remove(id: number) {
    await kbApi.remove(id)
    list.value = list.value.filter(k => k.id !== id)
  }

  return { list, loading, current, fetchList, create, getById, remove }
})
