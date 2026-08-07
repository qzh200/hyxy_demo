import request from '@/utils/request'

export function getPage(params) {
  return request.get('/equipment-status/list/page', { params })
}

export function getDetail(id) {
  return request.get(`/equipment-status/${id}`)
}

export function addItem(data) {
  return request.post('/equipment-status/add', data)
}

export function editItem(data) {
  return request.post('/equipment-status/edit', data)
}

export function deleteItem(id) {
  return request.post('/equipment-status/delete', null, { params: { id } })
}

