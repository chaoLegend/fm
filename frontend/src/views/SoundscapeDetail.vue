<template>
  <div class="soundscape-detail">
    <header class="header">
      <button @click="goBack" class="back-button">← 返回</button>
    </header>

    <main class="main-content">
      <div class="soundscape-info">
        <img :src="soundscape.coverUrl" alt="{{ soundscape.title }}">
        <div class="info-text">
          <h1>{{ soundscape.title }}</h1>
          <p>{{ soundscape.description }}</p>
          <div class="metadata">
            <span>{{ soundscape.location }}</span>
            <span>{{ formatDuration(soundscape.duration) }}</span>
            <span>{{ soundscape.plays }} 次播放</span>
          </div>
        </div>
      </div>

      <div class="audio-player">
        <button @click="togglePlay" class="play-button">{{ isPlaying ? '暂停' : '播放' }}</button>
        <div class="progress-bar">
          <div class="progress" :style="{ width: progress + '%' }"></div>
        </div>
        <div class="time-display">{{ formatTime(currentTime) }} / {{ formatDuration(soundscape.duration) }}</div>
        <div class="volume-control">
          <button @click="toggleMute">{{ isMuted ? '取消静音' : '静音' }}</button>
          <input type="range" min="0" max="1" step="0.1" v-model="volume">
        </div>
      </div>

      <section class="related-soundscapes">
        <h2>相关推荐</h2>
        <div class="soundscape-list">
          <div v-for="related in relatedSoundscapes" :key="related.id" class="soundscape-item">
            <img :src="related.coverUrl" alt="{{ related.title }}">
            <h3>{{ related.title }}</h3>
            <router-link :to="{ name: 'SoundscapeDetail', params: { id: related.id } }">播放</router-link>
          </div>
        </div>
      </section>
    </main>

    <footer>
      <p>© 2023 Nature FM. 保留所有权利。</p>
    </footer>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, computed, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import axios from 'axios'

// 定义状态
const soundscape = ref({})
const relatedSoundscapes = ref([])
const route = useRoute()
const router = useRouter()
const soundscapeId = route.params.id
const audioRef = ref(null)
const isPlaying = ref(false)
const currentTime = ref(0)
const duration = ref(0)
const progress = ref(0)
const volume = ref(0.7)
const isMuted = ref(false)

// 生命周期钩子
onMounted(() => {
  // 创建音频对象
  audioRef.value = new Audio()

  // 获取音效详情
  axios.get(`/api/soundscape/${soundscapeId}`)
    .then(response => {
      soundscape.value = response.data
      audioRef.value.src = soundscape.value.audioUrl

      // 更新播放次数
      axios.put(`/api/soundscape`, {
        id: soundscapeId,
        plays: soundscape.value.plays + 1
      })
    })
    .catch(error => {
      console.error('获取音效详情失败:', error)
    })

  // 获取相关音效
  axios.get('/api/soundscape?pageNum=1&pageSize=4')
    .then(response => {
      relatedSoundscapes.value = response.data.records.filter(item => item.id !== Number(soundscapeId))
    })
    .catch(error => {
      console.error('获取相关音效失败:', error)
    })

  // 监听音频事件
  audioRef.value.addEventListener('timeupdate', handleTimeUpdate)
  audioRef.value.addEventListener('ended', handleEnded)
  audioRef.value.volume = volume.value
})

onUnmounted(() => {
  // 清理音频对象
  if (audioRef.value) {
    audioRef.value.pause()
    audioRef.value.removeEventListener('timeupdate', handleTimeUpdate)
    audioRef.value.removeEventListener('ended', handleEnded)
    audioRef.value = null
  }
})

// 方法
const goBack = () => {
  router.go(-1)
}

const togglePlay = () => {
  if (isPlaying.value) {
    audioRef.value.pause()
  } else {
    audioRef.value.play()
  }
  isPlaying.value = !isPlaying.value
}

