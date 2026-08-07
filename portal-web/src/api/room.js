import request from '@/utils/request'

export function getPage(params) {
  return request.get('/room/list/page', { params })
}

export function getOptions() {
  return request.get('/room/options')
}

export function getDetail(id) {
  return request.get(`/room/${id}`)
}

export function addItem(data) {
  return request.post('/room/add', data)
}

export function editItem(data) {
  return request.post('/room/edit', data)
}

export function deleteItem(id) {
  return request.post('/room/delete', null, { params: { id } })
}

export function getBindUser(id) {
  return request.get(`/room/bind/user/${id}`)
}

export function getUnbindEquipment(roomId) {
  return request.get('/room/equipment/unbind', { params: { roomId } })
}

export function bindEquipment(data) {
  return request.post('/room/equipment/add', data)
}

export function unbindEquipment(roomId, id) {
  return request.post('/room/equipment/delete', null, { params: { roomId, id } })
}
