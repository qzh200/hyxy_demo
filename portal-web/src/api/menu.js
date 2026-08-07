import request from '@/utils/request'

export function getMenuTree() {
  return request.get('/menu/list/tree')
}

export function getMenuChildren(id) {
  return request.get('/menu/list/tree/children', { params: { id } })
}

export function getMenuDetail(id) {
  return request.get(`/menu/${id}`)
}

export function getMenuIcons() {
  return request.get('/menu/icons')
}

export function addMenu(data) {
  return request.post('/menu/add', data)
}

export function addMenuChild(data) {
  return request.post('/menu/add/child', data)
}

export function editMenu(data) {
  return request.post('/menu/edit', data)
}

export function deleteMenu(id) {
  return request.post('/menu/delete', null, { params: { id } })
}
