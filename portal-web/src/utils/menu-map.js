import UserManage from '@/views/system/user/UserManage.vue'
import RoleManage from '@/views/system/role/RoleManage.vue'
import MenuManage from '@/views/system/menu/MenuManage.vue'
import PermissionManage from '@/views/system/permission/PermissionManage.vue'
import PasswordChange from '@/views/system/password/PasswordChange.vue'
import LogManage from '@/views/system/log/LogManage.vue'
import DruidMonitor from '@/views/system/druid/DruidMonitor.vue'
import AssetTypeManage from '@/views/dict/AssetTypeManage.vue'
import SexManage from '@/views/dict/SexManage.vue'
import DeptManage from '@/views/dict/DeptManage.vue'
import UserDeptManage from '@/views/staff/UserDeptManage.vue'
import AssetStatusManage from '@/views/dict/AssetStatusManage.vue'
import RoomAreaManage from '@/views/dict/RoomAreaManage.vue'
import LogMapManage from '@/views/dict/LogMapManage.vue'
import EquipmentBrandManage from '@/views/dict/EquipmentBrandManage.vue'
import EquipmentStatusManage from '@/views/dict/EquipmentStatusManage.vue'
import OrderStatusManage from '@/views/dict/OrderStatusManage.vue'
import AssetInfoManage from '@/views/asset/AssetInfoManage.vue'
import AssetUsageManage from '@/views/asset/AssetUsageManage.vue'
import RoomManage from '@/views/room/RoomManage.vue'
import RoomWarnManage from '@/views/room/RoomWarnManage.vue'
import RoomAlarmConfig from '@/views/room/RoomAlarmConfig.vue'
import RoomAlarmRecord from '@/views/room/RoomAlarmRecord.vue'
import RoomEnvSimulate from '@/views/room/RoomEnvSimulate.vue'
import EquipmentManage from '@/views/room/EquipmentManage.vue'
import ProblemOrderManage from '@/views/order/ProblemOrderManage.vue'
import TodoOrderManage from '@/views/order/TodoOrderManage.vue'

/** 菜单 url -> 页面组件（对齐原系统路由） */
const menuComponentMap = {
  'user/list': UserManage,
  'role/list': RoleManage,
  'menu/list': MenuManage,
  'permission/list': PermissionManage,
  'user/password/page': PasswordChange,
  'log/list': LogManage,
  'druid/': DruidMonitor,
  'druid': DruidMonitor,
  'assets/list': AssetTypeManage,
  'sex/list': SexManage,
  'dept/list': DeptManage,
  'user/dept/list': UserDeptManage,
  'assets-status/list': AssetStatusManage,
  'room-area/list': RoomAreaManage,
  'room/list': RoomManage,
  'room-warn/list': RoomWarnManage,
  'room-alarm/config': RoomAlarmConfig,
  'room-alarm/record': RoomAlarmRecord,
  'room-env/simulate': RoomEnvSimulate,
  'equipment/list': EquipmentManage,
  'log-map/list': LogMapManage,
  'equipment-brand/list': EquipmentBrandManage,
  'equipment-status/list': EquipmentStatusManage,
  'order-status/list': OrderStatusManage,
  'order/problem/list/single': ProblemOrderManage,
  'order/todo/list': TodoOrderManage,
  'asset-info/list': AssetInfoManage,
  'asset-usage/list': AssetUsageManage
}

export function resolveMenuComponent(url) {
  if (!url) return null
  const key = String(url).replace(/^\//, '').split('?')[0]
  return menuComponentMap[key] || menuComponentMap[key + '/'] || null
}
