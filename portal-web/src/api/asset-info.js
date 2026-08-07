import request from '@/utils/request'

export function getPage(params) {
  return request.get('/asset-info/list/page', { params })
}

export function getOptions() {
  return request.get('/asset-info/options')
}

export function getListAll() {
  return request.get('/asset-info/list/all')
}

export function getDetail(id) {
  return request.get(`/asset-info/${id}`)
}

export function addItem(data) {
  return request.post('/asset-info/add', data)
}

export function editItem(data) {
  return request.post('/asset-info/edit', data)
}

export function deleteItem(id) {
  return request.post('/asset-info/delete', null, { params: { id } })
}
