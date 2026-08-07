<template>
  <div class="page-wrap">
    <template v-if="view === 'list'">
      <div class="breadcrumb">
        <a @click="loadList">设备管理</a><span>/</span>设备列表
      </div>
      <div class="toolbar">
        <span class="label">设备名称</span>
        <input v-model.trim="query.name" type="text" placeholder="请输入设备名称" />
        <span class="label">设备品牌</span>
        <select v-model="query.brandId">
          <option value="">全部</option>
          <option v-for="b in brandList" :key="b.id" :value="b.id">{{ b.brandName }}</option>
        </select>
        <span class="label">设备状态</span>
        <select v-model="query.statusId">
          <option value="">全部</option>
          <option v-for="s in statusList" :key="s.id" :value="s.id">{{ s.statusName }}</option>
        </select>
        <button v-if="canQuery" class="btn btn-sm" @click="search">查询</button>
        <button v-if="canInsert" class="btn btn-sm" @click="openAdd">新增</button>
      </div>
      <table class="data-table">
        <thead>
          <tr>
            <th style="width:70px" class="sortable" @click="toggleSort('id')">主键{{ sortLabel('id') }}</th>
            <th>设备名称</th>
            <th style="width:80px">设备图片</th>
            <th>设备品牌</th>
            <th>设备编号</th>
            <th style="width:160px" class="sortable" @click="toggleSort('insertTime')">创建时间{{ sortLabel('insertTime') }}</th>
            <th>描述</th>
            <th>设备状态</th>
            <th>所属机房</th>
            <th>厂家</th>
            <th>备注</th>
            <th style="width:200px">操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="row in list" :key="row.id">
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
                <button v-if="canUpdate" class="btn btn-sm btn-warm" @click="openEdit(row.id)">修改</button>
                <button v-if="canUpdate" class="btn btn-sm btn-default" @click="openSetStatus(row.id)">设置状态</button>
                <button v-if="canDelete" class="btn btn-sm btn-danger" @click="onDelete(row.id)">删除</button>
              </div>
            </td>
          </tr>
          <tr v-if="!list.length">
            <td colspan="12" class="empty-tip">暂无数据</td>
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

    <template v-else-if="view === 'setStatus'">
      <div class="breadcrumb">
        <a @click="backList">设备管理</a><span>/</span>设置状态
      </div>
      <form class="form-card" @submit.prevent="submitStatus">
        <div class="form-item">
          <label class="form-label">设备名称</label>
          <div class="form-body">
            <input :value="form.name" readonly />
          </div>
        </div>
        <div class="form-item">
          <label class="form-label">设备状态</label>
          <div class="form-body">
            <select v-model="form.statusId" required>
              <option value="">请选择</option>
              <option v-for="s in statusList" :key="s.id" :value="s.id">{{ s.statusName }}</option>
            </select>
          </div>
        </div>
        <div class="form-actions">
          <button class="btn" type="submit" :disabled="saving">立即提交</button>
          <button class="btn btn-default" type="button" @click="resetForm">重置</button>
        </div>
      </form>
    </template>

    <template v-else>
      <div class="breadcrumb">
        <a @click="backList">设备管理</a><span>/</span>{{ view === 'add' ? '设备新增' : '修改设备' }}
      </div>
      <form class="form-card" @submit.prevent="submitForm">
        <div class="form-item">
          <label class="form-label">设备名称</label>
          <div class="form-body">
            <input v-model.trim="form.name" required placeholder="请输入设备名称" />
          </div>
        </div>
        <div class="form-item">
          <label class="form-label">设备编号</label>
          <div class="form-body">
            <input v-model.trim="form.equipmentNo" required placeholder="请输入设备编号" />
          </div>
        </div>
        <div class="form-item">
          <label class="form-label">设备品牌</label>
          <div class="form-body">
            <select v-model="form.brandId" required>
              <option value="">请选择</option>
              <option v-for="b in brandList" :key="b.id" :value="b.id">{{ b.brandName }}</option>
            </select>
          </div>
        </div>
        <div class="form-item">
          <label class="form-label">设备厂家</label>
          <div class="form-body">
            <input v-model.trim="form.factory" required placeholder="请输入设备厂家" />
          </div>
        </div>
        <div class="form-item">
          <label class="form-label">设备图片</label>
          <div class="form-body">
            <div class="equip-img-box">
              <a v-if="form.img" :href="imgUrl(form.img)" target="_blank">
                <img :src="imgUrl(form.img)" alt="设备图片" />
              </a>
              <img v-else src="" alt="" class="equip-img-placeholder" />
            </div>
            <input ref="fileInput" type="file" accept="image/*" style="display:none" @change="onFileChange" />
            <button class="btn btn-sm" type="button" @click="fileInput?.click()">上传图片</button>
            <button class="btn btn-sm btn-danger" type="button" @click="onDelImg">删除图片</button>
          </div>
        </div>
        <div class="form-item">
          <label class="form-label">设备描述</label>
          <div class="form-body">
            <textarea v-model.trim="form.description" required placeholder="请输入设备描述"></textarea>
          </div>
        </div>
        <div class="form-item">
          <label class="form-label">设备备注</label>
          <div class="form-body">
            <textarea v-model.trim="form.remark" placeholder="请输入设备备注"></textarea>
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
import { addItem, deleteItem, editItem, getDetail, getOptions, getPage } from '@/api/equipment'
import { deleteFile, uploadFile } from '@/api/file'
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
const brandList = ref([])
const statusList = ref([])
const fileInput = ref(null)

