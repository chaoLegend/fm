import { createApp } from 'vue'
import { createPinia } from 'pinia'
import { createRouter, createWebHistory } from 'vue-router'
import App from './App.vue'
import routerConfig from './router'

// 创建路由
const router = createRouter({
  history: createWebHistory(),
  routes: routerConfig
})

// 创建Pinia
const pinia = createPinia()

// 创建应用
const app = createApp(App)

// 安装插件
app.use(router)
app.use(pinia)

// 挂载应用
app.mount('#app')