const handleTimeUpdate = () => {
  currentTime.value = audioRef.value.currentTime
  duration.value = audioRef.value.duration
  progress.value = (currentTime.value / duration.value) * 100
}

const handleEnded = () => {
  isPlaying.value = false
  currentTime.value = 0
  progress.value = 0
}

const formatTime = (timeInSeconds) => {
  const minutes = Math.floor(timeInSeconds / 60)
  const seconds = Math.floor(timeInSeconds % 60)
  return `${minutes.toString().padStart(2, '0')}:${seconds.toString().padStart(2, '0')}`
}

const formatDuration = (durationInSeconds) => {
  if (!durationInSeconds) return '00:00'
  const minutes = Math.floor(durationInSeconds / 60)
  const seconds = Math.floor(durationInSeconds % 60)
  return `${minutes.toString().padStart(2, '0')}:${seconds.toString().padStart(2, '0')}`
}

const toggleMute = () => {
  isMuted.value = !isMuted.value
  audioRef.value.muted = isMuted.value
}

// 监听音量变化
volume.value = 0.7
const volumeWatcher = computed(() => volume.value)
volumeWatcher.value

// 当音量变化时更新音频对象的音量
watch(() => volume.value, (newValue) => {
  if (audioRef.value) {
    audioRef.value.volume = newValue
  }
})
</script>

<style scoped>
.soundscape-detail {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
}

.header {
  margin-bottom: 30px;
}

.back-button {
  background: none;
  border: none;
  font-size: 1rem;
  color: #333;
  cursor: pointer;
  display: flex;
  align-items: center;
}

.main-content {
  margin-bottom: 40px;
}

.soundscape-info {
  display: flex;
  flex-wrap: wrap;
  gap: 30px;
  margin-bottom: 40px;
}

.soundscape-info img {
  width: 300px;
  height: 300px;
  object-fit: cover;
  border-radius: 8px;
}

.info-text {
  flex: 1;
  min-width: 300px;
}

.info-text h1 {
  font-size: 2rem;
  margin-bottom: 15px;
  color: #333;
}

.info-text p {
  font-size: 1rem;
  line-height: 1.6;
  color: #666;
  margin-bottom: 20px;
}

.metadata {
  display: flex;
  flex-wrap: wrap;
  gap: 15px;
  font-size: 0.9rem;
  color: #888;
}

.audio-player {
  display: flex;
  align-items: center;
  gap: 15px;
  margin-bottom: 40px;
  padding: 15px;
  background-color: #f5f5f5;
  border-radius: 8px;
}

.play-button {
  padding: 10px 20px;
  background-color: #2196f3;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
}

.progress-bar {
  flex: 1;
  height: 8px;
  background-color: #ddd;
  border-radius: 4px;
  overflow: hidden;
  cursor: pointer;
}

.progress {
  height: 100%;
  background-color: #2196f3;
}

.time-display {
  width: 100px;
  text-align: center;
  font-size: 0.9rem;
}

.volume-control {
  display: flex;
  align-items: center;
  gap: 10px;
}

.volume-control button {
  background: none;
  border: none;
  cursor: pointer;
  font-size: 0.9rem;
  color: #333;
}

.volume-control input {
  width: 80px;
}

.related-soundscapes {
  margin-top: 40px;
}

.related-soundscapes h2 {
  font-size: 1.5rem;
  margin-bottom: 20px;
  color: #333;
}

.soundscape-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(180px, 1fr));
  gap: 20px;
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
  height: 120px;
  object-fit: cover;
}

.soundscape-item h3 {
  padding: 10px 10px 5px;
  font-size: 0.9rem;
  height: 40px;
  overflow: hidden;
}

.soundscape-item a {
  display: block;
  background-color: #2196f3;
  color: white;
  text-decoration: none;
  padding: 8px;
  text-align: center;
  font-size: 0.9rem;
}

footer {
  background-color: #f5f5f5;
  padding: 20px;
  margin-top: 40px;
  text-align: center;
}
</style>