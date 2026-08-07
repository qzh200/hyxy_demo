<template>
  <div class="page-wrap">
    <template v-if="view === 'list'">
      <div class="breadcrumb">
        <a @click="loadList">用户管理</a><span>/</span>用户列表
      </div>
      <div class="toolbar">
        <span class="label">用户名</span>
        <input v-model.trim="query.username" type="text" placeholder="请输入用户名" />
        <button v-if="canQuery" class="btn btn-sm" @click="search">查询</button>
        <button v-if="canInsert" class="btn btn-sm" @click="openAdd">添加</button>
      </div>
      <table class="data-table">
        <thead>
          <tr>
            <th style="width:80px">主键</th>
            <th>用户名</th>
            <th>角色名称</th>
            <th style="width:180px">创建时间</th>
            <th>备注</th>
            <th>昵称</th>
            <th style="width:160px">操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="row in list" :key="row.id">
            <td>{{ row.id }}</td>
            <td>{{ row.username }}</td>
            <td>{{ row.roleName }}</td>
            <td>{{ row.insertTime }}</td>
            <td>{{ row.remark }}</td>
            <td>{{ row.nickname }}</td>
            <td>
              <div class="ops">
                <button v-if="canUpdate" class="btn btn-sm btn-warm" @click="openEdit(row.id)">修改</button>
                <button v-if="canDelete" class="btn btn-sm btn-danger" @click="onDelete(row.id)">删除</button>
              </div>
            </td>
          </tr>
          <tr v-if="!list.length">
            <td colspan="7" class="empty-tip">暂无数据</td>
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
        <a @click="backList">用户管理</a><span>/</span>{{ view === 'add' ? '用户新增' : '用户修改' }}
      </div>
      <form class="form-card" @submit.prevent="submitForm">
        <div class="form-item">
          <label class="form-label">用户名</label>
          <div class="form-body">
            <input v-model.trim="form.username" required placeholder="请输入用户名" />
          </div>
        </div>
        <div class="form-item">
          <label class="form-label">昵称</label>
          <div class="form-body">
            <input v-model.trim="form.nickname" required placeholder="请输入昵称" />
          </div>
        </div>
        <div class="form-item">
          <label class="form-label">密码</label>
          <div class="form-body">
            <input v-model="form.password" type="password" required placeholder="请输入密码" />
          </div>
        </div>
        <div class="form-item">
          <label class="form-label">角色</label>
          <div class="form-body">
            <select v-model="form.roleId" required>
              <option value="">请选择</option>
              <option v-for="r in roleList" :key="r.id" :value="r.id">{{ r.roleName }}</option>
            </select>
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
import { addUser, deleteUser, editUser, getRoleOptions, getUserDetail, getUserPage } from '@/api/user'
import { hasPermission } from '@/utils/permission'

const canQuery = computed(() => hasPermission('permission:query'))
const canInsert = computed(() => hasPermission('permission:insert'))
const canUpdate = computed(() => hasPermission('permission:update'))
const canDelete = computed(() => hasPermission('permission:delete'))

const view = ref('list')
const list = ref([])
const total = ref(0)
const roleList = ref([])
const saving = ref(false)
const query = reactive({ pno: 1, psize: 10, username: '' })
const form = reactive({
  id: null,
  username: '',
  nickname: '',
  password: '',
  roleId: '',
  remark: ''
})
const formBackup = ref(null)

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

function resetFormFields() {
  form.id = null
  form.username = ''
  form.nickname = ''
  form.password = ''
  form.roleId = ''
  form.remark = ''
}

async function openAdd() {
  resetFormFields()
  const res = await getRoleOptions()
  if (res.code !== 200) throw new Error(res.msg || '加载角色失败')
  roleList.value = res.data || []
  formBackup.value = { ...form }
  view.value = 'add'
}

async function openEdit(id) {
  const res = await getUserDetail(id)
  if (res.code !== 200) throw new Error(res.msg || '加载失败')
  const user = res.data.user || {}
  roleList.value = res.data.roleList || []
  form.id = user.id
  form.username = user.username || ''
  form.nickname = user.nickname || ''
  form.password = ''
  form.roleId = user.roleId || ''
  form.remark = user.remark || ''
  formBackup.value = { ...form }
  view.value = 'edit'
}

function backList() {
  loadList().catch((e) => window.alert(e.message))
}

function resetForm() {
  if (!formBackup.value) return
  Object.assign(form, formBackup.value)
}

async function submitForm() {
  if (!form.roleId) {
    window.alert('角色不可以为空')
    return
  }
  saving.value = true
  try {
    const payload = {
      id: form.id,
      username: form.username,
      nickname: form.nickname,
      password: form.password,
      roleId: Number(form.roleId),
      remark: form.remark
    }
    const res = view.value === 'add' ? await addUser(payload) : await editUser(payload)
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
  if (!window.confirm('正在删除，是否继续？')) return
  try {
    const res = await deleteUser(id)
    if (res.code !== 200) throw new Error(res.msg || '删除失败')
    await loadList()
  } catch (e) {
    window.alert(e.message)
  }
}

onMounted(() => {
  loadList().catch((e) => window.alert(e.message))
})
</script>
