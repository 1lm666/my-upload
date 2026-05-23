<template>
  <div class="grid grid-cols-4 gap-6 mb-8">
    <div class="bg-white rounded-lg shadow-sm p-6">
      <div class="flex items-center justify-between">
        <div>
          <p class="text-gray-500 text-sm">用户总数</p>
          <p class="text-3xl font-bold text-blue-600 mt-2">{{ stats.users }}</p>
        </div>
        <div class="w-12 h-12 bg-blue-100 rounded-full flex items-center justify-center">
          <svg class="w-6 h-6 text-blue-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 4.354a4 4 0 110 5.292M15 21H3v-1a6 6 0 0112 0v1zm0 0h6v-1a6 6 0 00-9-5.197M13 7a4 4 0 11-8 0 4 4 0 018 0z"></path>
          </svg>
        </div>
      </div>
    </div>

    <div class="bg-white rounded-lg shadow-sm p-6">
      <div class="flex items-center justify-between">
        <div>
          <p class="text-gray-500 text-sm">文章总数</p>
          <p class="text-3xl font-bold text-green-600 mt-2">{{ stats.articles }}</p>
        </div>
        <div class="w-12 h-12 bg-green-100 rounded-full flex items-center justify-center">
          <svg class="w-6 h-6 text-green-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 12h6m-6 4h6m2 5H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z"></path>
          </svg>
        </div>
      </div>
    </div>

    <div class="bg-white rounded-lg shadow-sm p-6">
      <div class="flex items-center justify-between">
        <div>
          <p class="text-gray-500 text-sm">分类总数</p>
          <p class="text-3xl font-bold text-purple-600 mt-2">{{ stats.categories }}</p>
        </div>
        <div class="w-12 h-12 bg-purple-100 rounded-full flex items-center justify-center">
          <svg class="w-6 h-6 text-purple-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M4 6h16M4 10h16M4 14h16M4 18h16"></path>
          </svg>
        </div>
      </div>
    </div>

    <div class="bg-white rounded-lg shadow-sm p-6">
      <div class="flex items-center justify-between">
        <div>
          <p class="text-gray-500 text-sm">评论总数</p>
          <p class="text-3xl font-bold text-orange-600 mt-2">{{ stats.comments }}</p>
        </div>
        <div class="w-12 h-12 bg-orange-100 rounded-full flex items-center justify-center">
          <svg class="w-6 h-6 text-orange-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M8 10h.01M12 10h.01M16 10h.01M9 16H5a2 2 0 01-2-2V6a2 2 0 012-2h14a2 2 0 012 2v8a2 2 0 01-2 2h-5l-5 5v-5z"></path>
          </svg>
        </div>
      </div>
    </div>
  </div>

  <div class="grid grid-cols-2 gap-6">
    <div class="bg-white rounded-lg shadow-sm p-6">
      <h3 class="text-lg font-semibold text-gray-800 mb-4">分类文章数量</h3>
      <div class="space-y-3">
        <div v-for="item in categoryCounts" :key="item.id" class="flex items-center justify-between">
          <span class="text-gray-600">{{ item.name }}</span>
          <div class="flex items-center space-x-3">
            <div class="w-32 h-2 bg-gray-200 rounded-full overflow-hidden">
              <div class="h-full bg-blue-500 rounded-full" :style="{ width: `${(item.count / maxCategoryCount) * 100}%` }"></div>
            </div>
            <span class="text-gray-500 text-sm w-12 text-right">{{ item.count }}</span>
          </div>
        </div>
      </div>
    </div>

    <div class="bg-white rounded-lg shadow-sm p-6">
      <h3 class="text-lg font-semibold text-gray-800 mb-4">最新文章</h3>
      <div class="space-y-3">
        <div v-for="article in recentArticles" :key="article.id" class="flex items-center justify-between p-3 hover:bg-gray-50 rounded-lg transition">
          <div class="flex-1">
            <p class="text-gray-800 font-medium">{{ article.title }}</p>
            <p class="text-gray-500 text-sm">{{ article.createTime }}</p>
          </div>
          <span :class="['px-2 py-1 text-xs rounded-full', article.status === 1 ? 'bg-green-100 text-green-600' : 'bg-gray-100 text-gray-600']">
            {{ article.status === 1 ? '已发布' : '草稿' }}
          </span>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { adminApi } from '@/api/admin'

const stats = ref({
  users: 0,
  articles: 0,
  categories: 0,
  comments: 0
})

const categoryCounts = ref<any[]>([])
const recentArticles = ref<any[]>([])

const maxCategoryCount = computed(() => {
  if (categoryCounts.value.length === 0) return 1
  return Math.max(...categoryCounts.value.map(c => c.count))
})

onMounted(async () => {
  await fetchStats()
  await fetchCategoryCounts()
  await fetchRecentArticles()
})

async function fetchStats() {
  const [usersRes, articlesRes, categoriesRes, commentsRes] = await Promise.all([
    adminApi.getUserList(),
    adminApi.getArticleList(),
    adminApi.getCategoryList(),
    adminApi.getCommentList()
  ])
  
  stats.value = {
    users: usersRes.data?.total || (usersRes.data?.list?.length || 0),
    articles: articlesRes.data?.total || (articlesRes.data?.list?.length || 0),
    categories: categoriesRes.data?.length || 0,
    comments: commentsRes.data?.total || (commentsRes.data?.list?.length || 0)
  }
}

async function fetchCategoryCounts() {
  const response = await adminApi.getCategoryCount()
  if (response.code === 1) {
    categoryCounts.value = response.data
  }
}

async function fetchRecentArticles() {
  const response = await adminApi.getArticleList()
  if (response.code === 1) {
    const list = response.data.list || response.data
    recentArticles.value = list.slice ? list.slice(0, 5) : list
  }
}
</script>
