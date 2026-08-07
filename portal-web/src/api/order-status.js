import request from '@/utils/request'

export function getPage(params) {
  return request.get('/order-status/list/page', { params })
}

export function getDetail(id) {
  return request.get(`/order-status/${id}`)
}

export function addItem(data) {
  return request.post('/order-status/add', data)
}

export function editItem(data) {
  return request.post('/order-status/edit', data)
}

export function deleteItem(id) {
  return request.post('/order-status/delete', null, { params: { id } })
}

