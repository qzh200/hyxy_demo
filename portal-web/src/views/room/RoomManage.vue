<template>
  <div class="page-wrap">
    <template v-if="view === 'list'">
      <div class="breadcrumb">
        <a @click="loadList">机房管理</a><span>/</span>机房列表
      </div>
      <div class="toolbar">
        <span class="label">名称</span>
        <input v-model.trim="query.name" type="text" placeholder="请输入机房名称" />
        <span class="label">电话</span>
        <input v-model.trim="query.phone" type="text" placeholder="请输入责任人电话" />
        <span class="label">区域</span>
        <select v-model="query.areaId">
          <option value="">请选择</option>
          <option v-for="a in areaList" :key="a.id" :value="a.id">{{ a.areaName }}</option>
        </select>
        <button v-if="canQuery" class="btn btn-sm" @click="search">查询</button>
        <button v-if="canInsert" class="btn btn-sm" @click="openAdd">新增</button>
      </div>
      <table class="data-table">
        <thead>
          <tr>
            <th style="width:70px" class="sortable" @click="toggleSort('id')">主键{{ sortLabel('id') }}</th>
            <th>机房名称</th>
            <th>机房区域</th>
            <th>责任人</th>
            <th>责任人电话</th>
            <th>机房状态</th>
            <th>机房面积</th>
            <th>备注</th>
            <th style="width:360px">操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="row in list" :key="row.id">
            <td>{{ row.id }}</td>
            <td>{{ row.name }}</td>
            <td>{{ row.areaName }}</td>
            <td>{{ row.username }}</td>
            <td>{{ row.phone }}</td>
            <td>
              <span v-if="row.status === 0" class="badge badge-orange">待开放</span>
              <span v-else-if="row.status === 1" class="badge badge-green">运行中</span>
              <span v-else-if="row.status === 2" class="badge badge-gray">已关闭</span>
              <span v-else>-</span>
            </td>
            <td>{{ row.size ?? '' }}</td>
            <td>{{ row.remark }}</td>
            <td>
              <div class="ops">
                <button v-if="canUpdate" class="btn btn-sm btn-warm" @click="openEdit(row.id)">修改</button>
                <button v-if="canDelete" class="btn btn-sm btn-danger" @click="onDelete(row.id)">删除</button>
                <button v-if="canUpdate" class="btn btn-sm" @click="openBindUser(row.id)">关联责任人</button>
                <button v-if="canUpdate" class="btn btn-sm btn-default" @click="openSetStatus(row.id)">设置状态</button>
                <button v-if="canUpdate" class="btn btn-sm btn-default" @click="openEquipList(row.id)">设备管理</button>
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

    <template v-else-if="view === 'bindUser'">
      <div class="breadcrumb">
        <a @click="backList">机房管理</a><span>/</span>关联责任人
      </div>
      <form class="form-card" @submit.prevent="submitBindUser">
        <div class="form-item">
          <label class="form-label">机房名称</label>
          <div class="form-body">
            <input :value="form.name" readonly />
          </div>
        </div>
        <div class="form-item">
          <label class="form-label">责任人</label>
          <div class="form-body">
            <select v-model="form.userId" required>
              <option value="">请选择</option>
              <option v-for="u in userList" :key="u.id" :value="u.id">{{ u.username }}</option>
            </select>
          </div>
        </div>
        <div class="form-item">
          <label class="form-label">手机号码</label>
          <div class="form-body">
            <input v-model.trim="form.phone" required placeholder="请输入手机号码" />
          </div>
        </div>
        <div class="form-actions">
          <button class="btn" type="submit" :disabled="saving">立即提交</button>
          <button class="btn btn-default" type="button" @click="resetForm">重置</button>
        </div>
      </form>
    </template>

    <template v-else-if="view === 'setStatus'">
      <div class="breadcrumb">
        <a @click="backList">机房管理</a><span>/</span>设置状态
      </div>
      <form class="form-card" @submit.prevent="submitStatus">
        <div class="form-item">
          <label class="form-label">机房名称</label>
          <div class="form-body">
            <input :value="form.name" readonly />
          </div>
        </div>
        <div class="form-item">
          <label class="form-label">机房状态</label>
          <div class="form-body">
            <select v-model="form.status" required>
              <option value="">请选择</option>
              <option :value="0">待开放</option>
              <option :value="1">运行中</option>
              <option :value="2">已关闭</option>
            </select>
          </div>
        </div>
        <div class="form-actions">
          <button class="btn" type="submit" :disabled="saving">立即提交</button>
          <button class="btn btn-default" type="button" @click="resetForm">重置</button>
        </div>
      </form>
    </template>

    <template v-else-if="view === 'equipList'">
      <div class="breadcrumb">
        <a @click="backList">机房管理</a><span>/</span>机房设备列表
      </div>
      <div class="toolbar">
        <span class="label">设备名称</span>
        <input v-model.trim="equipQuery.name" type="text" placeholder="请输入设备名称" />
        <button v-if="canQuery" class="btn btn-sm" @click="searchEquip">查询</button>
        <button v-if="canInsert" class="btn btn-sm" @click="openEquipAdd">新增设备</button>
      </div>
      <table class="data-table">
        <thead>
          <tr>
            <th style="width:70px">主键</th>
            <th>设备名称</th>
            <th style="width:80px">设备图片</th>
            <th>设备品牌</th>
            <th>设备编号</th>
            <th>创建时间</th>
            <th>描述</th>
            <th>设备状态</th>
            <th>所属机房</th>
            <th>厂家</th>
            <th>备注</th>
            <th style="width:120px">操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="row in equipList" :key="row.id">
            <td>{{ row.id }}</td>
            <td>{{ row.name }}</td>
            <td>
              <button type="button" class="btn btn-sm" @click="previewImg(row.img)">预览</button>
            </td>
            <td>{{ row.brandName }}</td>
            <td>{{ row.equipmentNo }}</td>
            <td>{{ row.insertTime || '' }}</td>
            <td>{{ row.description }}</td>
            <td>{{ row.statusName }}</td>
            <td>{{ row.roomName }}</td>
            <td>{{ row.factory }}</td>
            <td>{{ row.remark }}</td>
            <td>
              <div class="ops">
                <button v-if="canDelete" class="btn btn-sm btn-danger" @click="onUnbindEquip(row.id)">删除设备</button>
              </div>
            </td>
          </tr>
          <tr v-if="!equipList.length">
            <td colspan="12" class="empty-tip">暂无数据</td>
          </tr>
        </tbody>
      </table>
      <div class="pager">
        <span>共 {{ equipTotal }} 条</span>
        <button class="btn btn-sm btn-default" :disabled="equipQuery.pno <= 1" @click="changeEquipPage(equipQuery.pno - 1)">上一页</button>
        <span>{{ equipQuery.pno }} / {{ equipPages || 1 }}</span>
        <button class="btn btn-sm btn-default" :disabled="equipQuery.pno >= equipPages" @click="changeEquipPage(equipQuery.pno + 1)">下一页</button>
      </div>
    </template>

    <template v-else-if="view === 'equipAdd'">
      <div class="breadcrumb">
        <a @click="openEquipList(currentRoomId)">机房设备管理</a><span>/</span>添加机房设备
      </div>
      <form class="form-card" @submit.prevent="submitEquipAdd">
        <div class="form-item">
          <label class="form-label">机房名称</label>
          <div class="form-body">
            <input :value="form.name" readonly />
          </div>
        </div>
        <div class="form-item">
          <label class="form-label">设备列表</label>
          <div class="form-body">
            <select v-model="bindEquipId" required>
              <option value="">请选择</option>
              <option v-for="e in unboundList" :key="e.id" :value="e.id">{{ e.name }}</option>
            </select>
          </div>
        </div>
        <div class="form-actions">
          <button class="btn" type="submit" :disabled="saving">立即提交</button>
          <button class="btn btn-default" type="button" @click="bindEquipId = ''">重置</button>
        </div>
      </form>
    </template>

    <template v-else>
      <div class="breadcrumb">
        <a @click="backList">机房管理</a><span>/</span>{{ view === 'add' ? '新增机房' : '修改机房' }}
      </div>
      <form class="form-card" @submit.prevent="submitForm">
        <div class="form-item">
          <label class="form-label">机房名称</label>
          <div class="form-body">
            <input v-model.trim="form.name" required placeholder="请输入名称" />
          </div>
        </div>
        <div class="form-item">
          <label class="form-label">机房区域</label>
          <div class="form-body">
            <select v-model="form.areaId" required>
              <option value="">请选择</option>
              <option v-for="a in areaList" :key="a.id" :value="a.id">{{ a.areaName }}</option>
            </select>
          </div>
        </div>
        <div class="form-item">
          <label class="form-label">机房面积</label>
          <div class="form-body">
            <input v-model.trim="form.size" required type="number" step="0.01" placeholder="请输入面积" />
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
import {
  addItem,
  bindEquipment,
  deleteItem,
  editItem,
  getBindUser,
  getDetail,
  getOptions,
  getPage,
  getUnbindEquipment,
  unbindEquipment
} from '@/api/room'
import { getPage as getEquipPage } from '@/api/equipment'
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
const areaList = ref([])
const userList = ref([])
const equipList = ref([])
const equipTotal = ref(0)
const unboundList = ref([])
const currentRoomId = ref(null)
const bindEquipId = ref('')

