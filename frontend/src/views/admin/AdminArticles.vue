<template>
  <div class="bg-white rounded-lg shadow-sm">
    <div class="p-6 border-b flex items-center justify-between">
      <h3 class="text-lg font-semibold text-gray-800">文章管理</h3>
      <button @click="openAddModal" class="px-4 py-2 bg-blue-600 text-white rounded-lg hover:bg-blue-700 transition">
        新增文章
      </button>
    </div>
    
    <div class="p-6">
      <div class="flex items-center space-x-4 mb-6">
        <input v-model="searchKeyword" type="text" placeholder="搜索文章标题..." class="px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent outline-none transition w-64">
        <select v-model="searchCategory" class="px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent outline-none transition">
          <option value="">全部分类</option>
          <option v-for="cat in categories" :key="cat.id" :value="cat.id">{{ cat.name }}</option>
        </select>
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
              <th class="px-4 py-3 text-left text-sm font-medium text-gray-600">标题</th>
              <th class="px-4 py-3 text-left text-sm font-medium text-gray-600">分类</th>
              <th class="px-4 py-3 text-left text-sm font-medium text-gray-600">阅读数</th>
              <th class="px-4 py-3 text-left text-sm font-medium text-gray-600">点赞数</th>
              <th class="px-4 py-3 text-left text-sm font-medium text-gray-600">状态</th>
              <th class="px-4 py-3 text-left text-sm font-medium text-gray-600">创建时间</th>
              <th class="px-4 py-3 text-left text-sm font-medium text-gray-600">操作</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="article in articles" :key="article.id" class="border-b hover:bg-gray-50 transition">
              <td class="px-4 py-3 text-sm text-gray-800">{{ article.id }}</td>
              <td class="px-4 py-3 text-sm text-gray-800 max-w-xs truncate">{{ article.title }}</td>
              <td class="px-4 py-3 text-sm text-gray-500">{{ article.categoryName }}</td>
              <td class="px-4 py-3 text-sm text-gray-500">{{ article.viewCount }}</td>
              <td class="px-4 py-3 text-sm text-gray-500">{{ article.likeCount }}</td>
              <td class="px-4 py-3">
                <span :class="['px-2 py-1 text-xs rounded-full', 
                  article.status === 1 ? 'bg-green-100 text-green-600' : 
                  article.status === 0 ? 'bg-orange-100 text-orange-600' : 
                  'bg-gray-100 text-gray-600']">
                  {{ article.status === 1 ? '已发布' : article.status === 0 ? '待审核' : '已下架' }}
                </span>
              </td>
              <td class="px-4 py-3 text-sm text-gray-500">{{ article.createTime }}</td>
              <td class="px-4 py-3">
                <button @click="viewArticle(article)" class="px-3 py-1 text-sm text-blue-600 hover:text-blue-700">查看</button>
                <button @click="editArticle(article)" class="px-3 py-1 text-sm text-green-600 hover:text-green-700 mx-2">编辑</button>
                <button v-if="article.status === 0" @click="approveArticle(article)" class="px-3 py-1 text-sm text-green-600 hover:text-green-700 bg-green-50 rounded">审核通过</button>
                <button v-else @click="toggleStatus(article)" class="px-3 py-1 text-sm text-yellow-600 hover:text-yellow-700">{{ article.status === 1 ? '下架' : '上架' }}</button>
                <button @click="deleteArticle(article.id)" class="px-3 py-1 text-sm text-red-600 hover:text-red-700 ml-2">删除</button>
              </td>
            </tr>
          </tbody>
        </table>
        
        <div v-if="articles.length === 0" class="text-center text-gray-500 py-12">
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
    <div class="bg-white rounded-lg shadow-xl w-full max-w-3xl max-h-[90vh] overflow-hidden">
      <div class="flex items-center justify-between p-4 border-b">
        <h3 class="text-lg font-semibold text-gray-800">{{ isEdit ? '编辑文章' : '新增文章' }}</h3>
        <button @click="closeModal" class="text-gray-400 hover:text-gray-600">
          <svg class="w-6 h-6" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12"></path>
          </svg>
        </button>
      </div>
      
      <div class="p-6 overflow-y-auto max-h-[calc(90vh-80px)]">
        <div class="space-y-4">
          <div>
            <label class="block text-sm font-medium text-gray-700 mb-1">标题</label>
            <input v-model="form.title" type="text" placeholder="请输入文章标题" class="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent outline-none transition">
          </div>
          
          <div>
            <label class="block text-sm font-medium text-gray-700 mb-1">分类</label>
            <select v-model="form.categoryId" class="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent outline-none transition">
              <option value="">请选择分类</option>
              <option v-for="cat in categories" :key="cat.id" :value="cat.id">{{ cat.name }}</option>
            </select>
          </div>
          
          <div>
            <label class="block text-sm font-medium text-gray-700 mb-1">摘要</label>
            <textarea v-model="form.summary" placeholder="请输入文章摘要" rows="3" class="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent outline-none transition resize-none"></textarea>
          </div>
          
          <div>
            <label class="block text-sm font-medium text-gray-700 mb-1">内容</label>
            <textarea v-model="form.content" placeholder="请输入文章内容（支持Markdown）" rows="10" class="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent outline-none transition resize-none font-mono text-sm"></textarea>
          </div>
          
          <div>
            <label class="block text-sm font-medium text-gray-700 mb-1">状态</label>
            <select v-model="form.status" class="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent outline-none transition">
              <option :value="0">草稿</option>
              <option :value="1">已发布</option>
            </select>
          </div>
        </div>
      </div>
      
      <div class="p-4 border-t flex justify-end space-x-3">
        <button @click="closeModal" class="px-4 py-2 bg-gray-100 text-gray-600 rounded-lg hover:bg-gray-200 transition">
          取消
        </button>
        <button @click="saveArticle" class="px-4 py-2 bg-blue-600 text-white rounded-lg hover:bg-blue-700 transition">
          {{ isEdit ? '保存修改' : '发布文章' }}
        </button>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { adminApi } from '@/api/admin'
