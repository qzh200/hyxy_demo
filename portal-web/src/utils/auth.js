const TOKEN_KEY = 'portal_token'
const USER_KEY = 'portal_user'
const MENU_KEY = 'portal_menu'
const PERM_KEY = 'portal_permissions'

export function getToken() {
  return localStorage.getItem(TOKEN_KEY)
}

export function setToken(token) {
  localStorage.setItem(TOKEN_KEY, token)
}

export function getUser() {
  const raw = localStorage.getItem(USER_KEY)
  return raw ? JSON.parse(raw) : null
}

export function setUser(user) {
  localStorage.setItem(USER_KEY, JSON.stringify(user || {}))
}

export function getMenus() {
  const raw = localStorage.getItem(MENU_KEY)
  return raw ? JSON.parse(raw) : []
}

export function setMenus(menus) {
  localStorage.setItem(MENU_KEY, JSON.stringify(menus || []))
}

export function getPermissions() {
  const raw = localStorage.getItem(PERM_KEY)
  return raw ? JSON.parse(raw) : []
}

export function setPermissions(permissions) {
  localStorage.setItem(PERM_KEY, JSON.stringify(permissions || []))
}

export function clearAuth() {
  localStorage.removeItem(TOKEN_KEY)
  localStorage.removeItem(USER_KEY)
  localStorage.removeItem(MENU_KEY)
  localStorage.removeItem(PERM_KEY)
}
