<template>
  <div class="page-wrap">
    <div class="breadcrumb">
      <a @click="loadList">告警记录查询</a><span>/</span>语音拨打记录
    </div>
    <div class="toolbar">
      <input v-model.trim="query.roomName" placeholder="机房名称" />
      <input v-model.trim="query.warnParam" placeholder="报警参数" />
      <input v-model.trim="query.phone" placeholder="手机号" />
      <select v-model="query.callStatus">
        <option value="">全部状态</option>
        <option value="1">成功</option>
        <option value="2">模拟成功</option>
        <option value="0">失败</option>
      </select>
      <input v-model="query.beginTime" type="datetime-local" title="开始时间" />
      <input v-model="query.endTime" type="datetime-local" title="结束时间" />
      <button v-if="canQuery" class="btn btn-sm" @click="search">查询</button>
    </div>
    <table class="data-table">
      <thead>
        <tr>
          <th style="width:70px" class="sortable" @click="toggleSort('id')">主键{{ sortLabel('id') }}</th>
          <th>机房区域</th>
          <th>机房名称</th>
          <th>报警参数</th>
          <th>超出值</th>
          <th>阈值</th>
          <th>手机号</th>
          <th>拨打状态</th>
          <th class="sortable" @click="toggleSort('callTime')">拨打时间{{ sortLabel('callTime') }}</th>
          <th>语音内容</th>
        </tr>
      </thead>
      <tbody>
        <tr v-for="row in list" :key="row.id">
          <td>{{ row.id }}</td>
          <td>{{ row.areaName || '-' }}</td>
          <td>{{ row.roomName || '-' }}</td>
          <td>{{ row.warnParam || '-' }}</td>
          <td>{{ row.exceedValue || '-' }}</td>
          <td>{{ row.thresholdValue || '-' }}</td>
          <td>{{ row.phone || '-' }}</td>
          <td>{{ statusText(row.callStatus) }}</td>
          <td>{{ row.callTime || '-' }}</td>
          <td class="voice-cell" :title="row.voiceContent">{{ row.voiceContent || '-' }}</td>
        </tr>
        <tr v-if="!list.length">
          <td colspan="10" class="empty-tip">暂无数据</td>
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
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { getRecordPage } from '@/api/room-alarm'
import { hasPermission } from '@/utils/permission'
import { applySortToggle, sortArrow } from '@/utils/table-sort'

const canQuery = computed(() => hasPermission('permission:query'))

const list = ref([])
const total = ref(0)
const query = reactive({
  pno: 1,
  psize: 10,
  roomName: '',
  warnParam: '',
  phone: '',
  callStatus: '',
  beginTime: '',
  endTime: '',
  sortField: 'callTime',
  sortType: 'desc'
})

const pages = computed(() => Math.ceil(total.value / query.psize) || 1)

function sortLabel(field) {
  return sortArrow(query, field)
}

function toggleSort(field) {
  applySortToggle(query, field)
  loadList().catch((e) => window.alert(e.message))
}

function statusText(status) {
  if (status === 1) return '成功'
  if (status === 2) return '模拟成功'
  return '失败'
}

function toApiTime(localValue) {
  if (!localValue) return ''
  return localValue.replace('T', ' ') + ':00'
}

async function loadList() {
  const params = {
    ...query,
    callStatus: query.callStatus === '' ? undefined : Number(query.callStatus),
    beginTime: toApiTime(query.beginTime),
    endTime: toApiTime(query.endTime)
  }
  const res = await getRecordPage(params)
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

onMounted(() => {
  loadList().catch((e) => window.alert(e.message))
})
</script>

<style scoped>
.voice-cell {
  max-width: 280px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.toolbar input,
.toolbar select {
  margin-right: 8px;
  margin-bottom: 6px;
}
</style>
