import request from '@/utils/request'

export function getUserPage(params) {
  return request.get('/user/list/page', { params })
}

export function getUserDetail(id) {
  return request.get(`/user/${id}`)
}

export function getRoleOptions() {
  return request.get('/user/role/options')
}

export function addUser(data) {
  return request.post('/user/add', data)
}

export function editUser(data) {
  return request.post('/user/edit', data)
}

export function deleteUser(id) {
  return request.post('/user/delete', null, { params: { id } })
}

export function changePassword(data) {
  return request.post('/user/password/change', data)
}

/** 关联部门页数据 */
export function getDeptBindInfo(id) {
  return request.get('/user/dept/page', { params: { id } })
}

/** 绑定用户部门 */
export function bindDept(data) {
  return request.post('/user/bind/dept', data)
}
