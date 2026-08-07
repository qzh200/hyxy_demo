<template>
  <div class="page-wrap">
    <template v-if="view === 'list'">
      <div class="breadcrumb">
        <a @click="reloadCurrent">部门员工管理</a><span>/</span>部门用户列表
      </div>
      <div class="toolbar">
        <span class="label">用户名</span>
        <input v-model.trim="query.username" type="text" placeholder="请输入用户名" />
        <button v-if="canQuery" class="btn btn-sm" @click="search">查询</button>
      </div>
      <table class="data-table">
        <thead>
          <tr>
            <th style="width:80px">主键</th>
            <th>用户名</th>
            <th>角色名称</th>
            <th>部门名称</th>
            <th>昵称</th>
            <th style="width:120px">操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="row in list" :key="row.id">
            <td>{{ row.id }}</td>
            <td>{{ row.username }}</td>
            <td>{{ row.roleName }}</td>
            <td>{{ row.deptName || '-' }}</td>
            <td>{{ row.nickname }}</td>
            <td>
              <div class="ops">
                <button v-if="canUpdate" class="btn btn-sm btn-warm" @click="openBind(row.id)">
                  关联部门
                </button>
              </div>
            </td>
          </tr>
          <tr v-if="!list.length">
            <td colspan="6" class="empty-tip">暂无数据</td>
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
        <a @click="backList">部门员工管理</a><span>/</span>关联部门
      </div>
      <form class="form-card" @submit.prevent="submitBind">
        <div class="form-item">
          <label class="form-label">账号</label>
          <div class="form-body">
            <input v-model="bindForm.username" readonly />
          </div>
        </div>
        <div class="form-item">
          <label class="form-label">部门</label>
          <div class="form-body dept-cascade">
            <select
              v-for="(level, index) in deptLevels"
              :key="index"
              v-model="level.selectedId"
              @change="onDeptChange(index)"
            >
              <option value="">请选择</option>
              <option
                v-for="opt in level.options"
                :key="opt.id"
                :value="opt.id"
              >
                {{ opt.name }}
              </option>
            </select>
          </div>
        </div>
        <div class="form-actions">
          <button class="btn" type="submit" :disabled="saving">立即提交</button>
          <button class="btn btn-default" type="button" @click="resetBind">重置</button>
        </div>
      </form>
    </template>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { getListByPid } from '@/api/dept'
import { bindDept, getDeptBindInfo, getUserPage } from '@/api/user'
import { hasPermission } from '@/utils/permission'

const canQuery = computed(() => hasPermission('permission:query'))
const canUpdate = computed(() => hasPermission('permission:update'))

const view = ref('list')
const list = ref([])
const total = ref(0)
const saving = ref(false)
const query = reactive({
  pno: 1,
  psize: 10,
  username: '',
  sortField: '',
  sortType: ''
})

const bindForm = reactive({
  id: null,
  username: '',
  deptId: null
})
const deptLevels = ref([])
const bindBackup = ref(null)

const pages = computed(() => Math.ceil(total.value / query.psize) || 1)

async function loadList() {
  view.value = 'list'
  const res = await getUserPage({ ...query })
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

function backList() {
  loadList().catch((e) => window.alert(e.message))
}

function findOption(options, id) {
  if (id === '' || id == null) return null
  const numId = Number(id)
  return (options || []).find((o) => Number(o.id) === numId) || null
}

async function onDeptChange(index) {
  const level = deptLevels.value[index]
  const selected = findOption(level.options, level.selectedId)
  // 截断后续层级
  deptLevels.value = deptLevels.value.slice(0, index + 1)
  if (!selected) return
  // 允许下级则继续拉取子部门
  if (Number(selected.isLeaf) === 0) {
    const res = await getListByPid(selected.id)
    if (res.code !== 200) throw new Error(res.msg || '加载子部门失败')
    const children = res.data || []
    if (children.length) {
      deptLevels.value.push({ selectedId: '', options: children })
    }
  }
}

function currentDeptId() {
  for (let i = deptLevels.value.length - 1; i >= 0; i--) {
    const sid = deptLevels.value[i].selectedId
    if (sid !== '' && sid != null) return Number(sid)
  }
  return null
}

async function openBind(id) {
  const res = await getDeptBindInfo(id)
  if (res.code !== 200) throw new Error(res.msg || '加载失败')
  const { user, levels } = res.data || {}
  bindForm.id = user.id
  bindForm.username = user.username || ''
  bindForm.deptId = user.deptId
  deptLevels.value = (levels || []).map((lv) => ({
    selectedId: lv.selectedId == null ? '' : lv.selectedId,
    options: lv.options || []
  }))
  if (!deptLevels.value.length) {
    const rootRes = await getListByPid(-1)
    if (rootRes.code !== 200) throw new Error(rootRes.msg || '加载部门失败')
    deptLevels.value = [{ selectedId: '', options: rootRes.data || [] }]
  }
  bindBackup.value = {
    id: bindForm.id,
    username: bindForm.username,
    deptId: bindForm.deptId,
    levels: deptLevels.value.map((lv) => ({
      selectedId: lv.selectedId,
      options: [...lv.options]
    }))
  }
  view.value = 'bind'
}

function resetBind() {
  if (!bindBackup.value) return
  bindForm.id = bindBackup.value.id
  bindForm.username = bindBackup.value.username
  bindForm.deptId = bindBackup.value.deptId
  deptLevels.value = bindBackup.value.levels.map((lv) => ({
    selectedId: lv.selectedId,
    options: [...lv.options]
  }))
}

async function submitBind() {
  const deptId = currentDeptId()
  if (!deptId) {
    window.alert('请至少选择一个部门')
    return
  }
  saving.value = true
  try {
    const res = await bindDept({ id: bindForm.id, deptId })
    if (res.code !== 200) throw new Error(res.msg || '关联失败')
    window.alert(res.msg || '关联成功')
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
.dept-cascade {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  align-items: center;
}
.dept-cascade select {
  min-width: 160px;
}
</style>
