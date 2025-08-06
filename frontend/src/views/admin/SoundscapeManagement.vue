<template>
  <div class="soundscape-management">
    <div class="header-actions">
      <h2>音效管理</h2>
      <button @click="openAddModal" class="add-button">添加音效</button>
    </div>

    <div class="search-bar">
      <input
        type="text"
        v-model="searchKeyword"
        placeholder="搜索音效..."
        @input="handleSearch"
      >
    </div>

    <table class="soundscape-table">
      <thead>
        <tr>
          <th>ID</th>
          <th>标题</th>
          <th>分类</th>
          <th>时长</th>
          <th>播放次数</th>
          <th>创建时间</th>
          <th>操作</th>
        </tr>
      </thead>
      <tbody>
        <tr v-for="soundscape in soundscapes" :key="soundscape.id">
          <td>{{ soundscape.id }}</td>
          <td>{{ soundscape.title }}</td>
          <td>{{ getCategoryName(soundscape.categoryId) }}</td>
          <td>{{ formatDuration(soundscape.duration) }}</td>
          <td>{{ soundscape.plays }}</td>
          <td>{{ formatDate(soundscape.createTime) }}</td>
          <td class="actions">
            <button @click="openEditModal(soundscape)" class="edit-button">编辑</button>
            <button @click="deleteSoundscape(soundscape.id)" class="delete-button">删除</button>
          </td>
        </tr>
      </tbody>
    </table>

    <!-- 添加音效弹窗 -->
    <div v-if="showAddModal" class="modal-overlay">
      <div class="modal">
        <div class="modal-header">
          <h3>添加音效</h3>
          <button @click="closeAddModal" class="close-button">&times;</button>
        </div>
        <div class="modal-body">
          <form @submit.prevent="addSoundscape">
            <div class="form-group">
              <label for="title">标题</label>
              <input type="text" id="title" v-model="newSoundscape.title" required>
            </div>
            <div class="form-group">
              <label for="description">描述</label>
              <textarea id="description" v-model="newSoundscape.description"></textarea>
            </div>
            <div class="form-group">
              <label for="categoryId">分类</label>
              <select id="categoryId" v-model="newSoundscape.categoryId" required>
                <option value="">请选择分类</option>
                <option v-for="category in categories" :key="category.id" :value="category.id">{{ category.name }}</option>
              </select>
            </div>
            <div class="form-group">
              <label for="audioFile">上传音频</label>
              <input type="file" id="audioFile" accept=".mp3,.wav,.ogg" @change="handleAudioUpload">
            </div>
            <div class="form-group">
              <label for="audioUrl">音频URL</label>
              <input type="text" id="audioUrl" v-model="newSoundscape.audioUrl" required readonly>
              <div v-if="newSoundscape.audioUrl" class="audio-preview">
                <audio :src="newSoundscape.audioUrl" controls></audio>
                <button @click="removeAudio('new')" class="remove-audio">移除</button>
              </div>
            </div>
            <div class="form-group">
              <label for="coverUrl">封面URL</label>
              <input type="text" id="coverUrl" v-model="newSoundscape.coverUrl" required>
            </div>
            <div class="form-group">
              <label for="location">地点</label>
              <input type="text" id="location" v-model="newSoundscape.location">
            </div>
            <div class="form-group">
              <label for="duration">时长(秒)</label>
              <input type="number" id="duration" v-model="newSoundscape.duration" min="0" step="0.1" required>
            </div>
            <div class="form-actions">
              <button type="button" @click="closeAddModal" class="cancel-button">取消</button>
              <button type="submit" class="submit-button">添加</button>
            </div>
          </form>
        </div>
      </div>
    </div>

    <!-- 编辑音效弹窗 -->
    <div v-if="showEditModal" class="modal-overlay">
      <div class="modal">
        <div class="modal-header">
          <h3>编辑音效</h3>
          <button @click="closeEditModal" class="close-button">&times;</button>
        </div>
        <div class="modal-body">
          <form @submit.prevent="updateSoundscape">
            <div class="form-group">
              <label for="editTitle">标题</label>
              <input type="text" id="editTitle" v-model="editSoundscape.title" required>
            </div>
            <div class="form-group">
              <label for="editDescription">描述</label>
              <textarea id="editDescription" v-model="editSoundscape.description"></textarea>
            </div>
            <div class="form-group">
              <label for="editCategoryId">分类</label>
              <select id="editCategoryId" v-model="editSoundscape.categoryId" required>
                <option value="">请选择分类</option>
                <option v-for="category in categories" :key="category.id" :value="category.id">{{ category.name }}</option>
              </select>
            </div>
            <div class="form-group">
              <label for="editAudioFile">上传音频</label>
              <input type="file" id="editAudioFile" accept=".mp3,.wav,.ogg" @change="handleEditAudioUpload">
            </div>
            <div class="form-group">
              <label for="editAudioUrl">音频URL</label>
              <input type="text" id="editAudioUrl" v-model="editSoundscape.audioUrl" required readonly>
              <div v-if="editSoundscape.audioUrl" class="audio-preview">
                <audio :src="editSoundscape.audioUrl" controls></audio>
                <button @click="removeAudio('edit')" class="remove-audio">移除</button>
              </div>
            </div>
            <div class="form-group">
              <label for="editCoverUrl">封面URL</label>
              <input type="text" id="editCoverUrl" v-model="editSoundscape.coverUrl" required>
            </div>
            <div class="form-group">
              <label for="editLocation">地点</label>
              <input type="text" id="editLocation" v-model="editSoundscape.location">
            </div>
            <div class="form-group">
              <label for="editDuration">时长(秒)</label>
              <input type="number" id="editDuration" v-model="editSoundscape.duration" min="0" step="0.1" required>
            </div>
            <div class="form-actions">
              <button type="button" @click="closeEditModal" class="cancel-button">取消</button>
              <button type="submit" class="submit-button">保存</button>
            </div>
          </form>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import axios from 'axios'