const query = reactive({
  pno: 1,
  psize: 10,
  name: '',
  phone: '',
  areaId: '',
  sortField: 'id',
  sortType: 'asc'
})

const equipQuery = reactive({
  pno: 1,
  psize: 10,
  name: ''
})

const form = reactive({
  id: null,
  name: '',
  areaId: '',
  size: '',
  remark: '',
  userId: '',
  phone: '',
  status: ''
})
const formBackup = ref(null)

const pages = computed(() => Math.ceil(total.value / query.psize) || 1)
const equipPages = computed(() => Math.ceil(equipTotal.value / equipQuery.psize) || 1)

function imgUrl(url) {
  if (!url) return ''
  if (url.startsWith('http') || url.startsWith('/')) return url
  return '/' + url
}

/** 预览设备图片，不存在时提示 */
function previewImg(url) {
  if (!url) {
    window.alert('没有找到设备图片')
    return
  }
  const src = imgUrl(url)
  const img = new Image()
  img.onload = () => window.open(src, '_blank')
  img.onerror = () => window.alert('没有找到设备图片')
  img.src = src
}

function sortLabel(field) {
  return sortArrow(query, field)
}

function toggleSort(field) {
  applySortToggle(query, field)
  loadList().catch((e) => window.alert(e.message))
}

