import request from '@/utils/request'

export function analyzeStyle(selectedProductIds: string) {
  return request.post<any, any>('/workflow/analyze-style', { selectedProductIds })
}

export function getWorkflowTask(taskId: number) {
  return request.get<any, any>(`/workflow/${taskId}`)
}

export function listWorkflowTasks(params?: { page?: number; size?: number }) {
  return request.get<any, any>('/workflow', { params })
}

export function uploadAndProcess(taskId: number, imageUrl: string) {
  return request.post<any, any>(`/workflow/${taskId}/upload-image`, { imageUrl })
}

export function confirmResult(taskId: number, accepted: boolean, feedback?: string) {
  return request.post<any, any>(`/workflow/${taskId}/confirm`, { accepted, feedback })
}

export function uploadToPlatform(taskId: number, platform: string) {
  return request.post<any, any>(`/workflow/${taskId}/upload-to-platform`, { platform })
}
