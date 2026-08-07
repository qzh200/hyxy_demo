import { useUserStore } from '@/stores/user'

export function hasPermission(key) {
  const store = useUserStore()
  const list = store.permissions || []
  return list.includes(key)
}
