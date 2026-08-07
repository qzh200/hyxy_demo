import { defineStore } from 'pinia'
import { getLoginInfoApi, loginApi, logoutApi } from '@/api/login'
import {
  clearAuth,
  getMenus,
  getPermissions,
  getToken,
  getUser,
  setMenus,
  setPermissions,
  setToken,
  setUser
} from '@/utils/auth'

export const useUserStore = defineStore('user', {
  state: () => ({
    token: getToken() || '',
    userInfo: getUser(),
    menuList: getMenus(),
    permissions: getPermissions()
  }),
  getters: {
    isLogin: (state) => !!state.token,
    nickname: (state) => state.userInfo?.nickname || state.userInfo?.username || ''
  },
  actions: {
    async login(form) {
      const res = await loginApi(form)
      if (res.code !== 200) {
        throw new Error(res.msg || '登录失败')
      }
      const data = res.data
      this.token = data.token
      this.userInfo = data.userInfo
      this.menuList = data.menuList || []
      this.permissions = data.permissions || []
      setToken(data.token)
      setUser(data.userInfo)
      setMenus(data.menuList)
      setPermissions(data.permissions)
      return data
    },
    /** 从服务端刷新菜单/用户信息，避免本地缓存菜单 url 过期 */
    async refreshSession() {
      if (!this.token) return null
      const res = await getLoginInfoApi()
      if (res.code !== 200) {
        throw new Error(res.msg || '获取登录信息失败')
      }
      const data = res.data || {}
      this.userInfo = data.userInfo || this.userInfo
      this.menuList = data.menuList || []
      this.permissions = data.permissions || []
      setUser(this.userInfo)
      setMenus(this.menuList)
      setPermissions(this.permissions)
      return data
    },
    async logout() {
      try {
        await logoutApi()
      } catch (e) {
        // ignore
      }
      this.token = ''
      this.userInfo = null
      this.menuList = []
      this.permissions = []
      clearAuth()
      // 退出后下次进入需重新校验登录态
      const { resetSessionCheck } = await import('@/router')
      resetSessionCheck()
    }
  }
})
