<template>
  <div class="bg-white rounded-lg shadow-sm">
    <div class="p-6 border-b">
      <h3 class="text-lg font-semibold text-gray-800">评论管理</h3>
    </div>
    
    <div class="p-6">
      <div class="overflow-x-auto">
        <table class="w-full">
          <thead>
            <tr class="bg-gray-50">
              <th class="px-4 py-3 text-left text-sm font-medium text-gray-600">ID</th>
              <th class="px-4 py-3 text-left text-sm font-medium text-gray-600">用户</th>
              <th class="px-4 py-3 text-left text-sm font-medium text-gray-600">文章ID</th>
              <th class="px-4 py-3 text-left text-sm font-medium text-gray-600">内容</th>
              <th class="px-4 py-3 text-left text-sm font-medium text-gray-600">创建时间</th>
              <th class="px-4 py-3 text-left text-sm font-medium text-gray-600">操作</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="comment in comments" :key="comment.id" class="border-b hover:bg-gray-50 transition">
              <td class="px-4 py-3 text-sm text-gray-800">{{ comment.id }}</td>
              <td class="px-4 py-3 text-sm text-gray-800">{{ comment.username }}</td>
              <td class="px-4 py-3 text-sm text-gray-500">{{ comment.articleId }}</td>
              <td class="px-4 py-3 text-sm text-gray-500 max-w-xs truncate">{{ comment.content }}</td>
              <td class="px-4 py-3 text-sm text-gray-500">{{ comment.createTime }}</td>
              <td class="px-4 py-3">
                <button @click="deleteComment(comment.id)" class="px-3 py-1 text-sm text-red-600 hover:text-red-700">删除</button>
              </td>
            </tr>
          </tbody>
        </table>
        
        <div v-if="comments.length === 0" class="text-center text-gray-500 py-12">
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
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { adminApi } from '@/api/admin'
import { ElMessage } from 'element-plus'

const comments = ref<any[]>([])
const currentPage = ref(1)
const totalPages = ref(1)

onMounted(() => {
  fetchComments()
})

async function fetchComments() {
  const response = await adminApi.getCommentList({
    page: currentPage.value,
    pageSize: 10
  })
  if (response.code === 1) {
    comments.value = response.data.list || response.data
    totalPages.value = response.data.pages || 1
    if (!response.data.list) {
      totalPages.value = 1
    }
  }
}

function prevPage() {
  if (currentPage.value > 1) {
    currentPage.value--
    fetchComments()
  }
}

function nextPage() {
  if (currentPage.value < totalPages.value) {
    currentPage.value++
    fetchComments()
  }
}

async function deleteComment(id: number) {
  if (!confirm('确定要删除该评论吗？')) return
  
  const response = await adminApi.deleteComment(id)
  if (response.code === 1) {
    ElMessage.success('删除成功')
    fetchComments()
  }
}
</script>
