import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import path from 'path'

export default defineConfig({
  plugins: [vue()],
  resolve: {
    alias: {
      '@': path.resolve(__dirname, 'src')
    }
  },
  server: {
    // 固定 3000：若仍被占用则直接失败并打印提示，避免静默改用 3001、3002（与 CORS、书签、测试文档不一致）。
    // 若启动报错，请在任务管理器结束残留 node.exe，或在 PowerShell：Get-NetTCPConnection -LocalPort 3000 → taskkill /PID … /F
    port: 3000,
    strictPort: true,
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true
      }
    }
  }
})
