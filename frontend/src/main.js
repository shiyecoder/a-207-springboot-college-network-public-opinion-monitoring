import { createApp } from 'vue'
import App from './App.vue'
import router from './router'
import { createPinia } from 'pinia'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import zhCn from 'element-plus/dist/locale/zh-cn.mjs'
import * as ElementPlusIconsVue from '@element-plus/icons-vue'
import { formatTime } from './utils/date'

/**
 * 应用入口文件
 * 初始化Vue3应用，注册ElementPlus组件库及全局工具函数
 */
const app = createApp(App)

// 注册所有Element Plus图标组件
for (const [key, component] of Object.entries(ElementPlusIconsVue)) {
  app.component(key, component)
}

// 注册全局时间格式化函数
app.config.globalProperties.$formatTime = formatTime

// 使用Pinia状态管理
app.use(createPinia())
// 使用路由
app.use(router)
// 使用ElementPlus组件库（中文语言包）
app.use(ElementPlus, { locale: zhCn })

// 挂载应用
app.mount('#app')
