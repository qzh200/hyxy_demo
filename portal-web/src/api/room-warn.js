import request from '@/utils/request'

export function getPage(params) {
  return request.get('/room-warn/list/page', { params })
}

export function getEditData(roomId) {
  return request.get(`/room-warn/edit/${roomId}`)
}

export function editItem(data) {
  return request.post('/room-warn/edit', data)
}
