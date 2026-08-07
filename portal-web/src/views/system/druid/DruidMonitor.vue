<template>
  <div class="druid-wrap">
    <div v-if="error" class="druid-error">
      <p>{{ error }}</p>
      <a :href="fallbackUrl" target="_blank" rel="noopener">新窗口打开数据监控</a>
    </div>
    <iframe
      v-else
      class="druid-frame"
      title="Druid Monitor"
      :srcdoc="srcdoc"
    ></iframe>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'

const srcdoc = ref('')
const error = ref('')
const fallbackUrl = 'http://localhost:8080/druid/login.html'

onMounted(async () => {
  try {
    // 通过 Vite 代理拉取同域内容，再用 srcdoc 嵌入，避免浏览器拦截 iframe
    const res = await fetch('/druid/login.html', { credentials: 'include' })
    if (!res.ok) {
      throw new Error('无法加载 Druid 监控页（HTTP ' + res.status + '）')
    }
    let html = await res.text()
    if (!/<base\s/i.test(html)) {
      html = html.replace(/<head([^>]*)>/i, '<head$1><base href="/druid/">')
    }
    srcdoc.value = html
  } catch (e) {
    error.value = e.message || '加载数据监控失败'
  }
})
</script>

<style scoped>
.druid-wrap {
  height: calc(100vh - 160px);
  min-height: 520px;
  margin: -24px;
  background: #eee;
}

.druid-frame {
  width: 100%;
  height: 100%;
  min-height: 520px;
  border: 0;
  background: #eee;
}

.druid-error {
  padding: 40px 24px;
  text-align: center;
  color: #666;
  font-size: 14px;
}

.druid-error a {
  color: #009688;
}
</style>
