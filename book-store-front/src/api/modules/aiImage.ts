import request from '@/utils/request'

export function uploadAndCreateTask(file: File, params: {
  productId?: number
  analysisId?: number
  targetStyle?: string
  customPrompt?: string
}) {
  const formData = new FormData()
  formData.append('file', file)
  if (params.productId) formData.append('productId', String(params.productId))
  if (params.analysisId) formData.append('analysisId', String(params.analysisId))
  if (params.targetStyle) formData.append('targetStyle', params.targetStyle)
  if (params.customPrompt) formData.append('customPrompt', params.customPrompt)
  return request.post<any, any>('/ai-image/upload', formData, {
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}

export function getTask(taskId: number) {
  return request.get<any, any>(`/ai-image/task/${taskId}`)
}

export function listTasks(params?: { page?: number; size?: number }) {
  return request.get<any, any>('/ai-image/tasks', { params })
}

export function selectResults(data: { taskId: number; selectedResultIds: number[]; applyToProduct?: boolean }) {
  return request.post<any, any>('/ai-image/select', data)
}

export function deleteTask(taskId: number) {
  return request.delete<any, any>(`/ai-image/task/${taskId}`)
}