import { uploadAudio, deleteAudio } from '../../api/audio.js'

// 定义状态
const soundscapes = ref([])
const categories = ref([])
const searchKeyword = ref('')
const showAddModal = ref(false)
const showEditModal = ref(false)
const newSoundscape = ref({
  title: '',
  description: '',
  categoryId: '',
  audioUrl: '',
  coverUrl: '',
  location: '',
  duration: 0
})
const editSoundscape = ref({})
const originalSoundscapes = ref([])

// 生命周期钩子
onMounted(() => {
  fetchSoundscapes()
  fetchCategories()
})

// 方法
const fetchSoundscapes = () => {
  axios.get('/api/soundscape')
    .then(response => {
      soundscapes.value = response.data
      originalSoundscapes.value = [...response.data]
    })
    .catch(error => {
      console.error('获取音效列表失败:', error)
    })
}

const fetchCategories = () => {
  axios.get('/api/category')
    .then(response => {
      categories.value = response.data
    })
    .catch(error => {
      console.error('获取分类列表失败:', error)
    })
}

const handleSearch = () => {
  if (searchKeyword.value.trim() === '') {
    soundscapes.value = [...originalSoundscapes.value]
    return
  }

  const keyword = searchKeyword.value.toLowerCase()
  soundscapes.value = originalSoundscapes.value.filter(soundscape => {
    return soundscape.title.toLowerCase().includes(keyword) ||
           soundscape.description.toLowerCase().includes(keyword) ||
           getCategoryName(soundscape.categoryId).toLowerCase().includes(keyword)
  })
}

const getCategoryName = (categoryId) => {
  const category = categories.value.find(cat => cat.id === categoryId)
  return category ? category.name : '未分类'
}

const openAddModal = () => {
  newSoundscape.value = {
    title: '',
    description: '',
    categoryId: '',
    audioUrl: '',
    coverUrl: '',
    location: '',
    duration: 0
  }
  showAddModal.value = true
}

const closeAddModal = () => {
  showAddModal.value = false
}

