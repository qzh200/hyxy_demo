<template>
  <div class="page-wrap">
    <template v-if="view === 'list'">
      <div class="breadcrumb">
        <a @click="loadList">角色管理</a><span>/</span>角色列表
      </div>
      <div class="toolbar">
        <button v-if="canQuery" class="btn btn-sm" @click="loadList">查询</button>
        <button v-if="canInsert" class="btn btn-sm" @click="openAdd">添加</button>
      </div>
      <table class="data-table">
        <thead>
          <tr>
            <th style="width:100px">主键</th>
            <th>角色名称</th>
            <th style="width:320px">操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="row in list" :key="row.id">
            <td>{{ row.id }}</td>
            <td>{{ row.roleName }}</td>
            <td>
              <div class="ops">
                <button v-if="canUpdate" class="btn btn-sm btn-warm" @click="openEdit(row.id)">修改</button>
                <button v-if="canDelete" class="btn btn-sm btn-danger" @click="onDelete(row.id)">删除</button>
                <button v-if="canSetMenu" class="btn btn-sm btn-normal" @click="openBindMenu(row.id)">绑定菜单</button>
                <button v-if="canSetPermission" class="btn btn-sm btn-primary-outline" @click="openBindPermission(row.id)">绑定权限</button>
              </div>
            </td>
          </tr>
          <tr v-if="!list.length">
            <td colspan="3" class="empty-tip">暂无数据</td>
          </tr>
        </tbody>
      </table>
      <div class="pager">
        <span>共 {{ total }} 条</span>
        <button class="btn btn-sm btn-default" :disabled="query.pno <= 1" @click="changePage(query.pno - 1)">上一页</button>
        <span>{{ query.pno }} / {{ pages || 1 }}</span>
        <button class="btn btn-sm btn-default" :disabled="query.pno >= pages" @click="changePage(query.pno + 1)">下一页</button>
        <select v-model.number="query.psize" @change="search">
          <option :value="10">10</option>
          <option :value="20">20</option>
          <option :value="30">30</option>
          <option :value="50">50</option>
        </select>
      </div>
    </template>

    <template v-else-if="view === 'add' || view === 'edit'">
      <div class="breadcrumb">
        <a @click="backList">角色管理</a><span>/</span>{{ view === 'add' ? '角色新增' : '角色修改' }}
      </div>
      <form class="form-card" @submit.prevent="submitForm">
        <div class="form-item">
          <label class="form-label">角色名称</label>
          <div class="form-body">
            <input v-model.trim="form.roleName" required placeholder="请输入角色名称" />
          </div>
        </div>
        <div class="form-actions">
          <button class="btn" type="submit" :disabled="saving">立即提交</button>
          <button class="btn btn-default" type="button" @click="resetForm">重置</button>
        </div>
      </form>
    </template>

    <template v-else-if="view === 'bindMenu'">
      <div class="breadcrumb">
        <a @click="backList">角色管理</a><span>/</span>绑定菜单
      </div>
      <form class="form-card bind-menu-form" @submit.prevent="submitBindMenu">
        <div class="form-item">
          <label class="form-label">角色名称</label>
          <div class="form-body role-name">{{ bindRole.roleName }}</div>
        </div>
        <div class="form-item">
          <label class="form-label">绑定菜单</label>
          <div class="form-body">
            <div class="menu-tree">
              <div
                v-for="node in menuTree"
                :key="node.id"
                class="menu-tree-set"
              >
                <div class="menu-tree-entry">
                  <i
                    class="layui-icon menu-tree-spread"
                    :class="isExpanded(node.id) ? 'layui-icon-subtraction' : 'layui-icon-addition'"
                    @click="toggleExpand(node.id)"
                  ></i>
                  <label class="menu-tree-label">
                    <input
                      type="checkbox"
                      class="menu-tree-check"
                      :checked="isParentFullyChecked(node)"
                      :ref="(el) => bindIndeterminate(el, node)"
                      @change="toggleParent(node, $event.target.checked)"
                    />
                    <i class="layui-icon layui-icon-layer menu-tree-icon"></i>
                    <span class="menu-tree-txt">{{ node.name }}</span>
                  </label>
                </div>
                <div v-show="isExpanded(node.id)" class="menu-tree-pack">
                  <div
                    v-for="child in node.children || []"
                    :key="child.id"
                    class="menu-tree-entry is-child"
                  >
                    <span class="menu-tree-line"></span>
                    <label class="menu-tree-label">
                      <input
                        type="checkbox"
                        class="menu-tree-check"
                        :checked="isChecked(child.id)"
                        @change="toggleChild(node, child.id, $event.target.checked)"
                      />
                      <i class="layui-icon layui-icon-file menu-tree-icon"></i>
                      <span class="menu-tree-txt">{{ child.name }}</span>
                    </label>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
        <div class="form-actions">
          <button class="btn" type="submit" :disabled="saving">立即提交</button>
          <button class="btn btn-default" type="button" @click="backList">返回</button>
        </div>
      </form>
    </template>

    <template v-else-if="view === 'bindPermission'">
      <div class="breadcrumb">
        <a @click="backList">角色管理</a><span>/</span>绑定权限
      </div>
      <form class="form-card" @submit.prevent="submitBindPermission">
        <div class="form-item">
          <label class="form-label">角色名称</label>
          <div class="form-body">
            <input :value="bindRole.roleName" readonly />
          </div>
        </div>
        <div class="form-item">
          <label class="form-label">权限</label>
          <div class="form-body">
            <div class="check-grid">
              <label v-for="p in permissionList" :key="p.id">
                <input v-model="checkedPermissionIds" type="checkbox" :value="p.id" />
                {{ p.permissionName }}
              </label>
            </div>
          </div>
        </div>
        <div class="form-actions">
          <button class="btn" type="submit" :disabled="saving">立即提交</button>
          <button class="btn btn-default" type="button" @click="backList">返回</button>
        </div>
      </form>
    </template>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import {
  addRole,
  bindMenu,
  bindPermission,
  deleteRole,
  editRole,
  getBindMenuData,
  getBindPermissionData,
  getRoleDetail,
  getRolePage
} from '@/api/role'
import { hasPermission } from '@/utils/permission'

