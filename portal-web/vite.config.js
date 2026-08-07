import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import { fileURLToPath, URL } from 'node:url'

export default defineConfig({
  plugins: [vue()],
  resolve: {
    alias: {
      '@': fileURLToPath(new URL('./src', import.meta.url))
    }
  },
  server: {
    port: 5173,
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true,
        rewrite: (path) => path.replace(/^\/api/, '')
      },
      '/druid': {
        target: 'http://localhost:8080',
        changeOrigin: true,
        configure: (proxy) => {
          proxy.on('proxyRes', (proxyRes) => {
            delete proxyRes.headers['x-frame-options']
            delete proxyRes.headers['content-security-policy']
            // Druid 重定向常带绝对地址，改成相对路径避免跳出代理
            const loc = proxyRes.headers['location']
            if (typeof loc === 'string' && loc.includes('/druid')) {
              proxyRes.headers['location'] = loc.replace(/^https?:\/\/[^/]+/i, '')
            }
          })
        }
      },
      '/public': {
        target: 'http://localhost:8080',
        changeOrigin: true
      }
    }
  }
})
