import request from '@/utils/request'

export function getPage(params) {
  return request.get('/room-env/list/page', { params })
}

export function getOptions() {
  return request.get('/room-env/options')
}

export function addItem(data) {
  return request.post('/room-env/add', data)
}
