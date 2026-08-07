<template>
  <div class="page-wrap">
    <div class="breadcrumb">
      <a @click="loadStatus">告警启动设置</a><span>/</span>自动监测配置
    </div>

    <form class="form-card" @submit.prevent="submitForm">
      <div class="form-item">
        <label class="form-label">运行状态</label>
        <div class="form-body">
          <span :class="running ? 'status-on' : 'status-off'">
            {{ running ? '监测程序运行中' : '监测程序已停止' }}
          </span>
        </div>
      </div>
      <div class="form-item">
        <label class="form-label">监测间隔（秒）</label>
        <div class="form-body">
          <input v-model.number="form.intervalSeconds" required type="number" min="5" max="3600" placeholder="最小5秒" />
        </div>
      </div>
      <div class="form-item">
        <label class="form-label">连续超出次数</label>
        <div class="form-body">
          <input v-model.number="form.consecutiveCount" required type="number" min="1" max="100" placeholder="连续超过阈值次数后拨打电话" />
        </div>
      </div>
      <div class="form-actions">
        <button v-if="canUpdate" class="btn" type="submit" :disabled="saving">保存参数</button>
        <button v-if="canUpdate && !running" class="btn btn-warm" type="button" :disabled="saving" @click="doStart">启动监测</button>
        <button v-if="canUpdate && running" class="btn btn-default" type="button" :disabled="saving" @click="doStop">关闭监测</button>
        <button v-if="canQuery" class="btn btn-default" type="button" @click="loadStatus">刷新状态</button>
      </div>
    </form>

    <div class="hint-box">
      <p>说明：</p>
      <p>1. 监测程序在后台按设定间隔读取各机房最新环境数据，并与「机房告警管理」中的阈值比较。</p>
      <p>2. 同一环境参数连续超出阈值达到设定次数后，将向该机房负责人手机拨打阿里云语音通知。</p>
      <p>3. 语音内容包含：机房区域、机房名称、报警环境参数、超出的最大值。</p>
      <p>4. 未配置阿里云凭证时，系统会模拟拨打并写入告警记录，便于联调。</p>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { getConfig, saveConfig, startMonitor, stopMonitor } from '@/api/room-alarm'
import { hasPermission } from '@/utils/permission'

const canQuery = computed(() => hasPermission('permission:query'))
const canUpdate = computed(() => hasPermission('permission:update'))

const running = ref(false)
const saving = ref(false)
const form = reactive({
  intervalSeconds: 30,
  consecutiveCount: 3,
  enabled: 0
})

function applyStatus(data) {
  running.value = !!data?.running
  const c = data?.config || {}
  form.intervalSeconds = c.intervalSeconds ?? 30
  form.consecutiveCount = c.consecutiveCount ?? 3
  form.enabled = c.enabled ?? 0
}

async function loadStatus() {
  const res = await getConfig()
  if (res.code !== 200) throw new Error(res.msg || '查询失败')
  applyStatus(res.data)
}

async function submitForm() {
  saving.value = true
  try {
    const res = await saveConfig({
      intervalSeconds: Number(form.intervalSeconds),
      consecutiveCount: Number(form.consecutiveCount),
      enabled: running.value ? 1 : 0
    })
    if (res.code !== 200) throw new Error(res.msg || '保存失败')
    applyStatus(res.data)
    window.alert(res.msg || '保存成功')
  } catch (e) {
    window.alert(e.message)
  } finally {
    saving.value = false
  }
}

async function doStart() {
  saving.value = true
  try {
    await saveConfig({
      intervalSeconds: Number(form.intervalSeconds),
      consecutiveCount: Number(form.consecutiveCount),
      enabled: 1
    })
    const res = await startMonitor()
    if (res.code !== 200) throw new Error(res.msg || '启动失败')
    applyStatus(res.data)
    window.alert(res.msg || '已启动')
  } catch (e) {
    window.alert(e.message)
  } finally {
    saving.value = false
  }
}

async function doStop() {
  saving.value = true
  try {
    const res = await stopMonitor()
    if (res.code !== 200) throw new Error(res.msg || '关闭失败')
    applyStatus(res.data)
    window.alert(res.msg || '已关闭')
  } catch (e) {
    window.alert(e.message)
  } finally {
    saving.value = false
  }
}

onMounted(() => {
  loadStatus().catch((e) => window.alert(e.message))
})
</script>

<style scoped>
.status-on {
  color: #16a34a;
  font-weight: 600;
}
.status-off {
  color: #b45309;
  font-weight: 600;
}
.hint-box {
  margin-top: 20px;
  padding: 12px 16px;
  color: #555;
  line-height: 1.7;
  font-size: 13px;
  background: #f7f8fa;
  border-left: 3px solid #94a3b8;
}
.hint-box p {
  margin: 0 0 4px;
}
</style>
