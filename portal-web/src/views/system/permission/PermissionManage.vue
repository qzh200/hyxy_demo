<template>
  <div class="page-wrap">
    <template v-if="view === 'list'">
      <div class="breadcrumb">
        <a @click="loadList">权限管理</a><span>/</span>权限列表
      </div>
      <div class="toolbar">
        <button v-if="canQuery" class="btn btn-sm" @click="loadList">查询</button>
        <button v-if="canInsert" class="btn btn-sm" @click="openAdd">添加</button>
      </div>
      <table class="data-table">
        <thead>
          <tr>
            <th style="width:80px" class="sortable" @click="toggleSort('id')">
              主键{{ sortLabel('id') }}
            </th>
            <th>权限名称</th>
            <th class="sortable" @click="toggleSort('permissionKey')">
              权限代码{{ sortLabel('permissionKey') }}
            </th>
            <th style="width:160px">操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="row in list" :key="row.id">
            <td>{{ row.id }}</td>
            <td>{{ row.permissionName }}</td>
            <td>{{ row.permissionKey }}</td>
            <td>
              <div class="ops">
                <button v-if="canUpdate" class="btn btn-sm btn-warm" @click="openEdit(row.id)">修改</button>
                <button v-if="canDelete" class="btn btn-sm btn-danger" @click="onDelete(row.id)">删除</button>
              </div>
            </td>
          </tr>
          <tr v-if="!list.length">
            <td colspan="4" class="empty-tip">暂无数据</td>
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

    <template v-else>
      <div class="breadcrumb">
        <a @click="backList">权限管理</a><span>/</span>{{ view === 'add' ? '权限新增' : '权限修改' }}
      </div>
      <form class="form-card" @submit.prevent="submitForm">
        <div class="form-item">
          <label class="form-label">权限名称</label>
          <div class="form-body">
            <input v-model.trim="form.permissionName" required placeholder="请输入权限名称" />
          </div>
        </div>
        <div class="form-item">
          <label class="form-label">权限代码</label>
          <div class="form-body">
            <input v-model.trim="form.permissionKey" required placeholder="请输入权限代码" />
          </div>
        </div>
        <div class="form-actions">
          <button class="btn" type="submit" :disabled="saving">立即提交</button>
          <button class="btn btn-default" type="button" @click="resetForm">重置</button>
        </div>
      </form>
    </template>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import {
  addPermission,
  deletePermission,
  editPermission,
  getPermissionDetail,
  getPermissionPage
} from '@/api/permission'
import { hasPermission } from '@/utils/permission'
import { applySortToggle, sortArrow } from '@/utils/table-sort'

const canQuery = computed(() => hasPermission('permission:query'))
const canInsert = computed(() => hasPermission('permission:insert'))
const canUpdate = computed(() => hasPermission('permission:update'))
const canDelete = computed(() => hasPermission('permission:delete'))

const view = ref('list')
const list = ref([])
const total = ref(0)
const saving = ref(false)
const query = reactive({
  pno: 1,
  psize: 10,
  sortField: 'id',
  sortType: 'asc'
})
const form = reactive({
  id: null,
  permissionName: '',
  permissionKey: ''
})
const formBackup = ref(null)

const pages = computed(() => Math.ceil(total.value / query.psize) || 1)

function sortLabel(field) {
  return sortArrow(query, field)
}

function toggleSort(field) {
  applySortToggle(query, field)
  loadList().catch((e) => window.alert(e.message))
}

async function loadList() {
  view.value = 'list'
  const res = await getPermissionPage({ ...query })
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
  form.permissionName = ''
  form.permissionKey = ''
  formBackup.value = { ...form }
  view.value = 'add'
}

async function openEdit(id) {
  const res = await getPermissionDetail(id)
  if (res.code !== 200) throw new Error(res.msg || '加载失败')
  form.id = res.data.id
  form.permissionName = res.data.permissionName || ''
  form.permissionKey = res.data.permissionKey || ''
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
    const payload = {
      id: form.id,
      permissionName: form.permissionName,
      permissionKey: form.permissionKey
    }
    const res = view.value === 'add' ? await addPermission(payload) : await editPermission(payload)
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
    const res = await deletePermission(id)
    if (res.code !== 200) throw new Error(res.msg || '删除失败')
    await loadList()
  } catch (e) {
    window.alert(e.message)
  }
}

onMounted(() => {
  loadList().catch((e) => window.alert(e.message))
})
</script>

<style scoped>
.sortable {
  cursor: pointer;
  user-select: none;
}
.sortable:hover {
  color: #009688;
}
</style>
