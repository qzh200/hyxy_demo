<template>
  <div class="page-wrap">
    <template v-if="view === 'list'">
      <div class="breadcrumb">
        <a @click="loadList">菜单管理</a><span>/</span>菜单列表
      </div>
      <div class="toolbar">
        <button v-if="canQuery" class="btn btn-sm" @click="loadList">查询</button>
        <button v-if="canInsert" class="btn btn-sm" @click="openAdd">添加</button>
      </div>
      <table class="data-table">
        <thead>
          <tr>
            <th style="width:100px">主键</th>
            <th>菜单名称</th>
            <th style="width:100px">图标</th>
            <th style="width:280px">操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="row in list" :key="row.id">
            <td>{{ row.id }}</td>
            <td>{{ row.name }}</td>
            <td><i class="layui-icon" :class="row.icon"></i></td>
            <td>
              <div class="ops">
                <button v-if="canMenuChild" class="btn btn-sm btn-primary-outline" @click="openChildren(row.id)">查看子菜单</button>
                <button v-if="canUpdate" class="btn btn-sm btn-warm" @click="openEdit(row.id, false)">修改</button>
                <button v-if="canDelete" class="btn btn-sm btn-danger" @click="onDelete(row.id)">删除</button>
              </div>
            </td>
          </tr>
          <tr v-if="!list.length">
            <td colspan="4" class="empty-tip">暂无数据</td>
          </tr>
        </tbody>
      </table>
    </template>

    <template v-else-if="view === 'children'">
      <div class="breadcrumb">
        <a @click="backToList">子菜单管理</a><span>/</span>子菜单列表
      </div>
      <div class="toolbar">
        <button v-if="canQuery" class="btn btn-sm" @click="reloadChildren">查询</button>
        <button v-if="canInsert" class="btn btn-sm" @click="openAddChild">添加</button>
        <button class="btn btn-sm btn-default" @click="backToList">返回主菜单</button>
      </div>
      <table class="data-table">
        <thead>
          <tr>
            <th style="width:100px">主键</th>
            <th>菜单名称</th>
            <th style="width:100px">图标</th>
            <th>路由</th>
            <th style="width:180px">操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="row in children" :key="row.id">
            <td>{{ row.id }}</td>
            <td>{{ row.name }}</td>
            <td><i class="layui-icon" :class="row.icon"></i></td>
            <td>{{ row.url }}</td>
            <td>
              <div class="ops">
                <button v-if="canUpdate" class="btn btn-sm btn-warm" @click="openEdit(row.id, true)">修改</button>
                <button v-if="canDelete" class="btn btn-sm btn-danger" @click="onDeleteChild(row.id)">删除</button>
              </div>
            </td>
          </tr>
          <tr v-if="!children.length">
            <td colspan="5" class="empty-tip">暂无数据</td>
          </tr>
        </tbody>
      </table>
    </template>

    <template v-else>
      <div class="breadcrumb">
        <a @click="cancelForm">{{ isChildForm ? '子菜单管理' : '主菜单管理' }}</a>
        <span>/</span>{{ formMode === 'add' ? (isChildForm ? '子菜单新增' : '主菜单新增') : (isChildForm ? '子菜单修改' : '主菜单修改') }}
      </div>
      <form class="form-card" @submit.prevent="submitForm">
        <div class="form-item">
          <label class="form-label">菜单名称</label>
          <div class="form-body">
            <input v-model.trim="form.name" required placeholder="请输入菜单名" />
          </div>
        </div>
        <div v-if="isChildForm" class="form-item">
          <label class="form-label">路由</label>
          <div class="form-body">
            <input v-model.trim="form.url" required placeholder="请输入路由" />
          </div>
        </div>
        <div class="form-item">
          <label class="form-label">图标</label>
          <div class="form-body">
            <select v-model="form.icon" required>
              <option value="">请选择</option>
              <option v-for="icon in iconList" :key="icon" :value="icon">{{ icon }}</option>
            </select>
            <div v-if="form.icon" style="margin-top:8px">
              预览：<i class="layui-icon" :class="form.icon"></i>
            </div>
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
  addMenu,
  addMenuChild,
  deleteMenu,
  editMenu,
  getMenuChildren,
  getMenuDetail,
  getMenuIcons,
  getMenuTree
} from '@/api/menu'
import { hasPermission } from '@/utils/permission'

