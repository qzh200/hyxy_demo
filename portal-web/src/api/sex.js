import request from '@/utils/request'

export function getPage(params) {
  return request.get('/sex/list/page', { params })
}

export function getDetail(id) {
  return request.get(`/sex/${id}`)
}

export function addItem(data) {
  return request.post('/sex/add', data)
}

export function editItem(data) {
  return request.post('/sex/edit', data)
}

export function deleteItem(id) {
  return request.post('/sex/delete', null, { params: { id } })
}

