import { defineConfig, loadEnv } from 'vite'
import vue from '@vitejs/plugin-vue'
import tailwindcss from '@tailwindcss/vite'

export default defineConfig(({ mode }) => {
  const env = loadEnv(mode, '.', '')
  // 后端开发端口默认 8080；需要换端口时在 .env.local 里写 API_TARGET=http://localhost:xxxx
  const apiTarget = env.API_TARGET || 'http://localhost:8080'

  return {
    plugins: [vue(), tailwindcss()],
    server: {
      port: 5174,
      proxy: {
        '/api': { target: apiTarget, changeOrigin: true },
        '/uploads': { target: apiTarget, changeOrigin: true },
      },
    },
    build: {
      outDir: 'dist',
      sourcemap: false,
      rollupOptions: {
        output: {
          assetFileNames: 'assets/[name]-[hash].[ext]',
        },
      },
    },
  }
})
