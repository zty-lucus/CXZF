import { createApp } from 'vue'
import { createPinia } from 'pinia'
import 'element-plus/dist/index.css'
import App from './App.vue'
import router from './router'
import './assets/styles/index.scss'

const app = createApp(App)

app.use(createPinia())
app.use(router)

// Element Plus 组件按需自动导入（vite.config.ts 已配置 unplugin）
// 中文语言包通过 App.vue 中的 el-config-provider 设置

app.mount('#app')