const addSoundscape = () => {
  axios.post('/api/soundscape', newSoundscape.value)
    .then(response => {
      if (response.data) {
        fetchSoundscapes()
        closeAddModal()
        alert('音效添加成功')
      }
    })
    .catch(error => {
      console.error('添加音效失败:', error)
      alert('添加音效失败')
    })
}

const openEditModal = (soundscape) => {
  editSoundscape.value = {...soundscape}
  showEditModal.value = true
}

const closeEditModal = () => {
  showEditModal.value = false
}

const updateSoundscape = () => {
  axios.put('/api/soundscape', editSoundscape.value)
    .then(response => {
      if (response.data) {
        fetchSoundscapes()
        closeEditModal()
        alert('音效更新成功')
      }
    })
    .catch(error => {
      console.error('更新音效失败:', error)
      alert('更新音效失败')
    })
}

// 处理音频上传
const handleAudioUpload = (event) => {
  const file = event.target.files[0]
  if (!file) return

  uploadAudio(file)
    .then(response => {
      newSoundscape.value.audioUrl = response.data
      // 自动获取音频时长
      const audio = new Audio(response.data)
      audio.onloadedmetadata = () => {
        newSoundscape.value.duration = audio.duration
      }
      event.target.value = '' // 清空文件输入
    })
    .catch(error => {
      console.error('音频上传失败:', error)
      alert('音频上传失败')
    })
}

// 处理编辑页面的音频上传
const handleEditAudioUpload = (event) => {
  const file = event.target.files[0]
  if (!file) return

  // 如果已有音频URL，先删除旧文件
  if (editSoundscape.value.audioUrl) {
    const oldFileName = editSoundscape.value.audioUrl.split('/').pop()
    deleteAudio(oldFileName)
      .catch(error => {
        console.error('删除旧音频失败:', error)
        // 继续上传新文件，不中断流程
      })
  }

  uploadAudio(file)
    .then(response => {
      editSoundscape.value.audioUrl = response.data
      // 自动获取音频时长
      const audio = new Audio(response.data)
      audio.onloadedmetadata = () => {
        editSoundscape.value.duration = audio.duration
      }
      event.target.value = '' // 清空文件输入
    })
    .catch(error => {
      console.error('音频上传失败:', error)
      alert('音频上传失败')
    })
}

// 移除音频
const removeAudio = (type) => {
  if (type === 'new') {
    if (newSoundscape.value.audioUrl) {
      const fileName = newSoundscape.value.audioUrl.split('/').pop()
      deleteAudio(fileName)
        .catch(error => {
          console.error('删除音频失败:', error)
        })
      newSoundscape.value.audioUrl = ''
      newSoundscape.value.duration = 0
    }
  } else if (type === 'edit') {
    if (editSoundscape.value.audioUrl) {
      const fileName = editSoundscape.value.audioUrl.split('/').pop()
      deleteAudio(fileName)
        .catch(error => {
          console.error('删除音频失败:', error)
        })
      editSoundscape.value.audioUrl = ''
      editSoundscape.value.duration = 0
    }
  }
}

const deleteSoundscape = (id) => {
  if (confirm('确定要删除这个音效吗？')) {
    // 先获取音效信息，删除关联的音频文件
    axios.get(`/api/soundscape/${id}`)
      .then(response => {
        const soundscape = response.data
        if (soundscape && soundscape.audioUrl) {
          const fileName = soundscape.audioUrl.split('/').pop()
          return deleteAudio(fileName)
            .then(() => id)
            .catch(error => {
              console.error('删除音频文件失败:', error)
              return id // 继续删除音效记录
            })
        }
        return id
      })
      .then(id => {
        // 删除音效记录
        return axios.delete(`/api/soundscape/${id}`)
      })
      .then(response => {
        if (response.data) {
          fetchSoundscapes()
          alert('音效删除成功')
        }
      })
      .catch(error => {
        console.error('删除音效失败:', error)
        alert('删除音效失败')
      })
  }
}

const formatDate = (dateString) => {
  if (!dateString) return ''
  const date = new Date(dateString)
  return date.toLocaleDateString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit',
    second: '2-digit'
  })
}

