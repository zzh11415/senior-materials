import { createApp } from 'vue'
import { createPinia } from 'pinia'
import App from './App.vue'
import router from './router'
// 样式引入顺序即权重顺序：Tailwind 原子 < 项目排版 < 组件样式
import './styles/tailwind.css'
import './style.css'

const app = createApp(App)
app.use(createPinia())
app.use(router)
app.mount('#app')
