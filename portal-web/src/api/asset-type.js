import request from '@/utils/request'

export function getPage(params) {
  return request.get('/assets/list/page', { params })
}

export function getDetail(id) {
  return request.get(`/assets/${id}`)
}

export function addItem(data) {
  return request.post('/assets/add', data)
}

export function editItem(data) {
  return request.post('/assets/edit', data)
}

export function deleteItem(id) {
  return request.post('/assets/delete', null, { params: { id } })
}

