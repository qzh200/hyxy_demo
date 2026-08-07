import request from '@/utils/request'

export function loginApi(data) {
  return request.post('/login/admin', data)
}

export function logoutApi() {
  return request.post('/login/logout')
}

export function getLoginInfoApi() {
  return request.get('/login/info')
}
