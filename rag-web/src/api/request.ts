import axios from 'axios'
import type { AxiosError } from 'axios'
import type { ApiResponse } from '@/types'
import { ElMessage } from 'element-plus'

export class ApiError extends Error {
  code: number
  constructor(code: number, message: string) {
    super(message)
    this.code = code
    this.name = 'ApiError'
  }
}

const request = axios.create({
  baseURL: '/api',
  timeout: 30000,
  withCredentials: true,
  headers: { 'Content-Type': 'application/json' }
})

request.interceptors.response.use(
  (response) => {
    const body: ApiResponse<unknown> = response.data
    if (body.code !== 0) {
      if (body.code === 401) {
        handleUnauthorized()
      }
      return Promise.reject(new ApiError(body.code, body.message))
    }
    return body.data as any
  },
  (error: AxiosError) => {
    if (!error.response) {
      ElMessage.error('网络错误，请检查网络连接')
    } else if (error.response.status === 401) {
      handleUnauthorized()
    } else {
      ElMessage.error(`请求失败: ${error.response.status}`)
    }
    return Promise.reject(error)
  }
)

let _router: any = null
export function setRouter(router: any) { _router = router }

function handleUnauthorized() {
  ElMessage.error('登录已过期，请重新登录')
  localStorage.clear()
  if (_router) {
    _router.push({ name: 'Login', query: { redirect: _router.currentRoute?.value?.fullPath } })
  }
}

export default request
