<template>
  <div class="page-wrap">
    <template v-if="view === 'list'">
      <div class="breadcrumb">
        <a @click="loadList">环境检测器模拟</a><span>/</span>环境数据列表
      </div>
      <div class="toolbar">
        <select v-model="query.roomId">
          <option value="">全部机房</option>
          <option v-for="r in rooms" :key="r.id" :value="r.id">{{ r.name }}</option>
        </select>
        <button v-if="canQuery" class="btn btn-sm" @click="search">查询</button>
        <button v-if="canInsert" class="btn btn-sm btn-warm" @click="openAdd">模拟上报</button>
      </div>
      <table class="data-table">
        <thead>
          <tr>
            <th style="width:70px" class="sortable" @click="toggleSort('id')">主键{{ sortLabel('id') }}</th>
            <th>机房区域</th>
            <th>机房名称</th>
            <th>温度(C)</th>
            <th>电压(V)</th>
            <th>存储(%)</th>
            <th>访问量</th>
            <th>CPU(%)</th>
            <th class="sortable" @click="toggleSort('collectTime')">采集时间{{ sortLabel('collectTime') }}</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="row in list" :key="row.id">
            <td>{{ row.id }}</td>
            <td>{{ row.areaName || '-' }}</td>
            <td>{{ row.roomName || '-' }}</td>
            <td>{{ row.temperature ?? '-' }}</td>
            <td>{{ row.power ?? '-' }}</td>
            <td>{{ row.diskUse ?? '-' }}</td>
            <td>{{ row.requestCount ?? '-' }}</td>
            <td>{{ row.cpuUse ?? '-' }}</td>
            <td>{{ row.collectTime || '-' }}</td>
          </tr>
          <tr v-if="!list.length">
            <td colspan="9" class="empty-tip">暂无数据，请点击「模拟上报」</td>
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
        <a @click="backList">环境检测器模拟</a><span>/</span>模拟传感器上报
      </div>
      <form class="form-card" @submit.prevent="submitForm">
        <div class="form-item">
          <label class="form-label">机房</label>
          <div class="form-body">
            <select v-model="form.roomId" required>
              <option disabled value="">请选择机房</option>
              <option v-for="r in rooms" :key="r.id" :value="r.id">{{ r.name }}</option>
            </select>
          </div>
        </div>
        <div class="form-item">
          <label class="form-label">温度（C）</label>
          <div class="form-body">
            <input v-model.number="form.temperature" required type="number" step="0.1" placeholder="例如 35" />
          </div>
        </div>
        <div class="form-item">
          <label class="form-label">电压（V）</label>
          <div class="form-body">
            <input v-model.number="form.power" required type="number" step="0.1" placeholder="例如 220" />
          </div>
        </div>
        <div class="form-item">
          <label class="form-label">存储占用（%）</label>
          <div class="form-body">
            <input v-model.number="form.diskUse" required type="number" step="0.1" placeholder="例如 80" />
          </div>
        </div>
        <div class="form-item">
          <label class="form-label">访问量</label>
          <div class="form-body">
            <input v-model.number="form.requestCount" required type="number" placeholder="例如 1000" />
          </div>
        </div>
        <div class="form-item">
          <label class="form-label">CPU占用（%）</label>
          <div class="form-body">
            <input v-model.number="form.cpuUse" required type="number" step="0.1" placeholder="例如 90" />
          </div>
        </div>
        <div class="form-actions">
          <button class="btn" type="submit" :disabled="saving">立即上报</button>
          <button class="btn btn-warm" type="button" :disabled="saving" @click="fillOverThreshold">填入超阈值示例</button>
          <button class="btn btn-default" type="button" @click="backList">返回</button>
        </div>
      </form>
    </template>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { addItem, getOptions, getPage } from '@/api/room-env'
import { hasPermission } from '@/utils/permission'
import { applySortToggle, sortArrow } from '@/utils/table-sort'

const canQuery = computed(() => hasPermission('permission:query'))
const canInsert = computed(() => hasPermission('permission:insert'))

const view = ref('list')
const list = ref([])
const rooms = ref([])
const total = ref(0)
const saving = ref(false)
const query = reactive({ pno: 1, psize: 10, roomId: '', sortField: 'collectTime', sortType: 'desc' })
const form = reactive({
  roomId: '',
  temperature: 28,
  power: 220,
  diskUse: 60,
  requestCount: 100,
  cpuUse: 50
})

const pages = computed(() => Math.ceil(total.value / query.psize) || 1)

function sortLabel(field) {
  return sortArrow(query, field)
}

function toggleSort(field) {
  applySortToggle(query, field)
  loadList().catch((e) => window.alert(e.message))
}

async function loadRooms() {
  const res = await getOptions()
  if (res.code !== 200) throw new Error(res.msg || '机房列表加载失败')
  rooms.value = res.data?.roomList || []
}

async function loadList() {
  view.value = 'list'
  const params = {
    ...query,
    roomId: query.roomId === '' ? undefined : Number(query.roomId)
  }
  const res = await getPage(params)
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
  form.roomId = rooms.value[0]?.id || ''
  form.temperature = 28
  form.power = 220
  form.diskUse = 60
  form.requestCount = 100
  form.cpuUse = 50
  view.value = 'add'
}

function fillOverThreshold() {
  form.temperature = 80
  form.power = 1
  form.diskUse = 99
  form.requestCount = 999999
  form.cpuUse = 99
}

function backList() {
  loadList().catch((e) => window.alert(e.message))
}

async function submitForm() {
  saving.value = true
  try {
    const payload = {
      roomId: Number(form.roomId),
      temperature: Number(form.temperature),
      power: Number(form.power),
      diskUse: Number(form.diskUse),
      requestCount: Number(form.requestCount),
      cpuUse: Number(form.cpuUse)
    }
    const res = await addItem(payload)
    if (res.code !== 200) throw new Error(res.msg || '上报失败')
    window.alert(res.msg || '上报成功')
    await loadList()
  } catch (e) {
    window.alert(e.message)
  } finally {
    saving.value = false
  }
}

onMounted(async () => {
  try {
    await loadRooms()
    await loadList()
  } catch (e) {
    window.alert(e.message)
  }
})
</script>
