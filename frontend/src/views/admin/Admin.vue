<template>
  <div class="admin">
    <div class="sidebar">
      <h2>Nature FM 管理</h2>
      <ul>
        <li>
          <router-link :to="{ name: 'CategoryManagement' }"><i class="category-icon"></i> 分类管理</router-link>
        </li>
        <li>
          <router-link :to="{ name: 'SoundscapeManagement' }"><i class="soundscape-icon"></i> 音效管理</router-link>
        </li>
      </ul>
    </div>
    <div class="main-content">
      <header class="header">
        <h1>欢迎管理员</h1>
        <p>{{ currentDate }}</p>
      </header>
      <router-view />
    </div>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'

// 定义状态
const currentDate = computed(() => {
  const date = new Date()
  return date.toLocaleDateString('zh-CN', {
    year: 'numeric',
    month: 'long',
    day: 'numeric',
    weekday: 'long'
  })
})
</script>

<style scoped>
.admin {
  display: flex;
  min-height: 100vh;
}

.sidebar {
  width: 240px;
  background-color: #2c3e50;
  color: white;
  padding: 20px;
}

.sidebar h2 {
  font-size: 1.5rem;
  margin-bottom: 30px;
  padding-bottom: 15px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
}

.sidebar ul {
  list-style: none;
  padding: 0;
}

.sidebar li {
  margin-bottom: 10px;
}

.sidebar a {
  color: #ecf0f1;
  text-decoration: none;
  display: block;
  padding: 12px 15px;
  border-radius: 4px;
  transition: background-color 0.3s;
}

.sidebar a:hover {
  background-color: #34495e;
}

.main-content {
  flex: 1;
  padding: 20px;
  background-color: #f5f5f5;
}

.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 30px;
  padding-bottom: 15px;
  border-bottom: 1px solid #ddd;
}

.header h1 {
  font-size: 1.8rem;
  color: #333;
}

.header p {
  color: #7f8c8d;
  font-size: 0.9rem;
}

/* 图标样式 */
.category-icon,
.soundscape-icon {
  display: inline-block;
  width: 20px;
  margin-right: 10px;
  text-align: center;
}
</style>