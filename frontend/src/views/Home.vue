<template>
  <div class="home">
    <header class="header">
      <h1>Nature FM</h1>
      <p>聆听自然的声音</p>
    </header>

    <section class="categories">
      <h2>探索分类</h2>
      <div class="category-list">
        <div v-for="category in categories" :key="category.id" class="category-item">
          <router-link :to="{ name: 'Category', params: { id: category.id } }">{{ category.name }}</router-link>
        </div>
      </div>
    </section>

    <section class="featured">
      <h2>精选音效</h2>
      <div class="soundscape-list">
        <div v-for="soundscape in featuredSoundscapes" :key="soundscape.id" class="soundscape-item">
          <img :src="soundscape.coverUrl" alt="{{ soundscape.title }}">
          <h3>{{ soundscape.title }}</h3>
          <p>{{ soundscape.description }}</p>
          <router-link :to="{ name: 'SoundscapeDetail', params: { id: soundscape.id } }">播放</router-link>
        </div>
      </div>
    </section>

    <footer>
      <p>© 2023 Nature FM. 保留所有权利。</p>
    </footer>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import axios from 'axios'

// 定义状态
const categories = ref([])
const featuredSoundscapes = ref([])

// 生命周期钩子
onMounted(() => {
  // 获取分类列表
  axios.get('/api/category')
    .then(response => {
      categories.value = response.data
    })
    .catch(error => {
      console.error('获取分类列表失败:', error)
    })

  // 获取精选音效
  axios.get('/api/soundscape?pageNum=1&pageSize=6')
    .then(response => {
      featuredSoundscapes.value = response.data.records
    })
    .catch(error => {
      console.error('获取精选音效失败:', error)
    })
})
</script>

<style scoped>
.header {
  background-color: #f5f5f5;
  padding: 40px 20px;
  margin-bottom: 40px;
}

.header h1 {
  font-size: 2.5rem;
  margin-bottom: 10px;
  color: #333;
}

.categories {
  max-width: 1200px;
  margin: 0 auto 40px;
  padding: 0 20px;
}

.category-list {
  display: flex;
  flex-wrap: wrap;
  gap: 15px;
  justify-content: center;
}

.category-item {
  background-color: #e8f5e9;
  padding: 15px 25px;
  border-radius: 30px;
}

.category-item a {
  color: #2e7d32;
  text-decoration: none;
  font-weight: 500;
}

.featured {
  max-width: 1200px;
  margin: 0 auto 40px;
  padding: 0 20px;
}

.soundscape-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 30px;
}

.soundscape-item {
  background-color: #fff;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 4px 6px rgba(0, 0, 0, 0.1);
  transition: transform 0.3s;
}

.soundscape-item:hover {
  transform: translateY(-5px);
}

.soundscape-item img {
  width: 100%;
  height: 180px;
  object-fit: cover;
}

.soundscape-item h3 {
  padding: 15px 15px 5px;
  font-size: 1.1rem;
}

.soundscape-item p {
  padding: 0 15px 15px;
  color: #666;
  font-size: 0.9rem;
  height: 45px;
  overflow: hidden;
}

.soundscape-item a {
  display: block;
  background-color: #2196f3;
  color: white;
  text-decoration: none;
  padding: 10px;
  text-align: center;
}

footer {
  background-color: #f5f5f5;
  padding: 20px;
  margin-top: 40px;
}
</style>