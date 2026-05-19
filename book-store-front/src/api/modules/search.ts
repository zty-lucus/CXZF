import request from '@/utils/request'

export function aiSearch(data: { keyword: string; platform?: string; limit?: number }) {
  return request.post<any, any>('/search/ai', data)
}

export function urlCollect(data: { url: string }) {
  return request.post<any, any>('/search/url', data)
}

export function collectResult(data: { searchResultId: string; categoryId?: number }) {
  return request.post<any, any>('/search/collect', data)
}
