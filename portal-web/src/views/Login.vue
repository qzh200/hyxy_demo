<template>
  <div class="login-page">
    <!-- 背景：将原 bg1.mp4 放到 public/image/ 后可改为视频背景 -->
    <div class="bg-fallback"></div>

    <div class="login">
      <div class="title">华夏云智能监控服务管理平台</div>
      <form class="login-form" @submit.prevent="handleLogin">
        <div class="form-item">
          <input
            v-model.trim="form.username"
            type="text"
            placeholder="请输入账号"
            autocomplete="username"
            required
          />
        </div>
        <div class="form-item">
          <input
            v-model="form.password"
            type="password"
            placeholder="请输入密码"
            autocomplete="current-password"
            required
          />
        </div>
        <div class="form-item actions">
          <button type="submit" class="btn btn-primary" :disabled="loading">
            {{ loading ? '登陆中...' : '登陆' }}
          </button>
          <button type="button" class="btn btn-reset" @click="handleReset">重置</button>
        </div>
      </form>
    </div>

    <div v-if="toast.visible" class="toast" :class="toast.type">{{ toast.msg }}</div>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const loading = ref(false)
const form = reactive({
  username: 'admin',
  password: '123456'
})
const toast = reactive({
  visible: false,
  msg: '',
  type: 'info'
})

let toastTimer = null
function showToast(msg, type = 'info') {
  toast.msg = msg
  toast.type = type
  toast.visible = true
  clearTimeout(toastTimer)
  toastTimer = setTimeout(() => {
    toast.visible = false
  }, 2000)
}

function handleReset() {
  form.username = ''
  form.password = ''
}

async function handleLogin() {
  if (!form.username) {
    showToast('请输入账号', 'error')
    return
  }
  if (!form.password) {
    showToast('请输入密码', 'error')
    return
  }
  loading.value = true
  try {
    await userStore.login({
      username: form.username,
      password: form.password
    })
    showToast('登陆成功', 'success')
    setTimeout(() => {
      router.replace('/')
    }, 500)
  } catch (e) {
    showToast(e.message || '用户名或密码错误', 'error')
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  if (route.query.expired === '1') {
    showToast('未登录或登录已过期，请重新登录', 'error')
  }
})
</script>

<style scoped>
.login-page {
  position: relative;
  width: 100%;
  height: 100%;
  overflow: hidden;
  background: #1a3a6e;
}

#v {
  position: absolute;
  width: 100%;
  height: 100%;
  left: 0;
  top: 0;
  object-fit: cover;
}

.bg-fallback {
  position: absolute;
  inset: 0;
  background:
    radial-gradient(ellipse at 20% 30%, rgba(90, 150, 255, 0.35) 0%, transparent 55%),
    radial-gradient(ellipse at 80% 70%, rgba(70, 130, 230, 0.3) 0%, transparent 50%),
    linear-gradient(135deg, #1a3f78 0%, #2a5a9e 45%, #3a72b8 100%);
  animation: bg-shift 12s ease-in-out infinite alternate;
}

@keyframes bg-shift {
  from { filter: brightness(1) hue-rotate(0deg); }
  to { filter: brightness(1.08) hue-rotate(8deg); }
}

.login {
  position: absolute;
  left: 50%;
  top: 50%;
  transform: translate(-50%, -50%);
  width: 480px;
  background-color: rgba(30, 60, 120, 0.3);
  padding: 25px 40px;
  border-radius: 7px;
  border: 1px solid rgba(50, 70, 250, 0.7);
  backdrop-filter: blur(5px);
  animation-name: fade-down;
  animation-duration: 1s;
  z-index: 2;
}

.login .title {
  text-align: center;
  color: #fff;
  font-weight: bold;
  font-size: 26px;
  padding-bottom: 25px;
  line-height: 1.4;
  white-space: nowrap;
}

@keyframes fade-down {
  from {
    transform: translateX(-50%) translateY(-700px);
    opacity: 0;
  }
  to {
    transform: translateX(-50%) translateY(-50%);
    opacity: 1;
  }
}

.form-item {
  margin-bottom: 18px;
}

.login-form .form-item input {
  width: 100%;
  height: 40px;
  padding: 0 12px;
  border: 1px solid rgba(120, 160, 255, 0.4);
  border-radius: 2px;
  background: rgba(8, 24, 56, 0.55);
  color: #e8f0ff;
  outline: none;
  font-size: 14px;
  caret-color: #8ec8ff;
  box-shadow: none;
  -webkit-appearance: none;
  appearance: none;
}

.login-form .form-item input::placeholder {
  color: rgba(200, 220, 255, 0.45);
}

.login-form .form-item input:focus {
  border-color: rgba(100, 170, 255, 0.85);
  background: rgba(10, 30, 70, 0.7);
}

/* 覆盖浏览器自动填充的白底黄底 */
.login-form .form-item input:-webkit-autofill,
.login-form .form-item input:-webkit-autofill:hover,
.login-form .form-item input:-webkit-autofill:focus {
  -webkit-text-fill-color: #e8f0ff;
  caret-color: #8ec8ff;
  transition: background-color 99999s ease-out;
  box-shadow: 0 0 0 1000px rgba(8, 24, 56, 0.85) inset;
  border: 1px solid rgba(120, 160, 255, 0.4);
}

.actions {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 12px;
  margin-bottom: 0;
  margin-top: 8px;
}

.btn {
  min-width: 88px;
  height: 38px;
  padding: 0 16px;
  margin: 0;
  border-radius: 2px;
  cursor: pointer;
  font-size: 14px;
  border: 1px solid transparent;
}

.btn:disabled {
  opacity: 0.65;
  cursor: not-allowed;
}

.btn-primary {
  background: transparent;
  color: #1e9fff;
  border-color: #1e9fff;
}

.btn-primary:hover:not(:disabled) {
  background: rgba(30, 159, 255, 0.15);
}

.btn-reset {
  background: transparent;
  color: #fff;
  border-color: rgba(255, 255, 255, 0.45);
}

.btn-reset:hover {
  background: rgba(255, 255, 255, 0.08);
}

.toast {
  position: fixed;
  left: 50%;
  top: 18%;
  transform: translateX(-50%);
  z-index: 99;
  padding: 10px 22px;
  border-radius: 4px;
  color: #fff;
  background: rgba(0, 0, 0, 0.7);
  font-size: 14px;
  animation: toast-in 0.25s ease;
}

.toast.success {
  background: rgba(22, 160, 90, 0.9);
}

.toast.error {
  background: rgba(200, 50, 50, 0.9);
}

@keyframes toast-in {
  from { opacity: 0; transform: translate(-50%, -8px); }
  to { opacity: 1; transform: translate(-50%, 0); }
}

@media (max-width: 520px) {
  .login {
    width: calc(100% - 24px);
    padding: 20px 16px;
  }
  .login .title {
    font-size: 18px;
    white-space: nowrap;
  }
}
</style>