const canQuery = computed(() => hasPermission('permission:query'))
const canInsert = computed(() => hasPermission('permission:insert'))
const canUpdate = computed(() => hasPermission('permission:update'))
const canDelete = computed(() => hasPermission('permission:delete'))
const canMenuChild = computed(() => hasPermission('permission:menu-child'))

const view = ref('list')
const list = ref([])
const children = ref([])
const parentId = ref(null)
const iconList = ref([])
const saving = ref(false)
const formMode = ref('add')
const isChildForm = ref(false)
const form = reactive({
  id: null,
  name: '',
  url: '',
  icon: '',
  remark: '',
  pid: null
})
const formBackup = ref(null)

async function loadList() {
  view.value = 'list'
  const res = await getMenuTree()
  if (res.code !== 200) throw new Error(res.msg || '查询失败')
  list.value = res.data || []
}

async function openChildren(id) {
  parentId.value = id
  await reloadChildren()
  view.value = 'children'
}

async function reloadChildren() {
  const res = await getMenuChildren(parentId.value)
  if (res.code !== 200) throw new Error(res.msg || '查询失败')
  children.value = res.data || []
}

function backToList() {
  loadList().catch((e) => window.alert(e.message))
}

async function ensureIcons() {
  if (iconList.value.length) return
  const res = await getMenuIcons()
  if (res.code !== 200) throw new Error(res.msg || '加载图标失败')
  iconList.value = res.data || []
}

function resetFormFields() {
  form.id = null
  form.name = ''
  form.url = ''
  form.icon = ''
  form.remark = ''
  form.pid = parentId.value
}

async function openAdd() {
  await ensureIcons()
  isChildForm.value = false
  formMode.value = 'add'
  resetFormFields()
  form.pid = -1
  formBackup.value = { ...form }
  view.value = 'form'
}

async function openAddChild() {
  await ensureIcons()
  isChildForm.value = true
  formMode.value = 'add'
  resetFormFields()
  form.pid = parentId.value
  formBackup.value = { ...form }
  view.value = 'form'
}

async function openEdit(id, child) {
  await ensureIcons()
  const res = await getMenuDetail(id)
  if (res.code !== 200) throw new Error(res.msg || '加载失败')
  const data = res.data || {}
  isChildForm.value = child
  formMode.value = 'edit'
  form.id = data.id
  form.name = data.name || ''
  form.url = data.url || ''
  form.icon = data.icon || ''
  form.remark = data.remark || ''
  form.pid = data.pid
  formBackup.value = { ...form }
  view.value = 'form'
}

function resetForm() {
  if (!formBackup.value) return
  Object.assign(form, formBackup.value)
}

function cancelForm() {
  if (isChildForm.value) {
    view.value = 'children'
    reloadChildren().catch((e) => window.alert(e.message))
  } else {
    backToList()
  }
}

async function submitForm() {
  saving.value = true
  try {
    let res
    if (formMode.value === 'add') {
      if (isChildForm.value) {
        res = await addMenuChild({
          name: form.name,
          url: form.url,
          icon: form.icon,
          remark: form.remark,
          pid: form.pid
        })
      } else {
        res = await addMenu({
          name: form.name,
          icon: form.icon,
          remark: form.remark
        })
      }
    } else {
      res = await editMenu({ ...form })
    }
    if (res.code !== 200) throw new Error(res.msg || '保存失败')
    window.alert(res.msg || '保存成功')
    cancelForm()
  } catch (e) {
    window.alert(e.message)
  } finally {
    saving.value = false
  }
}

async function onDelete(id) {
  if (!window.confirm('正在删除，是否继续？')) return
  try {
    const res = await deleteMenu(id)
    if (res.code !== 200) throw new Error(res.msg || '删除失败')
    await loadList()
  } catch (e) {
    window.alert(e.message)
  }
}

async function onDeleteChild(id) {
  if (!window.confirm('正在删除，是否继续？')) return
  try {
    const res = await deleteMenu(id)
    if (res.code !== 200) throw new Error(res.msg || '删除失败')
    await reloadChildren()
  } catch (e) {
    window.alert(e.message)
  }
}

onMounted(() => {
  loadList().catch((e) => window.alert(e.message))
})
</script>
