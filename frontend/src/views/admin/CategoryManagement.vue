<template>
  <div class="category-management">
    <div class="header-actions">
      <h2>分类管理</h2>
      <button @click="openAddModal" class="add-button">添加分类</button>
    </div>

    <div class="search-bar">
      <input
        type="text"
        v-model="searchKeyword"
        placeholder="搜索分类..."
        @input="handleSearch"
      >
    </div>

    <table class="category-table">
      <thead>
        <tr>
          <th>ID</th>
          <th>分类名称</th>
          <th>描述</th>
          <th>排序</th>
          <th>创建时间</th>
          <th>操作</th>
        </tr>
      </thead>
      <tbody>
        <tr v-for="category in categories" :key="category.id">
          <td>{{ category.id }}</td>
          <td>{{ category.name }}</td>
          <td>{{ category.description }}</td>
          <td>{{ category.sort }}</td>
          <td>{{ formatDate(category.createTime) }}</td>
          <td class="actions">
            <button @click="openEditModal(category)" class="edit-button">编辑</button>
            <button @click="deleteCategory(category.id)" class="delete-button">删除</button>
          </td>
        </tr>
      </tbody>
    </table>

    <!-- 添加分类弹窗 -->
    <div v-if="showAddModal" class="modal-overlay">
      <div class="modal">
        <div class="modal-header">
          <h3>添加分类</h3>
          <button @click="closeAddModal" class="close-button">&times;</button>
        </div>
        <div class="modal-body">
          <form @submit.prevent="addCategory">
            <div class="form-group">
              <label for="name">分类名称</label>
              <input type="text" id="name" v-model="newCategory.name" required>
            </div>
            <div class="form-group">
              <label for="description">描述</label>
              <textarea id="description" v-model="newCategory.description"></textarea>
            </div>
            <div class="form-group">
              <label for="sort">排序</label>
              <input type="number" id="sort" v-model="newCategory.sort" min="0" required>
            </div>
            <div class="form-actions">
              <button type="button" @click="closeAddModal" class="cancel-button">取消</button>
              <button type="submit" class="submit-button">添加</button>
            </div>
          </form>
        </div>
      </div>
    </div>

    <!-- 编辑分类弹窗 -->
    <div v-if="showEditModal" class="modal-overlay">
      <div class="modal">
        <div class="modal-header">
          <h3>编辑分类</h3>
          <button @click="closeEditModal" class="close-button">&times;</button>
        </div>
        <div class="modal-body">
          <form @submit.prevent="updateCategory">
            <div class="form-group">
              <label for="editName">分类名称</label>
              <input type="text" id="editName" v-model="editCategory.name" required>
            </div>
            <div class="form-group">
              <label for="editDescription">描述</label>
              <textarea id="editDescription" v-model="editCategory.description"></textarea>
            </div>
            <div class="form-group">
              <label for="editSort">排序</label>
              <input type="number" id="editSort" v-model="editCategory.sort" min="0" required>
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

// 定义状态
const categories = ref([])
const searchKeyword = ref('')
const showAddModal = ref(false)
const showEditModal = ref(false)
const newCategory = ref({
  name: '',
  description: '',
  sort: 0
})
const editCategory = ref({})
const originalCategories = ref([])

// 生命周期钩子
onMounted(() => {
  fetchCategories()
})

// 方法
const fetchCategories = () => {
  axios.get('/api/category')
    .then(response => {
      categories.value = response.data
      originalCategories.value = [...response.data]
    })
    .catch(error => {
      console.error('获取分类列表失败:', error)
    })
}

const handleSearch = () => {
  if (searchKeyword.value.trim() === '') {
    categories.value = [...originalCategories.value]
    return
  }

  const keyword = searchKeyword.value.toLowerCase()
  categories.value = originalCategories.value.filter(category => {
    return category.name.toLowerCase().includes(keyword) ||
           category.description.toLowerCase().includes(keyword)
  })
}

const openAddModal = () => {
  newCategory.value = {
    name: '',
    description: '',
    sort: 0
  }
  showAddModal.value = true
}

const closeAddModal = () => {
  showAddModal.value = false
}

const addCategory = () => {
  axios.post('/api/category', newCategory.value)
    .then(response => {
      if (response.data) {
        fetchCategories()
        closeAddModal()
        alert('分类添加成功')
      }
    })
    .catch(error => {
      console.error('添加分类失败:', error)
      alert('添加分类失败')
    })
}

const openEditModal = (category) => {
  editCategory.value = {...category}
  showEditModal.value = true
}

const closeEditModal = () => {
  showEditModal.value = false
}

const updateCategory = () => {
  axios.put('/api/category', editCategory.value)
    .then(response => {
      if (response.data) {
        fetchCategories()
        closeEditModal()
        alert('分类更新成功')
      }
    })
    .catch(error => {
      console.error('更新分类失败:', error)
      alert('更新分类失败')
    })
}

const deleteCategory = (id) => {
  if (confirm('确定要删除这个分类吗？')) {
    axios.delete(`/api/category/${id}`)
      .then(response => {
        if (response.data) {
          fetchCategories()
          alert('分类删除成功')
        }
      })
      .catch(error => {
        console.error('删除分类失败:', error)
        alert('删除分类失败')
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
</script>

<style scoped>
.category-management {
  padding: 20px;
}

.header-actions {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.add-button {
  padding: 10px 15px;
  background-color: #2ecc71;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
}

.search-bar {
  margin-bottom: 20px;
}

.search-bar input {
  width: 100%;
  padding: 10px;
  border: 1px solid #ddd;
  border-radius: 4px;
  font-size: 1rem;
}

.category-table {
  width: 100%;
  border-collapse: collapse;
  background-color: white;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
}

.category-table th,
.category-table td {
  padding: 12px 15px;
  text-align: left;
  border-bottom: 1px solid #ddd;
}

.category-table th {
  background-color: #f5f5f5;
  font-weight: 600;
}

.actions {
  display: flex;
  gap: 10px;
}

.edit-button {
  padding: 6px 12px;
  background-color: #3498db;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
}

.delete-button {
  padding: 6px 12px;
  background-color: #e74c3c;
  color: white;
  border: none;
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
  border-radius: 8px;
  width: 500px;
  max-width: 90%;
  box-shadow: 0 4px 6px rgba(0, 0, 0, 0.1);
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 15px;
  border-bottom: 1px solid #ddd;
}

.close-button {
  background: none;
  border: none;
  font-size: 1.5rem;
  cursor: pointer;
  color: #777;
}

.modal-body {
  padding: 20px;
}

.form-group {
  margin-bottom: 20px;
}

.form-group label {
  display: block;
  margin-bottom: 8px;
  font-weight: 600;
}

.form-group input,
.form-group textarea {
  width: 100%;
  padding: 10px;
  border: 1px solid #ddd;
  border-radius: 4px;
  font-size: 1rem;
}

.form-group textarea {
  min-height: 100px;
  resize: vertical;
}

.form-actions {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  margin-top: 30px;
}

.cancel-button {
  padding: 10px 15px;
  background-color: #ddd;
  color: #333;
  border: none;
  border-radius: 4px;
  cursor: pointer;
}

.submit-button {
  padding: 10px 15px;
  background-color: #2ecc71;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
}
</style>