const canQuery = computed(() => hasPermission('permission:query'))
const canInsert = computed(() => hasPermission('permission:insert'))
const canUpdate = computed(() => hasPermission('permission:update'))
const canDelete = computed(() => hasPermission('permission:delete'))
const canSetMenu = computed(() => hasPermission('permission:set-menu'))
const canSetPermission = computed(() => hasPermission('permission:set-permission'))

const view = ref('list')
const list = ref([])
const total = ref(0)
const saving = ref(false)
const query = reactive({ pno: 1, psize: 10 })
const form = reactive({ id: null, roleName: '' })
const formBackup = ref(null)

const bindRole = ref({})
const menuTree = ref([])
const checkedMenuIds = ref([])
const expandedMenuIds = ref([])
const permissionList = ref([])
const checkedPermissionIds = ref([])

const pages = computed(() => Math.ceil(total.value / query.psize) || 1)

function isChecked(id) {
  return checkedMenuIds.value.includes(id)
}

function isExpanded(id) {
  return expandedMenuIds.value.includes(id)
}

function toggleExpand(id) {
  const set = new Set(expandedMenuIds.value)
  if (set.has(id)) set.delete(id)
  else set.add(id)
  expandedMenuIds.value = Array.from(set)
}

function isIndeterminate(node) {
  const children = node.children || []
  if (!children.length) return false
  const checkedCount = children.filter((c) => isChecked(c.id)).length
  return checkedCount > 0 && checkedCount < children.length
}

function isParentFullyChecked(node) {
  const children = node.children || []
  if (!children.length) return isChecked(node.id)
  return children.every((c) => isChecked(c.id))
}

function bindIndeterminate(el, node) {
  if (el) el.indeterminate = isIndeterminate(node)
}

async function loadList() {
  view.value = 'list'
  const res = await getRolePage({ ...query })
  if (res.code !== 200) throw new Error(res.msg || '查询失败')
  list.value = res.data || []
  total.value = res.count || 0
}

function search() {
  query.pno = 1
  loadList().catch((e) => window.alert(e.message))
}

function changePage(pno) {
  query.pno = pno
  loadList().catch((e) => window.alert(e.message))
}

function openAdd() {
  form.id = null
  form.roleName = ''
  formBackup.value = { ...form }
  view.value = 'add'
}

async function openEdit(id) {
  const res = await getRoleDetail(id)
  if (res.code !== 200) throw new Error(res.msg || '加载失败')
  form.id = res.data.id
  form.roleName = res.data.roleName || ''
  formBackup.value = { ...form }
  view.value = 'edit'
}

function resetForm() {
  if (!formBackup.value) return
  Object.assign(form, formBackup.value)
}

function backList() {
  loadList().catch((e) => window.alert(e.message))
}

async function submitForm() {
  saving.value = true
  try {
    const payload = { id: form.id, roleName: form.roleName }
    const res = view.value === 'add' ? await addRole(payload) : await editRole(payload)
    if (res.code !== 200) throw new Error(res.msg || '保存失败')
    window.alert(res.msg || '保存成功')
    await loadList()
  } catch (e) {
    window.alert(e.message)
  } finally {
    saving.value = false
  }
}

async function onDelete(id) {
  if (!window.confirm('正在删除，是否继续？')) return
  try {
    const res = await deleteRole(id)
    if (res.code !== 200) throw new Error(res.msg || '删除失败')
    await loadList()
  } catch (e) {
    window.alert(e.message)
  }
}

async function openBindMenu(id) {
  const res = await getBindMenuData(id)
  if (res.code !== 200) throw new Error(res.msg || '加载失败')
  bindRole.value = res.data.role || {}
  menuTree.value = res.data.menuList || []
  const ids = []
  ;(res.data.hasMenuList || []).forEach((item) => {
    ids.push(item.id)
    ;(item.children || []).forEach((c) => ids.push(c.id))
  })
  // 原系统默认展开全部一级菜单
  expandedMenuIds.value = (res.data.menuList || []).map((m) => m.id)
  checkedMenuIds.value = ids
  view.value = 'bindMenu'
}

