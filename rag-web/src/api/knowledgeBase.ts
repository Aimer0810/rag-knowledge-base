import request from './request'
import type { KbCreateRequest, KnowledgeBaseVO } from '@/types'

export const kbApi = {
  list(): Promise<KnowledgeBaseVO[]> {
    return request.get('/knowledge-bases')
  },
  getById(id: number): Promise<KnowledgeBaseVO> {
    return request.get(`/knowledge-bases/${id}`)
  },
  create(data: KbCreateRequest): Promise<KnowledgeBaseVO> {
    return request.post('/knowledge-bases', data)
  },
  update(id: number, data: KbCreateRequest): Promise<KnowledgeBaseVO> {
    return request.patch(`/knowledge-bases/${id}`, data)
  },
  remove(id: number): Promise<void> {
    return request.delete(`/knowledge-bases/${id}`)
  }
}
