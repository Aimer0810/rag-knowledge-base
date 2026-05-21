import request from './request'
import type { UserVO, LoginRequest, RegisterRequest } from '@/types'

export const authApi = {
  login(data: LoginRequest): Promise<UserVO> {
    return request.post('/auth/login', data)
  },
  register(data: RegisterRequest): Promise<UserVO> {
    return request.post('/auth/register', data)
  },
  logout(): Promise<void> {
    return request.post('/auth/logout')
  }
}