function toggleParent(node, checked) {
  const childIds = (node.children || []).map((c) => c.id)
  const set = new Set(checkedMenuIds.value)
  if (checked) {
    set.add(node.id)
    childIds.forEach((id) => set.add(id))
  } else {
    set.delete(node.id)
    childIds.forEach((id) => set.delete(id))
  }
  checkedMenuIds.value = Array.from(set)
}

function toggleChild(parent, childId, checked) {
  const set = new Set(checkedMenuIds.value)
  if (checked) {
    set.add(childId)
    set.add(parent.id)
  } else {
    set.delete(childId)
    const stillHasChild = (parent.children || []).some((c) => c.id !== childId && set.has(c.id))
    if (!stillHasChild) set.delete(parent.id)
  }
  checkedMenuIds.value = Array.from(set)
}

async function submitBindMenu() {
  if (!checkedMenuIds.value.length) {
    window.alert('请选择菜单')
    return
  }
  saving.value = true
  try {
    const roleId = bindRole.value.id
    const res = await bindMenu({ id: roleId, ids: checkedMenuIds.value })
    if (res.code !== 200) throw new Error(res.msg || '绑定失败')
    window.alert('菜单绑定成功。请继续勾选操作权限（至少勾选「查询」），否则打开页面会提示没有操作权限。')
    await openBindPermission(roleId)
  } catch (e) {
    window.alert(e.message)
  } finally {
    saving.value = false
  }
}

async function openBindPermission(id) {
  const res = await getBindPermissionData(id)
  if (res.code !== 200) throw new Error(res.msg || '加载失败')
  bindRole.value = res.data.role || {}
  permissionList.value = res.data.permissionList || []
  checkedPermissionIds.value = [...(res.data.permissionIds || [])]
  view.value = 'bindPermission'
}

async function submitBindPermission() {
  if (!checkedPermissionIds.value.length) {
    window.alert('请至少选择一个权限')
    return
  }
  saving.value = true
  try {
    const res = await bindPermission({ id: bindRole.value.id, ids: checkedPermissionIds.value })
    if (res.code !== 200) throw new Error(res.msg || '绑定失败')
    window.alert(res.msg || '绑定成功')
    await loadList()
  } catch (e) {
    window.alert(e.message)
  } finally {
    saving.value = false
  }
}

onMounted(() => {
  loadList().catch((e) => window.alert(e.message))
})
</script>

<style scoped>
.bind-menu-form {
  max-width: 900px;
}

.bind-menu-form .role-name {
  line-height: 38px;
  color: #333;
  font-weight: 600;
  font-size: 14px;
}

.menu-tree {
  padding: 4px 0 8px;
  color: #555;
  font-size: 14px;
}

.menu-tree-set {
  margin-bottom: 2px;
}

.menu-tree-entry {
  display: flex;
  align-items: center;
  justify-content: flex-start;
  gap: 2px;
  min-height: 28px;
  line-height: 28px;
  white-space: nowrap;
}

.menu-tree-entry.is-child {
  padding-left: 20px;
  position: relative;
}

.menu-tree-spread {
  width: 16px;
  height: 16px;
  line-height: 14px;
  text-align: center;
  margin: 0 2px 0 0;
  color: #c0c4cc;
  border: 1px solid #d9d9d9;
  border-radius: 2px;
  font-size: 12px;
  cursor: pointer;
  flex: 0 0 16px;
  box-sizing: border-box;
}

.menu-tree-spread:hover {
  color: #009688;
  border-color: #009688;
}

.menu-tree-label {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  cursor: pointer;
  white-space: nowrap;
  flex: 0 0 auto;
  margin: 0;
}

/* 覆盖全局 form input 的 width:100% / padding，避免勾选框被撑开 */
.menu-tree-check,
.bind-menu-form .form-body .menu-tree-check {
  width: 14px !important;
  height: 14px !important;
  min-width: 14px !important;
  margin: 0 !important;
  padding: 0 !important;
  border: none !important;
  line-height: 14px !important;
  accent-color: #5fb878;
  flex: 0 0 14px;
  cursor: pointer;
  box-sizing: border-box;
}

.menu-tree-icon {
  color: #c2c2c2;
  font-size: 14px;
  width: 16px;
  margin: 0;
  flex: 0 0 16px;
}

.menu-tree-txt {
  color: #555;
  white-space: nowrap;
  margin: 0;
}

.menu-tree-pack {
  position: relative;
  margin-left: 8px;
  padding-left: 0;
  border-left: 1px dotted #d9d9d9;
}

.menu-tree-line {
  display: inline-block;
  width: 12px;
  height: 1px;
  border-top: 1px dotted #d9d9d9;
  margin-right: 2px;
  flex: 0 0 12px;
  vertical-align: middle;
}
</style>
