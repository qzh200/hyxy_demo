import request from '@/utils/request'

export function getPage(params) {
  return request.get('/order/problem/list/page', { params })
}

export function getTodoPage(params) {
  return request.get('/order/todo/list/page', { params })
}

export function getTodoDetail(id) {
  return request.get(`/order/todo/${id}`)
}

export function getOptions() {
  return request.get('/order/problem/options')
}

export function getDetail(id) {
  return request.get(`/order/problem/${id}`)
}

export function addProblem(data) {
  return request.post('/order/problem/add', data)
}

export function editProblem(data) {
  return request.post('/order/problem/edit', data)
}

export function deleteProblem(id) {
  return request.post('/order/problem/delete', null, { params: { id } })
}

export function editTodo(data) {
  return request.post('/order/todo/edit', data)
}
