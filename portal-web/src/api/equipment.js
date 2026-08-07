import request from '@/utils/request'

export function getPage(params) {
  return request.get('/equipment/list/page', { params })
}

export function getOptions() {
  return request.get('/equipment/options')
}

export function getDetail(id) {
  return request.get(`/equipment/${id}`)
}

export function addItem(data) {
  return request.post('/equipment/add', data)
}

export function editItem(data) {
  return request.post('/equipment/edit', data)
}

export function deleteItem(id) {
  return request.post('/equipment/delete', null, { params: { id } })
}