async function loadOptions() {
  const res = await getOptions()
  if (res.code !== 200) throw new Error(res.msg || '加载选项失败')
  areaList.value = res.data.areaList || []
}

async function loadList() {
  view.value = 'list'
  const params = {
    ...query,
    areaId: query.areaId || undefined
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
  Object.assign(form, {
    id: null,
    name: '',
    areaId: '',
    size: '',
    remark: '',
    userId: '',
    phone: '',
    status: ''
  })
  formBackup.value = { ...form }
  view.value = 'add'
}

async function openEdit(id) {
  const res = await getDetail(id)
  if (res.code !== 200) throw new Error(res.msg || '加载失败')
  areaList.value = res.data.areaList || areaList.value
  const r = res.data.room || {}
  Object.assign(form, {
    id: r.id,
    name: r.name || '',
    areaId: r.areaId ?? '',
    size: r.size ?? '',
    remark: r.remark || ''
  })
  formBackup.value = { ...form }
  view.value = 'edit'
}

async function openBindUser(id) {
  const res = await getBindUser(id)
  if (res.code !== 200) throw new Error(res.msg || '加载失败')
  userList.value = res.data.userList || []
  const r = res.data.room || {}
  Object.assign(form, {
    id: r.id,
    name: r.name || '',
    userId: r.userId ?? '',
    phone: r.phone || ''
  })
  formBackup.value = { ...form }
  view.value = 'bindUser'
}

async function openSetStatus(id) {
  const res = await getDetail(id)
  if (res.code !== 200) throw new Error(res.msg || '加载失败')
  const r = res.data.room || {}
  Object.assign(form, {
    id: r.id,
    name: r.name || '',
    status: r.status ?? ''
  })
  formBackup.value = { ...form }
  view.value = 'setStatus'
}

async function openEquipList(roomId) {
  currentRoomId.value = roomId
  equipQuery.pno = 1
  equipQuery.name = ''
  await loadEquipList()
  view.value = 'equipList'
}

async function loadEquipList() {
  const res = await getEquipPage({
    pno: equipQuery.pno,
    psize: equipQuery.psize,
    name: equipQuery.name,
    roomId: currentRoomId.value
  })
  if (res.code !== 200) throw new Error(res.msg || '查询失败')
  equipList.value = res.data || []
  equipTotal.value = res.count || 0
}

function searchEquip() {
  equipQuery.pno = 1
  loadEquipList().catch((e) => window.alert(e.message))
}

function changeEquipPage(pno) {
  equipQuery.pno = pno
  loadEquipList().catch((e) => window.alert(e.message))
}

async function openEquipAdd() {
  const res = await getUnbindEquipment(currentRoomId.value)
  if (res.code !== 200) throw new Error(res.msg || '加载失败')
  unboundList.value = res.data.equipmentList || []
  form.name = res.data.room?.name || ''
  bindEquipId.value = ''
  view.value = 'equipAdd'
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
      name: form.name,
      areaId: form.areaId,
      size: Number(form.size),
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

async function submitBindUser() {
  saving.value = true
  try {
    const res = await editItem({
      id: form.id,
      userId: form.userId,
      phone: form.phone
    })
    if (res.code !== 200) throw new Error(res.msg || '保存失败')
    window.alert(res.msg || '保存成功')
    await loadList()
  } catch (e) {
    window.alert(e.message)
  } finally {
    saving.value = false
  }
}

async function submitStatus() {
  saving.value = true
  try {
    const res = await editItem({
      id: form.id,
      status: Number(form.status)
    })
    if (res.code !== 200) throw new Error(res.msg || '保存失败')
    window.alert(res.msg || '保存成功')
    await loadList()
  } catch (e) {
    window.alert(e.message)
  } finally {
    saving.value = false
  }
}

async function submitEquipAdd() {
  saving.value = true
  try {
    const res = await bindEquipment({
      id: bindEquipId.value,
      roomId: currentRoomId.value
    })
    if (res.code !== 200) throw new Error(res.msg || '保存失败')
    window.alert(res.msg || '保存成功')
    await openEquipList(currentRoomId.value)
  } catch (e) {
    window.alert(e.message)
  } finally {
    saving.value = false
  }
}

async function onUnbindEquip(id) {
  if (!window.confirm('正在删除当前数据是否继续?')) return
  try {
    const res = await unbindEquipment(currentRoomId.value, id)
    if (res.code !== 200) throw new Error(res.msg || '删除失败')
    await loadEquipList()
  } catch (e) {
    window.alert(e.message)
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
.badge {
  display: inline-block;
  padding: 2px 8px;
  border-radius: 2px;
  color: #fff;
  font-size: 12px;
  line-height: 18px;
}
.badge-orange { background: #ffb800; }
.badge-green { background: #009688; }
.badge-gray { background: #666; }
</style>
