import request from '@/utils/request'

export function getPermissionPage(params) {
  return request.get('/permission/list/page', { params })
}

export function getPermissionDetail(id) {
  return request.get(`/permission/${id}`)
}

export function addPermission(data) {
  return request.post('/permission/add', data)
}

export function editPermission(data) {
  return request.post('/permission/edit', data)
}

export function deletePermission(id) {
  return request.post('/permission/delete', null, { params: { id } })
}
