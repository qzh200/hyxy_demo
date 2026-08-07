import { createRouter, createWebHistory } from 'vue-router'
import { clearAuth, getToken } from '@/utils/auth'
import { useUserStore } from '@/stores/user'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue'),
    meta: { public: true }
  },
  {
    path: '/',
    name: 'Home',
    component: () => import('@/views/Home.vue')
  },
  {
    path: '/:pathMatch(.*)*',
    redirect: '/'
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

let sessionChecked = false

router.beforeEach(async (to, from, next) => {
  const token = getToken()

  if (to.path === '/login' && to.query.expired) {
    clearAuth()
    sessionChecked = false
    next()
    return
  }

  if (!to.meta.public && !token) {
    next({ path: '/login' })
    return
  }

  if (to.path === '/login' && token) {
    next('/')
    return
  }

  // 有 token 时向服务端校验，避免仅凭本地缓存“伪登录”
  if (!to.meta.public && token && !sessionChecked) {
    const userStore = useUserStore()
    try {
      await userStore.refreshSession()
      sessionChecked = true
      next()
    } catch (e) {
      sessionChecked = false
      userStore.token = ''
      userStore.userInfo = null
      userStore.menuList = []
      userStore.permissions = []
      clearAuth()
      next({ path: '/login', query: { expired: '1' } })
    }
    return
  }

  next()
})

export function resetSessionCheck() {
  sessionChecked = false
}

export default router
