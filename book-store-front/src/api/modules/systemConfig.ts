import request from '@/utils/request'

export function getAllConfigs() {
  return request.get<any, any>('/config')
}

export function getConfig(key: string) {
  return request.get<any, any>(`/config/${key}`)
}

export function updateConfig(key: string, value: string) {
  return request.put<any, any>(`/config/${key}`, { value })
}

export function batchUpdateConfigs(configs: Record<string, string>) {
  return request.put<any, any>('/config/batch', configs)
}
