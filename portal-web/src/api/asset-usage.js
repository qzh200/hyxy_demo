import request from '@/utils/request'

export function getPage(params) {
  return request.get('/asset-usage/list/page', { params })
}

export function getOptions() {
  return request.get('/asset-usage/options')
}

export function getDetail(id) {
  return request.get(`/asset-usage/${id}`)
}

export function addItem(data) {
  return request.post('/asset-usage/add', data)
}

export function editItem(data) {
  return request.post('/asset-usage/edit', data)
}

export function deleteItem(id) {
  return request.post('/asset-usage/delete', null, { params: { id } })
}
