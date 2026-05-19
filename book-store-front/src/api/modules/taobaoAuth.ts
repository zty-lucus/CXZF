import request from '@/utils/request'

export function getAuthUrl(platform: string = 'taobao') {
  const prefix = platform === 'tmall' ? '/tmall' : '/taobao'
  return request.get<any, any>(`${prefix}/auth/url`)
}

export function getAuthStatus(platform: string = 'taobao') {
  return request.get<any, any>('/auth/status', { params: { platform } })
}

export function refreshAuth(platform: string = 'taobao') {
  return request.post<any, any>('/auth/refresh', null, { params: { platform } })
}

export function revokeAuth(platform: string = 'taobao') {
  return request.delete<any, any>('/auth', { params: { platform } })
}
