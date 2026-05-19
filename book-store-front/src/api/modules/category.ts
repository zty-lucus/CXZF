import request from '@/utils/request'

export function getCategoryTree() {
  return request.get<any, any>('/category/tree')
}

export function createCategory(data: { name: string; parentId?: number; sortOrder?: number }) {
  return request.post<any, any>('/category', data)
}

export function updateCategory(id: number, data: { name?: string; sortOrder?: number }) {
  return request.put<any, any>(`/category/${id}`, data)
}

export function deleteCategory(id: number) {
  return request.delete<any, any>(`/category/${id}`)
}
