<template>
  <div class="page-wrap">
    <template v-if="view === 'list'">
      <div class="breadcrumb">
        <a @click="loadList">待办管理</a><span>/</span>待办列表
      </div>
      <div class="toolbar">
        <span class="label">工单状态</span>
        <select v-model="query.orderStatusId">
          <option value="">请选择</option>
          <option v-for="s in orderStatusList" :key="s.id" :value="s.id">{{ s.statusName }}</option>
        </select>
        <button v-if="canQuery" class="btn btn-sm" @click="search">查询</button>
      </div>
      <table class="data-table">
        <thead>
          <tr>
            <th style="width:70px" class="sortable" @click="toggleSort('id')">主键{{ sortLabel('id') }}</th>
            <th>故障描述</th>
            <th>故障设备</th>
            <th>发布人</th>
            <th>处理人</th>
            <th style="width:160px">处理时间</th>
            <th>处理状态</th>
            <th style="width:160px">工单时间</th>
            <th style="width:120px">操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="row in list" :key="row.id">
            <td>{{ row.id }}</td>
            <td>{{ row.description }}</td>
            <td>{{ row.equipmentName }}</td>
            <td>{{ row.publicUsername }}</td>
            <td>{{ row.targetUsername }}</td>
            <td>{{ row.handleTime || '' }}</td>
            <td>{{ row.orderStatusName }}</td>
            <td>{{ row.insertTime || '' }}</td>
            <td>
              <div class="ops">
                <button
                  v-if="canUpdate && row.orderStatusId == 1"
                  class="btn btn-sm btn-warm"
                  @click="openHandle(row.id)"
                >处理</button>
                <button
                  v-else-if="canUpdate || canQuery"
                  class="btn btn-sm btn-normal"
                  @click="openPreview(row.id)"
                >详情</button>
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
        <a @click="backList">待办管理</a><span>/</span>{{ view === 'handle' ? '处理待办' : '预览' }}
      </div>
      <form class="form-card" @submit.prevent="submitHandle">
        <div class="form-item">
          <label class="form-label">故障设备</label>
          <div class="form-body">
            <select v-model="form.equipmentId" disabled>
              <option v-for="e in equipmentList" :key="e.id" :value="e.id">{{ e.name }}</option>
            </select>
          </div>
        </div>
        <div class="form-item">
          <label class="form-label">故障描述</label>
          <div class="form-body">
            <textarea v-model="form.description" readonly></textarea>
          </div>
        </div>
        <div class="form-item">
          <label class="form-label">备注</label>
          <div class="form-body">
            <textarea v-model="form.remark" readonly></textarea>
          </div>
        </div>
        <div class="form-item">
          <label class="form-label">处理人</label>
          <div class="form-body">
            <select v-model="form.targetUserId" disabled>
              <option v-for="u in userList" :key="u.id" :value="u.id">{{ u.username }}</option>
            </select>
          </div>
        </div>
        <div class="form-item">
          <label class="form-label">故障时间</label>
          <div class="form-body">
            <input :value="form.problemTime" readonly />
          </div>
        </div>
        <div class="form-item">
          <label class="form-label">故障原因</label>
          <div class="form-body">
            <textarea
              v-model.trim="form.reason"
              placeholder="请输入故障原因"
              :readonly="view === 'preview'"
            ></textarea>
          </div>
        </div>
        <div class="form-item">
          <label class="form-label">处理结果</label>
          <div class="form-body">
            <textarea
              v-model.trim="form.handleResult"
              placeholder="请输入处理结果"
              :readonly="view === 'preview'"
            ></textarea>
          </div>
        </div>
        <div class="form-item">
          <label class="form-label">工单状态</label>
          <div class="form-body">
            <select v-model="form.orderStatusId" :disabled="view === 'preview'" :required="view === 'handle'">
              <option v-if="view === 'handle'" value="">请选择</option>
              <option v-for="s in orderStatusList" :key="s.id" :value="s.id">{{ s.statusName }}</option>
            </select>
          </div>
        </div>
        <div v-if="view === 'handle'" class="form-actions">
          <button class="btn" type="submit" :disabled="saving">立即提交</button>
          <button class="btn btn-default" type="button" @click="resetForm">重置</button>
        </div>
      </form>
    </template>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { editTodo, getOptions, getTodoDetail, getTodoPage } from '@/api/order'
import { hasPermission } from '@/utils/permission'
import { applySortToggle, sortArrow } from '@/utils/table-sort'

const canQuery = computed(() => hasPermission('permission:query'))
const canUpdate = computed(() => hasPermission('permission:update'))

const view = ref('list')
const list = ref([])
const total = ref(0)
const saving = ref(false)
const orderStatusList = ref([])
const equipmentList = ref([])
const userList = ref([])

const query = reactive({
  pno: 1,
  psize: 10,
  orderStatusId: 1,
  sortField: 'id',
  sortType: 'asc'
})

const form = reactive({
  id: null,
  equipmentId: '',
  description: '',
  remark: '',
  targetUserId: '',
  problemTime: '',
  reason: '',
  handleResult: '',
  orderStatusId: ''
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

function emptyToNull(v) {
  return v === '' || v === undefined ? null : v
}

async function loadStatusOptions() {
  const res = await getOptions()
  if (res.code !== 200) throw new Error(res.msg || '加载选项失败')
  orderStatusList.value = res.data?.orderStatusList || []
}

async function loadList() {
  view.value = 'list'
  const params = {
    ...query,
    orderStatusId: emptyToNull(query.orderStatusId)
  }
  const res = await getTodoPage(params)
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

async function fillDetail(id, mode) {
  const res = await getTodoDetail(id)
  if (res.code !== 200) throw new Error(res.msg || '加载失败')
  equipmentList.value = res.data?.equipmentList || []
  userList.value = res.data?.userList || []
  orderStatusList.value = res.data?.orderStatusList || []
  const order = res.data?.order || {}
  Object.assign(form, {
    id: order.id,
    equipmentId: order.equipmentId ?? '',
    description: order.description || '',
    remark: order.remark || '',
    targetUserId: order.targetUserId ?? '',
    problemTime: order.problemTime || '',
    reason: order.reason || '',
    handleResult: order.handleResult || '',
    orderStatusId: mode === 'handle' ? '' : (order.orderStatusId ?? '')
  })
  formBackup.value = { ...form }
  view.value = mode
}

async function openHandle(id) {
  await fillDetail(id, 'handle')
}

async function openPreview(id) {
  await fillDetail(id, 'preview')
}

function resetForm() {
  if (!formBackup.value) return
  Object.assign(form, formBackup.value)
}

function backList() {
  loadList().catch((e) => window.alert(e.message))
}

async function submitHandle() {
  saving.value = true
  try {
    const payload = {
      id: form.id,
      equipmentId: emptyToNull(form.equipmentId),
      description: form.description,
      remark: form.remark,
      targetUserId: emptyToNull(form.targetUserId),
      problemTime: form.problemTime || null,
      reason: form.reason,
      handleResult: form.handleResult,
      orderStatusId: emptyToNull(form.orderStatusId)
    }
    const res = await editTodo(payload)
    if (res.code !== 200) throw new Error(res.msg || '处理失败')
    window.alert(res.msg || '处理成功')
    await loadList()
  } catch (e) {
    window.alert(e.message)
  } finally {
    saving.value = false
  }
}

onMounted(() => {
  loadStatusOptions()
    .then(() => loadList())
    .catch((e) => window.alert(e.message))
})
</script>
