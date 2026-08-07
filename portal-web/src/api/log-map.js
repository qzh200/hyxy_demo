import request from '@/utils/request'

export function getPage(params) {
  return request.get('/log-map/list/page', { params })
}

export function getDetail(id) {
  return request.get(`/log-map/${id}`)
}

export function addItem(data) {
  return request.post('/log-map/add', data)
}

export function editItem(data) {
  return request.post('/log-map/edit', data)
}

export function deleteItem(id) {
  return request.post('/log-map/delete', null, { params: { id } })
}
