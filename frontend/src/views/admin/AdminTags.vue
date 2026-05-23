<template>
  <div class="bg-white rounded-lg shadow-sm">
    <div class="p-6 border-b flex items-center justify-between">
      <h3 class="text-lg font-semibold text-gray-800">标签管理</h3>
      <button @click="openAddModal" class="px-4 py-2 bg-blue-600 text-white rounded-lg hover:bg-blue-700 transition">
        新增标签
      </button>
    </div>
    
    <div class="p-6">
      <div class="flex flex-wrap gap-2 mb-6">
        <span v-for="tag in tags" :key="tag.id" class="inline-flex items-center space-x-2 px-3 py-2 bg-blue-50 text-blue-600 rounded-full">
          <span>{{ tag.name }}</span>
          <button @click="editTag(tag)" class="text-xs hover:text-blue-800">编辑</button>
          <button @click="deleteTag(tag.id)" class="text-xs hover:text-red-500 ml-1">删除</button>
        </span>
      </div>
      
      <div v-if="tags.length === 0" class="text-center text-gray-500 py-12">
        暂无数据
      </div>
    </div>
  </div>

  <div v-if="showModal" class="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50">
    <div class="bg-white rounded-lg shadow-xl w-full max-w-md p-6">
      <div class="flex items-center justify-between mb-6">
        <h3 class="text-lg font-semibold text-gray-800">{{ isEdit ? '编辑标签' : '新增标签' }}</h3>
        <button @click="closeModal" class="text-gray-400 hover:text-gray-600">
          <svg class="w-6 h-6" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12"></path>
          </svg>
        </button>
      </div>
      
      <div class="space-y-4">
        <div>
          <label class="block text-sm font-medium text-gray-700 mb-1">名称</label>
          <input v-model="form.name" type="text" placeholder="请输入标签名称" class="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent outline-none transition">
        </div>
      </div>
      
      <div class="flex justify-end space-x-3 mt-6">
        <button @click="closeModal" class="px-4 py-2 bg-gray-100 text-gray-600 rounded-lg hover:bg-gray-200 transition">
          取消
        </button>
        <button @click="saveTag" class="px-4 py-2 bg-blue-600 text-white rounded-lg hover:bg-blue-700 transition">
          {{ isEdit ? '保存修改' : '新增标签' }}
        </button>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { adminApi } from '@/api/admin'
import { ElMessage } from 'element-plus'

const tags = ref<any[]>([])
const showModal = ref(false)
const isEdit = ref(false)

const form = reactive({
  id: '',
  name: ''
})

onMounted(() => {
  fetchTags()
})

async function fetchTags() {
  const response = await adminApi.getTagList()
  if (response.code === 1) {
    tags.value = response.data
  }
}

function openAddModal() {
  form.id = ''
  form.name = ''
  isEdit.value = false
  showModal.value = true
}

function editTag(tag: any) {
  form.id = tag.id
  form.name = tag.name
  isEdit.value = true
  showModal.value = true
}

async function saveTag() {
  if (!form.name) {
    ElMessage.error('请填写标签名称')
    return
  }
  
  const data = {
    name: form.name
  }
  
  if (isEdit.value) {
    const response = await adminApi.updateTag({ ...data, id: form.id })
    if (response.code === 1) {
      ElMessage.success('修改成功')
    }
  } else {
    const response = await adminApi.addTag(data)
    if (response.code === 1) {
      ElMessage.success('新增成功')
    }
  }
  
  closeModal()
  fetchTags()
}

async function deleteTag(id: number) {
  if (!confirm('确定要删除该标签吗？')) return
  
  const response = await adminApi.deleteTag(id)
  if (response.code === 1) {
    ElMessage.success('删除成功')
    fetchTags()
  }
}

function closeModal() {
  showModal.value = false
}
</script>
