import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import { fileURLToPath, URL } from 'node:url'

const resolvePath = (p) => fileURLToPath(new URL(p, import.meta.url))

// Vue 3 + Vite 配置（由 Vue CLI 迁移）
export default defineConfig({
	plugins: [vue()],
	resolve: {
		alias: {
			'@': resolvePath('./src'),
			_v: resolvePath('./src/views'),
			_c: resolvePath('./src/components'),
			_a: resolvePath('./src/assets'),
			_r: resolvePath('./src/request'),
			_public: resolvePath('./public')
		},
		extensions: ['.mjs', '.js', '.json', '.vue']
	},
	server: {
		host: '0.0.0.0',
		port: 8081,
		proxy: {
			'/api': {
				target: 'http://localhost:8080',
				changeOrigin: true,
				ws: true,
				rewrite: (p) => p.replace(/^\/api/, '')
			}
		}
	},
	build: {
		chunkSizeWarningLimit: 3000
	}
})
