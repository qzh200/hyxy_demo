import request from '@/utils/request'

export function getPage(params) {
  return request.get('/equipment-brand/list/page', { params })
}

export function getDetail(id) {
  return request.get(`/equipment-brand/${id}`)
}

export function addItem(data) {
  return request.post('/equipment-brand/add', data)
}

export function editItem(data) {
  return request.post('/equipment-brand/edit', data)
}

export function deleteItem(id) {
  return request.post('/equipment-brand/delete', null, { params: { id } })
}

