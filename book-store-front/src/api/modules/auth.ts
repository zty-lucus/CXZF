import request from '@/utils/request'

export interface LoginForm {
  username: string
  password: string
}

export interface RegisterForm {
  username: string
  password: string
  nickname?: string
  email?: string
}

export interface TokenVO {
  accessToken: string
  tokenType: string
  expiresIn: number
  userId: number
  username: string
  nickname: string
  role: string
}

export function login(data: LoginForm) {
  return request.post<any, { code: number; data: TokenVO }>('/auth/login', data)
}

export function register(data: RegisterForm) {
  return request.post('/auth/register', data)
}

export function getProfile() {
  return request.get<any, any>('/auth/profile')
}

export function updateProfile(data: { nickname?: string; email?: string; avatar?: string }) {
  return request.put<any, any>('/auth/profile', data)
}

export function uploadAvatar(file: File) {
  const formData = new FormData()
  formData.append('file', file)
  return request.post<any, any>('/auth/avatar', formData, {
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}

export function changePassword(data: { oldPassword: string; newPassword: string }) {
  return request.put<any, any>('/auth/password', data)
}

export function requestPasswordReset(data: { username: string; email: string }) {
  return request.post<any, any>('/auth/reset-password/request', data)
}

export function confirmPasswordReset(data: { username: string; resetCode: string; newPassword: string }) {
  return request.post<any, any>('/auth/reset-password/confirm', data)
}
