<template>
  <div class="page-wrap">
    <div class="breadcrumb">
      <a @click="search">日志管理</a><span>/</span>日志列表
    </div>
    <div class="toolbar">
      <span class="label">用户名</span>
      <input v-model.trim="query.username" type="text" placeholder="请输入用户名" />
      <span class="label">url</span>
      <input v-model.trim="query.url" type="text" placeholder="请输入url" />
      <span class="label">行为</span>
      <input v-model.trim="query.action" type="text" placeholder="请输入行为" />
      <span class="label">开始日期</span>
      <input v-model="query.beginTime" type="date" />
      <span class="label">结束日期</span>
      <input v-model="query.endTime" type="date" />
      <button v-if="canQuery" class="btn btn-sm" @click="search">查询</button>
    </div>
    <table class="data-table">
      <thead>
        <tr>
          <th style="width:70px">主键</th>
          <th style="width:100px">用户名</th>
          <th style="width:160px" class="sortable" @click="toggleSort">
            创建时间{{ sortLabel }}
          </th>
          <th>请求url</th>
          <th style="width:90px">请求方法</th>
          <th style="width:120px">请求行为</th>
          <th style="width:120px">请求ip</th>
          <th>请求数据</th>
        </tr>
      </thead>
      <tbody>
        <tr v-for="row in list" :key="row.id">
          <td>{{ row.id }}</td>
          <td>{{ row.username }}</td>
          <td>{{ row.time }}</td>
          <td class="cell-ellipsis" :title="row.url">{{ row.url }}</td>
          <td>{{ row.method }}</td>
          <td>{{ row.action }}</td>
          <td>{{ row.ip }}</td>
          <td class="cell-ellipsis" :title="row.request">{{ row.request }}</td>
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
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { getLogPage } from '@/api/log'
import { hasPermission } from '@/utils/permission'

const canQuery = computed(() => hasPermission('permission:query'))

const list = ref([])
const total = ref(0)
const query = reactive({
  pno: 1,
  psize: 10,
  username: '',
  url: '',
  action: '',
  beginTime: '',
  endTime: '',
  sortField: 'time',
  sortType: 'desc'
})

const pages = computed(() => Math.ceil(total.value / query.psize) || 1)
const sortLabel = computed(() => (query.sortType === 'asc' ? ' ↑' : ' ↓'))

function toggleSort() {
  query.sortField = 'time'
  query.sortType = query.sortType === 'desc' ? 'asc' : 'desc'
  loadList().catch((e) => window.alert(e.message))
}

async function loadList() {
  const res = await getLogPage({ ...query })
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
.sortable {
  cursor: pointer;
  user-select: none;
}
.sortable:hover {
  color: #009688;
}
.cell-ellipsis {
  max-width: 180px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.toolbar input[type='date'] {
  width: 150px;
}
</style>
