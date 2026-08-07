import request from '@/utils/request'

export function getPage(params) {
  return request.get('/assets-status/list/page', { params })
}

export function getDetail(id) {
  return request.get(`/assets-status/${id}`)
}

export function addItem(data) {
  return request.post('/assets-status/add', data)
}

export function editItem(data) {
  return request.post('/assets-status/edit', data)
}

export function deleteItem(id) {
  return request.post('/assets-status/delete', null, { params: { id } })
}