const formatDuration = (durationInSeconds) => {
  if (!durationInSeconds || isNaN(durationInSeconds)) return '00:00'
  const minutes = Math.floor(durationInSeconds / 60)
  const seconds = Math.floor(durationInSeconds % 60)
  return `${minutes.toString().padStart(2, '0')}:${seconds.toString().padStart(2, '0')}`
}
</script>

<style scoped>
  .soundscape-management {
    font-family: 'Arial', sans-serif;
    max-width: 1200px;
    margin: 0 auto;
    padding: 20px;
  }

  .header-actions {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 20px;
  }

  .add-button {
    background-color: #4CAF50;
    color: white;
    border: none;
    padding: 8px 16px;
    border-radius: 4px;
    cursor: pointer;
  }

  .search-bar {
    margin-bottom: 20px;
  }

  .search-bar input {
    width: 100%;
    padding: 8px;
    border: 1px solid #ddd;
    border-radius: 4px;
  }

  .soundscape-table {
    width: 100%;
    border-collapse: collapse;
    background-color: white;
    box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
  }

  .soundscape-table th,
  .soundscape-table td {
    padding: 12px 15px;
    text-align: left;
    border-bottom: 1px solid #ddd;
  }

  .soundscape-table th {
    background-color: #f2f2f2;
    font-weight: 600;
  }

  .actions {
    display: flex;
    gap: 8px;
  }

  .edit-button {
    background-color: #2196F3;
    color: white;
    border: none;
    padding: 6px 12px;
    border-radius: 4px;
    cursor: pointer;
  }

  .delete-button {
    background-color: #f44336;
    color: white;
    border: none;
    padding: 6px 12px;
    border-radius: 4px;
    cursor: pointer;
  }

  .modal-overlay {
    position: fixed;
    top: 0;
    left: 0;
    width: 100%;
    height: 100%;
    background-color: rgba(0, 0, 0, 0.5);
    display: flex;
    justify-content: center;
    align-items: center;
    z-index: 1000;
  }

  .modal {
    background-color: white;
    padding: 0;
    border-radius: 8px;
    width: 500px;
    max-width: 90%;
    max-height: 90vh;
    box-shadow: 0 4px 6px rgba(0, 0, 0, 0.1);
    display: flex;
    flex-direction: column;
  }

  .modal-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 15px;
    border-bottom: 1px solid #ddd;
  }

  .modal-body {
    padding: 20px;
    overflow-y: auto;
    max-height: calc(90vh - 100px);
    flex-grow: 1;
  }

  .close-button {
    background: none;
    border: none;
    font-size: 24px;
    cursor: pointer;
    color: #777;
  }

  .form-group {
    margin-bottom: 16px;
  }

  .form-group label {
    display: block;
    margin-bottom: 8px;
    font-weight: bold;
  }

  .form-group input,
  .form-group textarea,
  .form-group select {
    width: 100%;
    padding: 8px;
    border: 1px solid #ddd;
    border-radius: 4px;
    box-sizing: border-box;
  }

  .form-group textarea {
    min-height: 100px;
    resize: vertical;
  }

  .form-actions {
    display: flex;
    justify-content: flex-end;
    gap: 10px;
    margin-top: 20px;
  }

  .cancel-button {
    background-color: #f2f2f2;
    border: none;
    padding: 8px 16px;
    border-radius: 4px;
    cursor: pointer;
  }

  .submit-button {
    background-color: #4CAF50;
    color: white;
    border: none;
    padding: 8px 16px;
    border-radius: 4px;
    cursor: pointer;
  }

  /* 音频上传相关样式 */
  .audio-preview {
    margin-top: 10px;
    padding: 10px;
    background-color: #f9f9f9;
    border-radius: 4px;
  }

  .audio-preview audio {
    width: 100%;
    margin-bottom: 10px;
  }

  .remove-audio {
    background-color: #f44336;
    color: white;
    border: none;
    padding: 4px 8px;
    border-radius: 4px;
    cursor: pointer;
    font-size: 12px;
  }
</style>