import request from '@/utils/request'

export function uploadFile(file) {
  const formData = new FormData()
  formData.append('file', file)
  return request.post('/file/upload', formData)
}

export function deleteFile(url) {
  return request.post('/file/delete', null, { params: { url } })
}
