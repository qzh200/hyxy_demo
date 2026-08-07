import request from '@/utils/request'

export function getPage(params) {
  return request.get('/room-area/list/page', { params })
}

export function getDetail(id) {
  return request.get(`/room-area/${id}`)
}

export function addItem(data) {
  return request.post('/room-area/add', data)
}

export function editItem(data) {
  return request.post('/room-area/edit', data)
}

export function deleteItem(id) {
  return request.post('/room-area/delete', null, { params: { id } })
}

