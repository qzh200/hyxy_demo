import request from '@/utils/request'

export function getPage(params) {
  return request.get('/dept/list/page', { params })
}

export function getDetail(id) {
  return request.get(`/dept/${id}`)
}

export function addItem(data) {
  return request.post('/dept/add', data)
}

export function editItem(data) {
  return request.post('/dept/edit', data)
}

export function deleteItem(id) {
  return request.post('/dept/delete', null, { params: { id } })
}

export function getIcons() {
  return request.get('/dept/icons')
}

/** 按父级查询子部门（级联选择） */
export function getListByPid(pid) {
  return request.get('/dept/list/pid', { params: { pid } })
}
