import { createApp } from 'vue'
import App from './App.vue'
import router from './router/router'
import store from '@/store/index.js'
import ElementPlus from 'element-plus'
import zhCn from 'element-plus/es/locale/lang/zh-cn'
import 'element-plus/dist/index.css'

import '_a/styles/base.styl'
import '_a/styles/iconfont/iconfont.css'
import '_a/styles/iconfontCover.styl'
import '_a/styles/elementCover.styl'
import '_a/styles/mediaScreenXs.styl'
import '_a/styles/element-icons.css'
import '@/router/before.js'

// 全局函数与全局配置（传薪页面只用到 $common / $config）
import common from '@/libs/globalFunction/common.js'
import config from '@/config/index.js'
import { registerElementIcons } from '@/libs/elementIconsCompat.js'

const app = createApp(App)

app.use(router)
app.use(store)
app.use(ElementPlus, { locale: zhCn })

// 兼容 Element UI 的 icon="el-icon-xxx" 字符串写法
registerElementIcons(app)

app.config.globalProperties.$common = common
app.config.globalProperties.$config = config

app.mount('#app')
