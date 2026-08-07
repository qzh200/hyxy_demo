<template>
  <div class="page-wrap">
    <template v-if="view === 'list'">
      <div class="breadcrumb">
        <a @click="loadList">资产使用管理</a><span>/</span>列表
      </div>
      <div class="toolbar">
        <span class="label">资产名称</span>
        <input v-model.trim="query.assetName" type="text" placeholder="请输入资产名称" />
        <span class="label">使用人</span>
        <input v-model.trim="query.userName" type="text" placeholder="用户名/昵称" />
        <button v-if="canQuery" class="btn btn-sm" @click="search">查询</button>
        <button v-if="canInsert" class="btn btn-sm" @click="openAdd">新增</button>
      </div>
      <table class="data-table">
        <thead>
          <tr>
            <th style="width:70px" class="sortable" @click="toggleSort('id')">主键{{ sortLabel('id') }}</th>
            <th>资产名称</th>
            <th>资产编号</th>
            <th>使用人</th>
            <th>使用部门</th>
            <th style="width:160px" class="sortable" @click="toggleSort('startTime')">开始时间{{ sortLabel('startTime') }}</th>
            <th style="width:160px">结束时间</th>
            <th>用途</th>
            <th style="width:160px">操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="row in list" :key="row.id">
            <td>{{ row.id }}</td>
            <td>{{ row.assetName }}</td>
            <td>{{ row.assetNo }}</td>
            <td>{{ row.nickname || row.userName }}</td>
            <td>{{ row.deptName }}</td>
            <td>{{ row.startTime || '' }}</td>
            <td>{{ row.endTime || '使用中' }}</td>
            <td>{{ row.purpose }}</td>
            <td>
              <div class="ops">
                <button v-if="canUpdate" class="btn btn-sm btn-warm" @click="openEdit(row.id)">修改</button>
                <button v-if="canDelete" class="btn btn-sm btn-danger" @click="onDelete(row.id)">删除</button>
              </div>
            </td>
          </tr>
          <tr v-if="!list.length">
            <td colspan="9" class="empty-tip">暂无数据</td>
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
        <a @click="backList">资产使用管理</a><span>/</span>{{ view === 'add' ? '新增' : '修改' }}
      </div>
      <form class="form-card" @submit.prevent="submitForm">
        <div class="form-item">
          <label class="form-label">资产</label>
          <div class="form-body">
            <select v-model="form.assetId" required @change="onAssetChange">
              <option value="">请选择</option>
              <option v-for="a in assetList" :key="a.id" :value="a.id">
                {{ a.assetName }}（{{ a.assetNo }}）
              </option>
            </select>
          </div>
        </div>
        <div class="form-item">
          <label class="form-label">使用人</label>
          <div class="form-body">
            <select v-model="form.userId" required :disabled="!form.assetId">
              <option value="">{{ form.assetId ? '请选择' : '请先选择资产' }}</option>
              <option v-for="u in filteredUserList" :key="u.id" :value="u.id">
                {{ u.nickname || u.username }}（{{ u.username }}）
              </option>
            </select>
          </div>
        </div>
        <div class="form-item">
          <label class="form-label">开始时间</label>
          <div class="form-body">
            <input v-model="form.startTime" type="datetime-local" required />
          </div>
        </div>
        <div class="form-item">
          <label class="form-label">结束时间</label>
          <div class="form-body">
            <input v-model="form.endTime" type="datetime-local" />
            <div class="form-tip">留空表示仍在使用中</div>
          </div>
        </div>
        <div class="form-item">
          <label class="form-label">用途</label>
          <div class="form-body">
            <input v-model.trim="form.purpose" placeholder="请输入用途" />
          </div>
        </div>
        <div class="form-item">
          <label class="form-label">备注</label>
          <div class="form-body">
            <textarea v-model.trim="form.remark" placeholder="请输入备注"></textarea>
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
import { computed, nextTick, onMounted, reactive, ref } from 'vue'
import { addItem, deleteItem, editItem, getDetail, getOptions, getPage } from '@/api/asset-usage'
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
const assetList = ref([])
const userList = ref([])

