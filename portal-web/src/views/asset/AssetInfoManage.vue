<template>
  <div class="page-wrap">
    <template v-if="view === 'list'">
      <div class="breadcrumb">
        <a @click="loadList">资产信息管理</a><span>/</span>列表
      </div>
      <div class="toolbar">
        <span class="label">名称</span>
        <input v-model.trim="query.assetName" type="text" placeholder="请输入资产名称" />
        <span class="label">编号</span>
        <input v-model.trim="query.assetNo" type="text" placeholder="请输入资产编号" />
        <span class="label">类型</span>
        <select v-model="query.assetTypeId">
          <option value="">全部</option>
          <option v-for="t in typeList" :key="t.id" :value="t.id">{{ t.assetTypeName }}</option>
        </select>
        <span class="label">状态</span>
        <select v-model="query.assetStatusId">
          <option value="">全部</option>
          <option v-for="s in statusList" :key="s.id" :value="s.id">{{ s.assetStatusName }}</option>
        </select>
        <button v-if="canQuery" class="btn btn-sm" @click="search">查询</button>
        <button v-if="canInsert" class="btn btn-sm" @click="openAdd">新增</button>
      </div>
      <table class="data-table">
        <thead>
          <tr>
            <th style="width:70px" class="sortable" @click="toggleSort('id')">主键{{ sortLabel('id') }}</th>
            <th>资产名称</th>
            <th>资产编号</th>
            <th>资产类型</th>
            <th>资产状态</th>
            <th>所属部门</th>
            <th>价值</th>
            <th style="width:160px" class="sortable" @click="toggleSort('buyTime')">购入时间{{ sortLabel('buyTime') }}</th>
            <th style="width:160px">操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="row in list" :key="row.id">
            <td>{{ row.id }}</td>
            <td>{{ row.assetName }}</td>
            <td>{{ row.assetNo }}</td>
            <td>{{ row.assetTypeName }}</td>
            <td>{{ row.assetStatusName }}</td>
            <td>{{ row.deptName }}</td>
            <td>{{ row.price ?? '' }}</td>
            <td>{{ row.buyTime || '' }}</td>
            <td>
              <div class="ops">
                <button v-if="canUpdate" class="btn btn-sm btn-warm" @click="openEdit(row.id).catch((e) => window.alert(e.message))">修改</button>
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
        <a @click="backList">资产信息管理</a><span>/</span>{{ view === 'add' ? '新增' : '修改' }}
      </div>
      <form class="form-card" @submit.prevent="submitForm">
        <div class="form-item">
          <label class="form-label">资产名称</label>
          <div class="form-body">
            <input v-model.trim="form.assetName" required placeholder="请输入资产名称" />
          </div>
        </div>
        <div class="form-item">
          <label class="form-label">资产编号</label>
          <div class="form-body">
            <input v-model.trim="form.assetNo" required placeholder="请输入资产编号" />
          </div>
        </div>
        <div class="form-item">
          <label class="form-label">资产类型</label>
          <div class="form-body">
            <select v-model="form.assetTypeId" required>
              <option value="">请选择</option>
              <option v-for="t in typeList" :key="t.id" :value="t.id">{{ t.assetTypeName }}</option>
            </select>
          </div>
        </div>
        <div class="form-item">
          <label class="form-label">资产状态</label>
          <div class="form-body">
            <select v-model="form.assetStatusId" required>
              <option value="">请选择</option>
              <option v-for="s in statusList" :key="s.id" :value="s.id">{{ s.assetStatusName }}</option>
            </select>
          </div>
        </div>
        <div class="form-item">
          <label class="form-label">所属部门</label>
          <div class="form-body dept-cascade">
            <select
              v-for="(level, index) in deptLevels"
              :key="index"
              v-model="level.selectedId"
              @change="onDeptChange(index).catch((e) => window.alert(e.message))"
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
        <div class="form-item">
          <label class="form-label">资产价值</label>
          <div class="form-body">
            <input v-model="form.price" type="number" step="0.01" min="0" placeholder="请输入资产价值" />
          </div>
        </div>
        <div class="form-item">
          <label class="form-label">购入时间</label>
          <div class="form-body">
            <input v-model="form.buyTime" type="datetime-local" />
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
import { computed, onMounted, reactive, ref } from 'vue'
import { addItem, deleteItem, editItem, getDetail, getOptions, getPage } from '@/api/asset-info'
import { getDetail as getDeptDetail, getListByPid } from '@/api/dept'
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
const typeList = ref([])
const statusList = ref([])
const deptLevels = ref([])

const query = reactive({
  pno: 1,
  psize: 10,
  assetName: '',
  assetNo: '',
  assetTypeId: '',
  assetStatusId: '',
  sortField: 'id',
  sortType: 'asc'
})

