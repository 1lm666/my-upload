<template>
  <div class="bg-white rounded-lg shadow-sm">
    <div class="p-6 border-b flex items-center justify-between">
      <h3 class="text-lg font-semibold text-gray-800">用户列表</h3>
    </div>
    
    <div class="p-6">
      <div class="flex items-center space-x-4 mb-6">
        <input v-model="searchKeyword" type="text" placeholder="搜索用户名..." class="px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent outline-none transition w-64">
        <button @click="handleSearch" class="px-4 py-2 bg-blue-600 text-white rounded-lg hover:bg-blue-700 transition">
          搜索
        </button>
        <button @click="resetSearch" class="px-4 py-2 bg-gray-100 text-gray-600 rounded-lg hover:bg-gray-200 transition">
          重置
        </button>
      </div>

      <div class="overflow-x-auto">
        <table class="w-full">
          <thead>
            <tr class="bg-gray-50">
              <th class="px-4 py-3 text-left text-sm font-medium text-gray-600">ID</th>
              <th class="px-4 py-3 text-left text-sm font-medium text-gray-600">用户名</th>
              <th class="px-4 py-3 text-left text-sm font-medium text-gray-600">邮箱</th>
              <th class="px-4 py-3 text-left text-sm font-medium text-gray-600">创建时间</th>
              <th class="px-4 py-3 text-left text-sm font-medium text-gray-600">操作</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="user in users" :key="user.id" class="border-b hover:bg-gray-50 transition">
              <td class="px-4 py-3 text-sm text-gray-800">{{ user.id }}</td>
              <td class="px-4 py-3 text-sm text-gray-800">{{ user.username }}</td>
              <td class="px-4 py-3 text-sm text-gray-500">{{ user.email || '-' }}</td>
              <td class="px-4 py-3 text-sm text-gray-500">{{ user.createTime }}</td>
              <td class="px-4 py-3">
                <button @click="viewUser(user)" class="px-3 py-1 text-sm text-blue-600 hover:text-blue-700">查看</button>
                <button @click="editUser(user)" class="px-3 py-1 text-sm text-green-600 hover:text-green-700 mx-2">编辑</button>
                <button @click="deleteUser(user.id)" class="px-3 py-1 text-sm text-red-600 hover:text-red-700">删除</button>
              </td>
            </tr>
          </tbody>
        </table>
        
        <div v-if="users.length === 0" class="text-center text-gray-500 py-12">
          暂无数据
        </div>
      </div>

      <div class="mt-6 flex items-center justify-end">
        <button @click="prevPage" :disabled="currentPage === 1" class="px-4 py-2 bg-gray-100 text-gray-600 rounded-lg hover:bg-gray-200 transition disabled:opacity-50 disabled:cursor-not-allowed">
          上一页
        </button>
        <span class="px-4 text-gray-600">{{ currentPage }} / {{ totalPages }}</span>
        <button @click="nextPage" :disabled="currentPage >= totalPages" class="px-4 py-2 bg-gray-100 text-gray-600 rounded-lg hover:bg-gray-200 transition disabled:opacity-50 disabled:cursor-not-allowed">
          下一页
        </button>
      </div>
    </div>
  </div>

  <div v-if="showModal" class="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50">
    <div class="bg-white rounded-lg shadow-xl w-full max-w-md p-6">
      <div class="flex items-center justify-between mb-6">
        <h3 class="text-lg font-semibold text-gray-800">{{ isEdit ? '编辑用户' : '用户详情' }}</h3>
        <button @click="closeModal" class="text-gray-400 hover:text-gray-600">
          <svg class="w-6 h-6" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12"></path>
          </svg>
        </button>
      </div>
      
      <div v-if="!isEdit" class="space-y-4">
        <div class="flex justify-between">
          <span class="text-gray-500">ID</span>
          <span class="text-gray-800">{{ selectedUser?.id }}</span>
        </div>
        <div class="flex justify-between">
          <span class="text-gray-500">用户名</span>
          <span class="text-gray-800">{{ selectedUser?.username }}</span>
        </div>
        <div class="flex justify-between">
          <span class="text-gray-500">邮箱</span>
          <span class="text-gray-800">{{ selectedUser?.email || '-' }}</span>
        </div>
        <div class="flex justify-between">
          <span class="text-gray-500">创建时间</span>
          <span class="text-gray-800">{{ selectedUser?.createTime }}</span>
        </div>
      </div>
      
      <div v-else class="space-y-4">
        <div>
          <label class="block text-sm font-medium text-gray-700 mb-1">用户名</label>
          <input v-model="form.username" type="text" class="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent outline-none transition">
        </div>
        <div>
          <label class="block text-sm font-medium text-gray-700 mb-1">邮箱</label>
          <input v-model="form.email" type="email" class="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent outline-none transition">
        </div>
      </div>
      
      <div class="flex justify-end space-x-3 mt-6">
        <button @click="closeModal" class="px-4 py-2 bg-gray-100 text-gray-600 rounded-lg hover:bg-gray-200 transition">
          取消
        </button>
        <button v-if="isEdit" @click="saveUser" class="px-4 py-2 bg-blue-600 text-white rounded-lg hover:bg-blue-700 transition">
          保存
        </button>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { adminApi } from '@/api/admin'
import { ElMessage } from 'element-plus'

const users = ref<any[]>([])
const searchKeyword = ref('')
const showModal = ref(false)
const isEdit = ref(false)
const selectedUser = ref<any>(null)
const currentPage = ref(1)
const totalPages = ref(1)

const form = reactive({
  username: '',
  email: ''
})

onMounted(() => {
  fetchUsers()
})

async function fetchUsers() {
  const response = await adminApi.getUserList({ 
    keyword: searchKeyword.value,
    page: currentPage.value,
    pageSize: 10
  })
  if (response.code === 1) {
    users.value = response.data.list || response.data
    totalPages.value = response.data.pages || 1
    if (!response.data.list) {
      totalPages.value = 1
    }
  }
}

function handleSearch() {
  currentPage.value = 1
  fetchUsers()
}

function resetSearch() {
  searchKeyword.value = ''
  currentPage.value = 1
  fetchUsers()
}

function prevPage() {
  if (currentPage.value > 1) {
    currentPage.value--
    fetchUsers()
  }
}

function nextPage() {
  if (currentPage.value < totalPages.value) {
    currentPage.value++
    fetchUsers()
  }
}

function viewUser(user: any) {
  selectedUser.value = user
  isEdit.value = false
  showModal.value = true
}

function editUser(user: any) {
  selectedUser.value = user
  form.username = user.username
  form.email = user.email || ''
  isEdit.value = true
  showModal.value = true
}

async function saveUser() {
  if (!form.username) {
    ElMessage.error('请填写用户名')
    return
  }
  
  const response = await adminApi.updateUser({
    id: selectedUser.value.id,
    username: form.username,
    email: form.email
  })
  
  if (response.code === 1) {
    ElMessage.success('修改成功')
    closeModal()
    fetchUsers()
  }
}

async function deleteUser(id: number) {
  if (!confirm('确定要删除该用户吗？')) return
  
  const response = await adminApi.deleteUser(id)
  if (response.code === 1) {
    ElMessage.success('删除成功')
    fetchUsers()
  }
}

function closeModal() {
  showModal.value = false
  selectedUser.value = null
  isEdit.value = false
  form.username = ''
  form.email = ''
}
</script>
