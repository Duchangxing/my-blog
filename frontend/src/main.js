import { createApp } from 'vue'
import { createPinia } from 'pinia'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import App from './App.vue'
import router from './router'

const app = createApp(App)
const pinia = createPinia()

// 确保 Pinia 在路由之前初始化
app.use(pinia)
app.use(router)
app.use(ElementPlus)

// 暴露 pinia 实例供路由使用
window.$pinia = pinia

app.mount('#app')