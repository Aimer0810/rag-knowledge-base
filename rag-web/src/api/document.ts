import request from './request'
import type { DocumentVO } from '@/types'
import type { PagedResult } from './chat'

export const docApi = {
  upload(kbId: number, file: File): Promise<DocumentVO> {
    const formData = new FormData()
    formData.append('file', file)
    return request.post(`/knowledge-bases/${kbId}/documents`, formData, {
      headers: { 'Content-Type': 'multipart/form-data' },
      timeout: 120000
    })
  },
  importFromUrl(kbId: number, url: string, title?: string): Promise<DocumentVO> {
    return request.post(`/knowledge-bases/${kbId}/documents/url`, { url, title }, { timeout: 60000 })
  },
  listByKb(kbId: number, page = 0, size = 20): Promise<PagedResult<DocumentVO>> {
    return request.get(`/knowledge-bases/${kbId}/documents`, { params: { page, size } })
  },
  getStatus(id: number): Promise<DocumentVO> {
    return request.get(`/documents/${id}/status`)
  },
  remove(id: number): Promise<void> {
    return request.delete(`/documents/${id}`)
  }
}