const form = reactive({
  id: null,
  assetName: '',
  assetNo: '',
  assetTypeId: '',
  assetStatusId: '',
  deptId: '',
  price: '',
  buyTime: '',
  remark: ''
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

/** datetime-local <-> 后端 yyyy-MM-dd HH:mm:ss */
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

function cloneLevels(levels) {
  return (levels || []).map((lv) => ({
    selectedId: lv.selectedId == null || lv.selectedId === '' ? '' : Number(lv.selectedId),
    options: (lv.options || []).map((o) => ({ ...o }))
  }))
}

function findOption(options, id) {
  if (id === '' || id == null) return null
  const numId = Number(id)
  return (options || []).find((o) => Number(o.id) === numId) || null
}

/** 当前选中的最深部门 id */
function currentDeptId() {
  for (let i = deptLevels.value.length - 1; i >= 0; i--) {
    const sid = deptLevels.value[i].selectedId
    if (sid !== '' && sid != null) return Number(sid)
  }
  return null
}

/** 若最末级非叶子，Ajax 追加下一级空下拉（新增/修改共用） */
async function appendNextDeptLevel() {
  const levels = deptLevels.value
  if (!levels.length) return
  const last = levels[levels.length - 1]
  const selected = findOption(last.options, last.selectedId)
  if (!selected || Number(selected.isLeaf) !== 0) return
  const res = await getListByPid(selected.id)
  if (res.code !== 200) throw new Error(res.msg || '加载子部门失败')
  const children = res.data || []
  if (children.length) {
    deptLevels.value.push({ selectedId: '', options: children })
  }
}

/** 选择部门后：截断下级，有子部门则 Ajax 追加下一级下拉 */
async function onDeptChange(index) {
  const level = deptLevels.value[index]
  const selected = findOption(level.options, level.selectedId)
  // 重新选择上级时清除下面的子部门下拉框
  deptLevels.value = deptLevels.value.slice(0, index + 1)
  form.deptId = currentDeptId() ?? ''
  if (!selected) return
  await appendNextDeptLevel()
}

async function initRootDeptLevels(rootList) {
  let options = rootList
  if (!options) {
    const res = await getListByPid(-1)
    if (res.code !== 200) throw new Error(res.msg || '加载部门失败')
    options = res.data || []
  }
  deptLevels.value = [{ selectedId: '', options }]
}

/** 按已保存部门 id 回溯父链，还原级联下拉（修改页） */
async function restoreDeptLevelsById(deptId) {
  if (deptId == null || deptId === '') {
    await initRootDeptLevels()
    return
  }
  const chain = []
  let cur = Number(deptId)
  for (let i = 0; i < 3 && cur != null && cur !== -1; i++) {
    const dRes = await getDeptDetail(cur)
    if (dRes.code !== 200 || !dRes.data) break
    chain.unshift(dRes.data)
    const p = dRes.data.pid
    if (p == null || Number(p) === -1) break
    cur = Number(p)
  }
  if (!chain.length) {
    await initRootDeptLevels()
    return
  }
  const rebuilt = []
  let parentId = -1
  for (const node of chain) {
    const res = await getListByPid(parentId)
    if (res.code !== 200) throw new Error(res.msg || '加载部门失败')
    rebuilt.push({
      selectedId: Number(node.id),
      options: res.data || []
    })
    parentId = Number(node.id)
  }
  deptLevels.value = rebuilt
  await appendNextDeptLevel()
}

async function loadOptions() {
  const res = await getOptions()
  if (res.code !== 200) throw new Error(res.msg || '加载选项失败')
  typeList.value = res.data?.typeList || []
  statusList.value = res.data?.statusList || []
  return res.data?.deptList || []
}

async function loadList() {
  view.value = 'list'
  const params = {
    ...query,
    assetTypeId: emptyToNull(query.assetTypeId),
    assetStatusId: emptyToNull(query.assetStatusId)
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

async function openAdd() {
  const rootDepts = await loadOptions()
  Object.assign(form, {
    id: null,
    assetName: '',
    assetNo: '',
    assetTypeId: '',
    assetStatusId: '',
    deptId: '',
    price: '',
    buyTime: '',
    remark: ''
  })
  await initRootDeptLevels(rootDepts)
  formBackup.value = {
    form: { ...form },
    levels: cloneLevels(deptLevels.value)
  }
  view.value = 'add'
}

async function openEdit(id) {
  const res = await getDetail(id)
  if (res.code !== 200) throw new Error(res.msg || '加载失败')
  typeList.value = res.data?.typeList || []
  statusList.value = res.data?.statusList || []
  const info = res.data?.info || {}
  Object.assign(form, {
    id: info.id,
    assetName: info.assetName || '',
    assetNo: info.assetNo || '',
    assetTypeId: info.assetTypeId ?? '',
    assetStatusId: info.assetStatusId ?? '',
    deptId: info.deptId ?? '',
    price: info.price ?? '',
    buyTime: toLocalInput(info.buyTime),
    remark: info.remark || ''
  })
  // 修改页同样级联：优先用后端 deptLevels，否则按 deptId 回溯还原
  const levels = res.data?.deptLevels
  if (levels?.length) {
    deptLevels.value = cloneLevels(levels)
    await appendNextDeptLevel()
  } else {
    await restoreDeptLevelsById(info.deptId)
  }
  form.deptId = currentDeptId() ?? ''
  formBackup.value = {
    form: { ...form },
    levels: cloneLevels(deptLevels.value)
  }
  view.value = 'edit'
}

function resetForm() {
  if (!formBackup.value) return
  Object.assign(form, formBackup.value.form)
  deptLevels.value = cloneLevels(formBackup.value.levels)
}

function backList() {
  loadList().catch((e) => window.alert(e.message))
}

async function submitForm() {
  saving.value = true
  try {
    const payload = {
      id: form.id,
      assetName: form.assetName,
      assetNo: form.assetNo,
      assetTypeId: emptyToNull(form.assetTypeId),
      assetStatusId: emptyToNull(form.assetStatusId),
      deptId: currentDeptId(),
      price: emptyToNull(form.price),
      buyTime: toServerTime(form.buyTime),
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
  Promise.all([loadOptions(), loadList()]).catch((e) => window.alert(e.message))
})
</script>

<style scoped>
.dept-cascade {
  display: flex;
  flex-direction: column;
  gap: 8px;
  align-items: flex-start;
}
.dept-cascade select {
  min-width: 200px;
}
</style>
