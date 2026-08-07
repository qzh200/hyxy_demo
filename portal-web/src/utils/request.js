import axios from 'axios'
import { getToken, clearAuth } from '@/utils/auth'
import router from '@/router'

const request = axios.create({
  baseURL: '/api',
  timeout: 15000
})

let redirecting = false

function toLogin(msg) {
  clearAuth()
  if (redirecting) return
  if (router.currentRoute.value.path === '/login') return
  redirecting = true
  router.replace({
    path: '/login',
    query: { expired: '1' }
  }).finally(() => {
    redirecting = false
  })
  if (msg) {
    console.warn(msg)
  }
}

request.interceptors.request.use((config) => {
  const token = getToken()
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

request.interceptors.response.use(
  (response) => {
    const res = response.data
    if (res && res.code === 401) {
      toLogin(res.msg || '未登录或登录已过期')
      return Promise.reject(new Error(res.msg || '未登录'))
    }
    return res
  },
  (error) => {
    const status = error.response?.status
    const data = error.response?.data
    if (status === 401 || data?.code === 401) {
      toLogin(data?.msg || '未登录或登录已过期')
    }
    const msg = data?.msg || error.message || '请求失败'
    return Promise.reject(new Error(msg))
  }
)

export default request
