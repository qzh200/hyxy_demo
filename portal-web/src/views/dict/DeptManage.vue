<template>
  <div class="page-wrap">
    <template v-if="view === 'list'">
      <div class="breadcrumb">
        <a @click="reloadCurrent">部门维护</a><span>/</span>部门列表
      </div>
      <div class="toolbar">
        <span class="label">名称</span>
        <input v-model.trim="query.name" type="text" placeholder="请输入部门名称" />
        <button v-if="canQuery" class="btn btn-sm" @click="search">查询</button>
        <button
          v-if="canInsert"
          class="btn btn-sm"
          @click="openAdd().catch((e) => window.alert(e.message))"
        >
          新增
        </button>
        <button v-if="pid !== -1" class="btn btn-sm btn-default" @click="goParent">返回上级</button>
      </div>
      <table class="data-table">
        <thead>
          <tr>
            <th style="width:100px" class="sortable" @click="toggleSort('id')">
              主键{{ sortLabel('id') }}
            </th>
            <th>部门名称</th>
            <th style="width:100px">部门图标</th>
            <th style="width:280px">操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="row in list" :key="row.id">
            <td>{{ row.id }}</td>
            <td>{{ row.name }}</td>
            <td><i v-if="row.icon" class="layui-icon" :class="row.icon"></i></td>
            <td>
              <div class="ops">
                <button
                  v-if="canQuery && row.isLeaf === 0"
                  class="btn btn-sm btn-primary-outline"
                  @click="openChildren(row.id)"
                >
                  子部门列表
                </button>
                <button
                  v-if="canUpdate"
                  class="btn btn-sm btn-warm"
                  @click="openEdit(row.id).catch((e) => window.alert(e.message))"
                >
                  修改
                </button>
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
        <a @click="backList">部门维护</a><span>/</span>{{ view === 'add' ? '部门新增' : '部门修改' }}
      </div>
      <form class="form-card" @submit.prevent="submitForm">
        <div class="form-item">
          <label class="form-label">部门名称</label>
          <div class="form-body">
            <input v-model.trim="form.name" required placeholder="请输入部门名称" />
          </div>
        </div>
        <div class="form-item">
          <label class="form-label">允许下级</label>
          <div class="form-body radio-row">
            <label><input v-model.number="form.isLeaf" type="radio" :value="0" /> 允许</label>
            <label><input v-model.number="form.isLeaf" type="radio" :value="1" /> 不允许</label>
          </div>
        </div>
        <div class="form-item">
          <label class="form-label">部门图标</label>
          <div class="form-body">
            <select v-model="form.icon" required>
              <option value="">请选择</option>
              <option v-for="icon in iconList" :key="icon" :value="icon">{{ icon }}</option>
            </select>
            <div v-if="form.icon" style="margin-top:8px">
              预览：<i class="layui-icon" :class="form.icon"></i>
            </div>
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
import { addItem, deleteItem, editItem, getDetail, getIcons, getPage } from '@/api/dept'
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
const pid = ref(-1)
const pidStack = ref([])
const iconList = ref([])
const query = reactive({
  pno: 1,
  psize: 10,
  name: '',
  sortField: 'id',
  sortType: 'asc'
})
const form = reactive({
  id: null,
  pid: -1,
  name: '',
  isLeaf: 1,
  icon: ''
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
  const res = await getPage({
    ...query,
    pid: pid.value
  })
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

function reloadCurrent() {
  loadList().catch((e) => window.alert(e.message))
}

function openChildren(childPid) {
  pidStack.value.push(pid.value)
  pid.value = childPid
  query.pno = 1
  query.name = ''
  loadList().catch((e) => window.alert(e.message))
}

function goParent() {
  if (!pidStack.value.length) {
    pid.value = -1
  } else {
    pid.value = pidStack.value.pop()
  }
  query.pno = 1
  loadList().catch((e) => window.alert(e.message))
}

async function ensureIcons() {
  if (iconList.value.length) return
  const res = await getIcons()
  if (res.code !== 200) throw new Error(res.msg || '加载图标失败')
  iconList.value = res.data || []
}

async function openAdd() {
  await ensureIcons()
  form.id = null
  form.pid = pid.value
  form.name = ''
  form.isLeaf = 1
  form.icon = ''
  formBackup.value = { ...form }
  view.value = 'add'
}

async function openEdit(id) {
  await ensureIcons()
  const res = await getDetail(id)
  if (res.code !== 200) throw new Error(res.msg || '加载失败')
  form.id = res.data.id
  form.pid = res.data.pid
  form.name = res.data.name || ''
  form.isLeaf = res.data.isLeaf
  form.icon = res.data.icon || ''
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
  if (form.isLeaf !== 0 && form.isLeaf !== 1) {
    window.alert('请选择是否允许下级')
    return
  }
  saving.value = true
  try {
    const payload = {
      id: form.id,
      pid: form.pid,
      name: form.name,
      isLeaf: form.isLeaf,
      icon: form.icon
    }
    const res = view.value === 'add' ? await addItem(payload) : await editItem(payload)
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
  if (!window.confirm('正在删除当前数据是否继续?')) return
  try {
    const res = await deleteItem(id)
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
.radio-row {
  display: flex;
  flex-wrap: wrap;
  gap: 20px;
  align-items: center;
  min-height: 38px;
}
.radio-row label {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  white-space: nowrap;
  width: auto;
  line-height: 1.4;
  cursor: pointer;
  font-size: 14px;
  color: #333;
}
.radio-row input[type='radio'] {
  width: 16px;
  height: 16px;
  flex-shrink: 0;
  margin: 0;
  cursor: pointer;
}
</style>
