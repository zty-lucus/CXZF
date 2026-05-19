import request from '@/utils/request'

export function getProducts(params: { page?: number; size?: number; keyword?: string; status?: number; categoryId?: number }) {
  return request.get<any, any>('/product', { params })
}

export function getProductDetail(id: number) {
  return request.get<any, any>(`/product/${id}`)
}

export function createProduct(data: any) {
  return request.post<any, any>('/product', data)
}

export function updateProduct(id: number, data: any) {
  return request.put<any, any>(`/product/${id}`, data)
}

export function deleteProduct(id: number) {
  return request.delete<any, any>(`/product/${id}`)
}

export function batchDeleteProducts(ids: number[]) {
  return request.post<any, any>('/product/batch-delete', { ids })
}

export function updateProductStatus(id: number, status: number) {
  return request.put<any, any>(`/product/${id}/status`, { status })
}

export function getProductStats() {
  return request.get<any, any>('/product/stats')
}