const query = reactive({
  pno: 1,
  psize: 10,
  assetName: '',
  userName: '',
  sortField: 'id',
  sortType: 'asc'
})

const form = reactive({
  id: null,
  assetId: '',
  userId: '',
  deptId: '',
  startTime: '',
  endTime: '',
  purpose: '',
  remark: ''
})
const formBackup = ref(null)

const pages = computed(() => Math.ceil(total.value / query.psize) || 1)

/** 使用人仅展示所选资产所属部门的员工 */
const filteredUserList = computed(() => {
  if (!form.assetId) return []
  const asset = assetList.value.find((a) => String(a.id) === String(form.assetId))
  if (asset?.deptId == null) return []
  return userList.value.filter((u) => String(u.deptId) === String(asset.deptId))
})

function sortLabel(field) {
  return sortArrow(query, field)
}

function toggleSort(field) {
  applySortToggle(query, field)
  loadList().catch((e) => window.alert(e.message))
}

function toLocalInput(val) {
  if (!val) return ''
  return String(val).replace(' ', 'T').slice(0, 16)
}

function toServerTime(val) {
  if (!val) return null
  return String(val).replace('T', ' ') + ':00'
}

function emptyToNull(v) {
  return v === '' || v === undefined ? null : v
}

function onAssetChange() {
  const asset = assetList.value.find((a) => String(a.id) === String(form.assetId))
  form.deptId = asset?.deptId ?? ''
  const valid = filteredUserList.value.some((u) => String(u.id) === String(form.userId))
  if (!valid) form.userId = ''
  if (form.assetId && !filteredUserList.value.length) {
    window.alert('资产所属部门没有员工')
  }
}

async function loadOptions() {
  const res = await getOptions()
  if (res.code !== 200) throw new Error(res.msg || '加载选项失败')
  assetList.value = res.data?.assetList || []
  userList.value = res.data?.userList || []
}

async function loadList() {
  view.value = 'list'
  const res = await getPage({ ...query })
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

async function openAdd() {
  await loadOptions()
  Object.assign(form, {
    id: null,
    assetId: '',
    userId: '',
    deptId: '',
    startTime: '',
    endTime: '',
    purpose: '',
    remark: ''
  })
  formBackup.value = { ...form }
  view.value = 'add'
}

async function openEdit(id) {
  view.value = 'edit'
  try {
    const res = await getDetail(id)
    if (res.code !== 200) throw new Error(res.msg || '加载失败')
    assetList.value = res.data?.assetList || []
    userList.value = res.data?.userList || []
    const usage = res.data?.usage || {}
    const asset = (res.data?.assetList || []).find((a) => String(a.id) === String(usage.assetId))
    Object.assign(form, {
      id: usage.id,
      assetId: usage.assetId ?? '',
      userId: usage.userId ?? '',
      deptId: asset?.deptId ?? usage.deptId ?? '',
      startTime: toLocalInput(usage.startTime),
      endTime: toLocalInput(usage.endTime),
      purpose: usage.purpose || '',
      remark: usage.remark || ''
    })
    formBackup.value = { ...form }
    await nextTick()
    // alert 会阻塞绘制，延后弹出，确保已停留在修改页
    if (form.assetId && !filteredUserList.value.length) {
      setTimeout(() => window.alert('资产所属部门没有员工'), 50)
    }
  } catch (e) {
    window.alert(e.message)
    view.value = 'list'
  }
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
    const asset = assetList.value.find((a) => String(a.id) === String(form.assetId))
    const payload = {
      id: form.id,
      assetId: emptyToNull(form.assetId),
      userId: emptyToNull(form.userId),
      deptId: emptyToNull(asset?.deptId ?? form.deptId),
      startTime: toServerTime(form.startTime),
      endTime: toServerTime(form.endTime),
      purpose: form.purpose,
      remark: form.remark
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
