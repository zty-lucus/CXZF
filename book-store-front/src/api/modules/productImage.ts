import request from '@/utils/request'

export function getImages(productId: number, imageType?: number) {
  return request.get<any, any>(`/product/${productId}/image`, { params: { imageType } })
}

export function uploadImage(productId: number, file: File, imageType: number = 1) {
  const formData = new FormData()
  formData.append('file', file)
  formData.append('imageType', String(imageType))
  return request.post<any, any>(`/product/${productId}/image/upload`, formData, {
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}

export function downloadFromUrl(productId: number, imageUrl: string, imageType: number = 1) {
  return request.post<any, any>(`/product/${productId}/image/download-url`, { imageUrl, imageType })
}

export function batchDownload(productId: number, imageUrls: string[], imageType: number = 1) {
  return request.post<any, any>(`/product/${productId}/image/batch-download`, { imageUrls, imageType })
}

export function deleteImage(productId: number, imageId: number) {
  return request.delete<any, any>(`/product/${productId}/image/${imageId}`)
}
