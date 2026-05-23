<template>
  <div class="bg-white rounded-lg shadow-sm p-6">
    <div class="flex items-center justify-between mb-6">
      <div class="flex items-center space-x-4">
        <div class="w-16 h-16 bg-gradient-to-br from-blue-400 to-purple-500 rounded-full flex items-center justify-center text-white text-xl font-bold">
          {{ (userInfo?.nickname || userInfo?.username || 'U').charAt(0).toUpperCase() }}
        </div>
        <div>
          <h3 class="text-lg font-semibold text-gray-800">{{ userInfo?.nickname || userInfo?.username || '用户' }}</h3>
          <p class="text-gray-500 text-sm">欢迎回来</p>
        </div>
      </div>
      <router-link to="/user/article/new" class="px-4 py-2 bg-gradient-to-r from-blue-500 to-purple-600 text-white rounded-lg hover:shadow-lg transition">
        + 发布文章
      </router-link>
    </div>
    
    <div class="grid grid-cols-3 gap-4">
      <div class="bg-blue-50 rounded-lg p-4 text-center">
        <p class="text-2xl font-bold text-blue-600">{{ totalArticles }}</p>
        <p class="text-gray-500 text-sm mt-1">发布文章</p>
      </div>
      <div class="bg-green-50 rounded-lg p-4 text-center">
        <p class="text-2xl font-bold text-green-600">{{ totalComments }}</p>
        <p class="text-gray-500 text-sm mt-1">发表评论</p>
      </div>
      <div class="bg-purple-50 rounded-lg p-4 text-center">
        <p class="text-2xl font-bold text-purple-600">{{ totalLikes }}</p>
        <p class="text-gray-500 text-sm mt-1">获得点赞</p>
      </div>
    </div>
  </div>

  <div class="bg-white rounded-lg shadow-sm p-6 mt-6">
    <div class="flex items-center justify-between mb-6">
      <h3 class="text-lg font-semibold text-gray-800">我的文章</h3>
      <div class="flex items-center space-x-2">
        <button @click="prevPage" :disabled="currentPage === 1" class="px-3 py-1 bg-gray-100 text-gray-600 rounded-lg hover:bg-gray-200 transition disabled:opacity-50">
          上一页
        </button>
        <span class="text-gray-600 px-2">{{ currentPage }} / {{ totalPages }}</span>
        <button @click="nextPage" :disabled="currentPage >= totalPages" class="px-3 py-1 bg-gray-100 text-gray-600 rounded-lg hover:bg-gray-200 transition disabled:opacity-50">
          下一页
        </button>
      </div>
    </div>

    <div v-if="articles.length > 0" class="space-y-4">
      <div v-for="article in articles" :key="article.id" class="border border-gray-200 rounded-lg p-4 hover:shadow-md transition">
        <div class="flex items-start justify-between">
          <div class="flex-1">
            <h4 class="text-lg font-semibold text-gray-800">{{ article.title }}</h4>
            <p class="text-gray-500 text-sm mt-2 line-clamp-2">{{ article.summary }}</p>
            <div class="flex items-center space-x-4 mt-3 text-sm text-gray-400">
              <span>{{ article.createTime }}</span>
              <span>阅读 {{ article.viewCount }}</span>
              <span>点赞 {{ article.likeCount }}</span>
              <span :class="article.status === 1 ? 'text-green-600' : 'text-orange-500'">
                {{ article.status === 1 ? '已发布' : '待审核' }}
              </span>
            </div>
          </div>
          <div class="flex items-center space-x-2 ml-4">
            <button @click="editArticle(article.id)" class="px-3 py-1 text-blue-600 hover:bg-blue-50 rounded transition text-sm">
              编辑
            </button>
            <button @click="deleteArticle(article.id, article.title)" class="px-3 py-1 text-red-600 hover:bg-red-50 rounded transition text-sm">
              删除
            </button>
          </div>
        </div>
      </div>
    </div>

    <div v-else class="text-center py-12 text-gray-500">
      <svg class="w-16 h-16 mx-auto text-gray-300 mb-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 12h6m-6 4h6m2 5H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z"></path>
      </svg>
      <p>暂无文章</p>
      <router-link to="/user/article/new" class="text-blue-600 hover:underline text-sm mt-1 inline-block">
        发布你的第一篇文章
      </router-link>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { userApi } from '@/api/user'
import { ElMessage, ElMessageBox } from 'element-plus'

const router = useRouter()
const userInfo = ref<any>(null)
const articles = ref<any[]>([])
const currentPage = ref(1)
const totalPages = ref(1)
const totalArticles = ref(0)
const totalLikes = ref(0)
const totalComments = ref(0)

onMounted(async () => {
  await fetchUserInfo()
  await fetchMyArticles()
})

async function fetchUserInfo() {
  const response = await userApi.getInfo()
  if (response.code === 1) {
    userInfo.value = response.data
  }
}

async function fetchMyArticles() {
  const response = await userApi.getMyArticles({
    page: currentPage.value,
    pageSize: 10
  })
  if (response.code === 1) {
    articles.value = response.data?.list || response.data || []
    totalPages.value = response.data?.pages || 1
    totalArticles.value = response.data?.total || articles.value.length
    totalLikes.value = articles.value.reduce((sum, a) => sum + (a.likeCount || 0), 0)
  }
}

function prevPage() {
  if (currentPage.value > 1) {
    currentPage.value--
    fetchMyArticles()
  }
}

function nextPage() {
  if (currentPage.value < totalPages.value) {
    currentPage.value++
    fetchMyArticles()
  }
}

function editArticle(id: number) {
  router.push(`/user/article/edit/${id}`)
}

async function deleteArticle(id: number, title: string) {
  try {
    await ElMessageBox.confirm(
      `确定要删除文章《${title}》吗？删除后无法恢复。`,
      '删除确认',
      {
        confirmButtonText: '确定删除',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    
    const response = await userApi.deleteArticle(id)
    if (response.code === 1) {
      ElMessage.success('文章删除成功')
      await fetchMyArticles()
    }
  } catch (error) {
    // 用户取消
  }
}
</script>
