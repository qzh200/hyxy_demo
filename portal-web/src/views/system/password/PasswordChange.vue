<template>
  <div class="page-wrap">
    <div class="breadcrumb">
      <a>系统设置</a><span>/</span>密码修改
    </div>
    <form class="form-card" @submit.prevent="submit">
      <div class="form-item">
        <label class="form-label">用户名</label>
        <div class="form-body">
          <input :value="userStore.userInfo?.username" readonly />
        </div>
      </div>
      <div class="form-item">
        <label class="form-label">昵称</label>
        <div class="form-body">
          <input :value="userStore.nickname" readonly />
        </div>
      </div>
      <div class="form-item">
        <label class="form-label">原密码</label>
        <div class="form-body">
          <input v-model="form.password" type="password" required placeholder="请输入原密码" />
        </div>
      </div>
      <div class="form-item">
        <label class="form-label">新密码</label>
        <div class="form-body">
          <input v-model="form.password1" type="password" required placeholder="请输入新密码" />
        </div>
      </div>
      <div class="form-item">
        <label class="form-label">确认密码</label>
        <div class="form-body">
          <input v-model="form.password2" type="password" required placeholder="请确认新密码" />
        </div>
      </div>
      <div class="form-actions">
        <button class="btn" type="submit" :disabled="saving">立即提交</button>
        <button class="btn btn-default" type="button" @click="reset">重置</button>
      </div>
    </form>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { changePassword } from '@/api/user'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()
const saving = ref(false)
const form = reactive({
  password: '',
  password1: '',
  password2: ''
})

function reset() {
  form.password = ''
  form.password1 = ''
  form.password2 = ''
}

async function submit() {
  saving.value = true
  try {
    const res = await changePassword({
      password: form.password,
      password1: form.password1,
      password2: form.password2
    })
    if (res.code !== 200) throw new Error(res.msg || '修改失败')
    window.alert(res.msg || '密码修改成功，请重新登录')
    await userStore.logout()
    router.replace('/login')
  } catch (e) {
    window.alert(e.message)
  } finally {
    saving.value = false
  }
}
</script>
