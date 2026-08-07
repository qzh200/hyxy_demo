<template>
  <div class="page-wrap">
    <template v-if="view === 'list'">
      <div class="breadcrumb">
        <a @click="loadList">机房告警管理</a><span>/</span>机房告警配置列表
      </div>
      <div class="toolbar">
        <button v-if="canQuery" class="btn btn-sm" @click="search">查询</button>
      </div>
      <table class="data-table">
        <thead>
          <tr>
            <th style="width:70px" class="sortable" @click="toggleSort('id')">主键{{ sortLabel('id') }}</th>
            <th>机房名称</th>
            <th class="sortable" @click="toggleSort('maxTemperature')">最大温度{{ sortLabel('maxTemperature') }}</th>
            <th class="sortable" @click="toggleSort('lowPower')">最低电压{{ sortLabel('lowPower') }}</th>
            <th>最大访问</th>
            <th class="sortable" @click="toggleSort('maxDisk')">最大存储{{ sortLabel('maxDisk') }}</th>
            <th class="sortable" @click="toggleSort('maxCpuUse')">cpu峰值{{ sortLabel('maxCpuUse') }}</th>
            <th style="width:120px">操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="row in list" :key="row.roomId">
            <td>{{ row.id ?? '-' }}</td>
            <td>{{ row.name }}</td>
            <td>{{ row.maxTemperature ?? '' }}</td>
            <td>{{ row.lowPower ?? '' }}</td>
            <td>{{ row.maxRequest ?? '' }}</td>
            <td>{{ row.maxDisk ?? '' }}</td>
            <td>{{ row.maxCpuUse ?? '' }}</td>
            <td>
              <div class="ops">
                <button v-if="canUpdate" class="btn btn-sm btn-warm" @click="openEdit(row.roomId)">告警配置</button>
              </div>
            </td>
          </tr>
          <tr v-if="!list.length">
            <td colspan="8" class="empty-tip">暂无数据</td>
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
        <a @click="backList">机房告警管理</a><span>/</span>告警配置
      </div>
      <form class="form-card" @submit.prevent="submitForm">
        <div class="form-item">
          <label class="form-label">机房名称</label>
          <div class="form-body">
            <input :value="roomName" readonly />
          </div>
        </div>
        <div class="form-item">
          <label class="form-label">最低电压（v）</label>
          <div class="form-body">
            <input v-model.trim="form.lowPower" required type="number" placeholder="请输入最低电压" />
          </div>
        </div>
        <div class="form-item">
          <label class="form-label">最大温度（C）</label>
          <div class="form-body">
            <input v-model.trim="form.maxTemperature" required type="number" placeholder="请输入最大温度" />
          </div>
        </div>
        <div class="form-item">
          <label class="form-label">最大存储（%）</label>
          <div class="form-body">
            <input v-model.trim="form.maxDisk" required type="number" placeholder="请输入最大存储" />
          </div>
        </div>
        <div class="form-item">
          <label class="form-label">最大访问</label>
          <div class="form-body">
            <input v-model.trim="form.maxRequest" required type="number" placeholder="请输入最大访问" />
          </div>
        </div>
        <div class="form-item">
          <label class="form-label">cpu占用（%）</label>
          <div class="form-body">
            <input v-model.trim="form.maxCpuUse" required type="number" placeholder="请输入cpu占用" />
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
import { editItem, getEditData, getPage } from '@/api/room-warn'
import { hasPermission } from '@/utils/permission'
import { applySortToggle, sortArrow } from '@/utils/table-sort'

const canQuery = computed(() => hasPermission('permission:query'))
const canUpdate = computed(() => hasPermission('permission:update'))

const view = ref('list')
const list = ref([])
const total = ref(0)
const saving = ref(false)
const roomName = ref('')
const query = reactive({ pno: 1, psize: 10, sortField: 'id', sortType: 'asc' })
const form = reactive({
  id: null,
  roomId: null,
  lowPower: '',
  maxTemperature: '',
  maxDisk: '',
  maxRequest: '',
  maxCpuUse: ''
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

async function openEdit(roomId) {
  const res = await getEditData(roomId)
  if (res.code !== 200) throw new Error(res.msg || '加载失败')
  roomName.value = res.data.room?.name || ''
  const w = res.data.roomWarn || {}
  form.id = w.id
  form.roomId = w.roomId
  form.lowPower = w.lowPower ?? ''
  form.maxTemperature = w.maxTemperature ?? ''
  form.maxDisk = w.maxDisk ?? ''
  form.maxRequest = w.maxRequest ?? ''
  form.maxCpuUse = w.maxCpuUse ?? ''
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
      roomId: form.roomId,
      lowPower: Number(form.lowPower),
      maxTemperature: Number(form.maxTemperature),
      maxDisk: Number(form.maxDisk),
      maxRequest: Number(form.maxRequest),
      maxCpuUse: Number(form.maxCpuUse)
    }
    const res = await editItem(payload)
    if (res.code !== 200) throw new Error(res.msg || '保存失败')
    window.alert(res.msg || '保存成功')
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