import { ElMessage } from 'element-plus'

const articles = ref<any[]>([])
const categories = ref<any[]>([])
const searchKeyword = ref('')
const searchCategory = ref('')
const showModal = ref(false)
const isEdit = ref(false)
const currentPage = ref(1)
const totalPages = ref(1)

const form = reactive({
  title: '',
  categoryId: '',
  summary: '',
  content: '',
  status: 0
})

onMounted(() => {
  fetchArticles()
  fetchCategories()
})

async function fetchArticles() {
  const response = await adminApi.getArticleList({
    keyword: searchKeyword.value,
    categoryId: searchCategory.value || undefined,
    page: currentPage.value,
    pageSize: 10
  })
  if (response.code === 1) {
    articles.value = response.data.list || response.data
    totalPages.value = response.data.pages || 1
    if (!response.data.list) {
      totalPages.value = 1
    }
  }
}

async function fetchCategories() {
  const response = await adminApi.getCategoryList()
  if (response.code === 1) {
    categories.value = response.data
  }
}

function handleSearch() {
  currentPage.value = 1
  fetchArticles()
}

function resetSearch() {
  searchKeyword.value = ''
  searchCategory.value = ''
  currentPage.value = 1
  fetchArticles()
}

function prevPage() {
  if (currentPage.value > 1) {
    currentPage.value--
    fetchArticles()
  }
}

function nextPage() {
  if (currentPage.value < totalPages.value) {
    currentPage.value++
    fetchArticles()
  }
}

function openAddModal() {
  form.title = ''
  form.categoryId = ''
  form.summary = ''
  form.content = ''
  form.status = 1
  isEdit.value = false
  showModal.value = true
}

function editArticle(article: any) {
  form.title = article.title
  form.categoryId = article.categoryId
  form.summary = article.summary
  form.content = article.content
  form.status = article.status
  isEdit.value = true
  showModal.value = true
}

function viewArticle(article: any) {
  form.title = article.title
  form.categoryId = article.categoryId
  form.summary = article.summary
  form.content = article.content
  form.status = article.status
  isEdit.value = false
  showModal.value = true
}

async function saveArticle() {
  if (!form.title || !form.categoryId || !form.content) {
    ElMessage.error('请填写完整信息')
    return
  }
  
  const data = {
    title: form.title,
    categoryId: parseInt(form.categoryId),
    summary: form.summary,
    content: form.content,
    status: form.status
  }
  
  if (isEdit.value) {
    const response = await adminApi.updateArticle({
      ...data,
      id: articles.value.find(a => a.title === form.title)?.id
    })
    if (response.code === 1) {
      ElMessage.success('修改成功')
    }
  } else {
    const response = await adminApi.addArticle(data)
    if (response.code === 1) {
      ElMessage.success('发布成功')
    }
  }
  
  closeModal()
  fetchArticles()
}

async function toggleStatus(article: any) {
  const response = await adminApi.updateArticleStatus({
    id: article.id,
    status: article.status === 1 ? 0 : 1
  })
  if (response.code === 1) {
    article.status = article.status === 1 ? 0 : 1
    ElMessage.success(article.status === 1 ? '已上架' : '已下架')
  }
}

async function approveArticle(article: any) {
  const response = await adminApi.updateArticleStatus({
    id: article.id,
    status: 1
  })
  if (response.code === 1) {
    article.status = 1
    ElMessage.success('审核通过，文章已发布')
  }
}

async function deleteArticle(id: number) {
  if (!confirm('确定要删除该文章吗？')) return
  
  const response = await adminApi.deleteArticle(id)
  if (response.code === 1) {
    ElMessage.success('删除成功')
    fetchArticles()
  }
}

function closeModal() {
  showModal.value = false
}
</script>
