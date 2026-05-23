<template>
  <div class="bg-white rounded-lg shadow-sm">
    <div class="p-6 border-b flex items-center justify-between">
      <h3 class="text-lg font-semibold text-gray-800">分类管理</h3>
      <button @click="openAddModal" class="px-4 py-2 bg-blue-600 text-white rounded-lg hover:bg-blue-700 transition">
        新增分类
      </button>
    </div>
    
    <div class="p-6">
      <div class="overflow-x-auto">
        <table class="w-full">
          <thead>
            <tr class="bg-gray-50">
              <th class="px-4 py-3 text-left text-sm font-medium text-gray-600">ID</th>
              <th class="px-4 py-3 text-left text-sm font-medium text-gray-600">名称</th>
              <th class="px-4 py-3 text-left text-sm font-medium text-gray-600">描述</th>
              <th class="px-4 py-3 text-left text-sm font-medium text-gray-600">创建时间</th>
              <th class="px-4 py-3 text-left text-sm font-medium text-gray-600">操作</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="category in categories" :key="category.id" class="border-b hover:bg-gray-50 transition">
              <td class="px-4 py-3 text-sm text-gray-800">{{ category.id }}</td>
              <td class="px-4 py-3 text-sm text-gray-800">{{ category.name }}</td>
              <td class="px-4 py-3 text-sm text-gray-500">{{ category.description || '-' }}</td>
              <td class="px-4 py-3 text-sm text-gray-500">{{ category.createTime }}</td>
              <td class="px-4 py-3">
                <button @click="editCategory(category)" class="px-3 py-1 text-sm text-green-600 hover:text-green-700">编辑</button>
                <button @click="deleteCategory(category.id)" class="px-3 py-1 text-sm text-red-600 hover:text-red-700 ml-2">删除</button>
              </td>
            </tr>
          </tbody>
        </table>
        
        <div v-if="categories.length === 0" class="text-center text-gray-500 py-12">
          暂无数据
        </div>
      </div>
    </div>
  </div>

  <div v-if="showModal" class="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50">
    <div class="bg-white rounded-lg shadow-xl w-full max-w-md p-6">
      <div class="flex items-center justify-between mb-6">
        <h3 class="text-lg font-semibold text-gray-800">{{ isEdit ? '编辑分类' : '新增分类' }}</h3>
        <button @click="closeModal" class="text-gray-400 hover:text-gray-600">
          <svg class="w-6 h-6" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12"></path>
          </svg>
        </button>
      </div>
      
      <div class="space-y-4">
        <div>
          <label class="block text-sm font-medium text-gray-700 mb-1">名称</label>
          <input v-model="form.name" type="text" placeholder="请输入分类名称" class="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent outline-none transition">
        </div>
        <div>
          <label class="block text-sm font-medium text-gray-700 mb-1">描述</label>
          <textarea v-model="form.description" placeholder="请输入分类描述" rows="3" class="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent outline-none transition resize-none"></textarea>
        </div>
      </div>
      
      <div class="flex justify-end space-x-3 mt-6">
        <button @click="closeModal" class="px-4 py-2 bg-gray-100 text-gray-600 rounded-lg hover:bg-gray-200 transition">
          取消
        </button>
        <button @click="saveCategory" class="px-4 py-2 bg-blue-600 text-white rounded-lg hover:bg-blue-700 transition">
          {{ isEdit ? '保存修改' : '新增分类' }}
        </button>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { adminApi } from '@/api/admin'
import { ElMessage } from 'element-plus'

const categories = ref<any[]>([])
const showModal = ref(false)
const isEdit = ref(false)

const form = reactive({
  id: '',
  name: '',
  description: ''
})

onMounted(() => {
  fetchCategories()
})

async function fetchCategories() {
  const response = await adminApi.getCategoryList()
  if (response.code === 1) {
    categories.value = response.data
  }
}

function openAddModal() {
  form.id = ''
  form.name = ''
  form.description = ''
  isEdit.value = false
  showModal.value = true
}

function editCategory(category: any) {
  form.id = category.id
  form.name = category.name
  form.description = category.description || ''
  isEdit.value = true
  showModal.value = true
}

async function saveCategory() {
  if (!form.name) {
    ElMessage.error('请填写分类名称')
    return
  }
  
  const data = {
    name: form.name,
    description: form.description
  }
  
  if (isEdit.value) {
    const response = await adminApi.updateCategory({ ...data, id: form.id })
    if (response.code === 1) {
      ElMessage.success('修改成功')
    }
  } else {
    const response = await adminApi.addCategory(data)
    if (response.code === 1) {
      ElMessage.success('新增成功')
    }
  }
  
  closeModal()
  fetchCategories()
}

async function deleteCategory(id: number) {
  if (!confirm('确定要删除该分类吗？')) return
  
  const response = await adminApi.deleteCategory(id)
  if (response.code === 1) {
    ElMessage.success('删除成功')
    fetchCategories()
  }
}

function closeModal() {
  showModal.value = false
}
</script>