const query = reactive({
  pno: 1,
  psize: 10,
  name: '',
  brandId: '',
  statusId: '',
  sortField: 'id',
  sortType: 'asc'
})

const form = reactive({
  id: null,
  name: '',
  equipmentNo: '',
  brandId: '',
  factory: '',
  img: '',
  description: '',
  remark: '',
  statusId: ''
})
const formBackup = ref(null)

const pages = computed(() => Math.ceil(total.value / query.psize) || 1)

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
  brandList.value = res.data.brandList || []
  statusList.value = res.data.statusList || []
}

async function loadList() {
  view.value = 'list'
  const params = {
    ...query,
    brandId: query.brandId || undefined,
    statusId: query.statusId || undefined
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
    equipmentNo: '',
    brandId: '',
    factory: '',
    img: '',
    description: '',
    remark: '',
    statusId: ''
  })
  formBackup.value = { ...form }
  view.value = 'add'
}

async function openEdit(id) {
  const res = await getDetail(id)
  if (res.code !== 200) throw new Error(res.msg || '加载失败')
  brandList.value = res.data.brandList || brandList.value
  statusList.value = res.data.statusList || statusList.value
  const e = res.data.equipment || {}
  Object.assign(form, {
    id: e.id,
    name: e.name || '',
    equipmentNo: e.equipmentNo || '',
    brandId: e.brandId ?? '',
    factory: e.factory || '',
    img: e.img || '',
    description: e.description || '',
    remark: e.remark || '',
    statusId: e.statusId ?? ''
  })
  formBackup.value = { ...form }
  view.value = 'edit'
}

async function openSetStatus(id) {
  const res = await getDetail(id)
  if (res.code !== 200) throw new Error(res.msg || '加载失败')
  statusList.value = res.data.statusList || statusList.value
  const e = res.data.equipment || {}
  Object.assign(form, {
    id: e.id,
    name: e.name || '',
    statusId: e.statusId ?? ''
  })
  formBackup.value = { ...form }
  view.value = 'setStatus'
}

function resetForm() {
  if (!formBackup.value) return
  Object.assign(form, formBackup.value)
}

function backList() {
  loadList().catch((e) => window.alert(e.message))
}

async function onFileChange(ev) {
  const file = ev.target.files?.[0]
  if (!file) return
  try {
    const res = await uploadFile(file)
    if (res.code !== 200) throw new Error(res.msg || '上传失败')
    form.img = res.data.url
  } catch (e) {
    window.alert(e.message)
  } finally {
    ev.target.value = ''
  }
}

async function onDelImg() {
  if (!form.img) return
  try {
    const res = await deleteFile(form.img)
    if (res.code !== 200) throw new Error(res.msg || '删除失败')
    form.img = ''
  } catch (e) {
    window.alert(e.message)
  }
}

async function submitForm() {
  if (!form.img) {
    window.alert('设备图片不可以为空')
    return
  }
  saving.value = true
  try {
    const payload = {
      id: form.id,
      name: form.name,
      equipmentNo: form.equipmentNo,
      brandId: form.brandId,
      factory: form.factory,
      img: form.img,
      description: form.description,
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

async function submitStatus() {
  saving.value = true
  try {
    const res = await editItem({ id: form.id, statusId: form.statusId })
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
.equip-img-box {
  margin-bottom: 8px;
}
.equip-img-box img,
.equip-img-placeholder {
  width: 150px;
  height: 150px;
  border: 1px dashed #444;
  border-radius: 7px;
  object-fit: contain;
  display: block;
  background: #fafafa;
}
.form-body .btn {
  margin-right: 8px;
}
</style>
