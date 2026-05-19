import request from '@/utils/request'

export function createAnalysis(data: { keyword: string; category?: string; productId?: number; limit?: number }) {
  return request.post<any, any>('/competitor/analyze', data)
}

export function getAnalysis(id: number) {
  return request.get<any, any>(`/competitor/${id}`)
}

export function listAnalyses(params?: { page?: number; size?: number }) {
  return request.get<any, any>('/competitor', { params })
}

export function deleteAnalysis(id: number) {
  return request.delete<any, any>(`/competitor/${id}`)
}
