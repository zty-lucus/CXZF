import request from '@/utils/request'

export function uploadSingle(productId: number, platform: string = 'taobao') {
  return request.post<any, any>('/upload/single', { productId, platform })
}

export function uploadBatch(productIds: number[], platform: string = 'taobao') {
  return request.post<any, any>('/upload/batch', { productIds, platform })
}

export function getUploadHistory(params: { status?: number; page?: number; size?: number }) {
  return request.get<any, any>('/history', { params })
}

export function deleteUploadHistory(id: number) {
  return request.delete<any, any>(`/history/${id}`)
}
