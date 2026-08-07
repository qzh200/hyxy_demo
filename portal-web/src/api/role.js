import request from '@/utils/request'

export function getRolePage(params) {
  return request.get('/role/list/page', { params })
}

export function getRoleDetail(id) {
  return request.get(`/role/${id}`)
}

export function addRole(data) {
  return request.post('/role/add', data)
}

export function editRole(data) {
  return request.post('/role/edit', data)
}

export function deleteRole(id) {
  return request.post('/role/delete', null, { params: { id } })
}

export function getBindMenuData(id) {
  return request.get('/role/bind/menu/data', { params: { id } })
}

export function bindMenu(data) {
  return request.post('/role/bind/menu', data)
}

export function getBindPermissionData(id) {
  return request.get('/role/bind/permission/data', { params: { id } })
}

export function bindPermission(data) {
  return request.post('/role/bind/permission', data)
}
