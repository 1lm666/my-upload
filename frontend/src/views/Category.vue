<template>
  <div class="min-h-screen bg-gray-50">
    <header class="bg-white shadow-sm sticky top-0 z-50">
      <div class="max-w-6xl mx-auto px-4 py-4 flex items-center justify-between">
        <div class="flex items-center space-x-2">
          <router-link to="/" class="flex items-center space-x-2">
            <svg class="w-8 h-8 text-blue-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 6.253v13m0-13C10.832 5.477 9.246 5 7.5 5S4.168 5.477 3 6.253v13C4.168 18.477 5.754 18 7.5 18s3.332.477 4.5 1.253m0-13C13.168 5.477 14.754 5 16.5 5c1.747 0 3.332.477 4.5 1.253v13C19.832 18.477 18.247 18 16.5 18c-1.746 0-3.332.477-4.5 1.253"></path>
            </svg>
            <span class="text-xl font-bold text-gray-800">博客系统</span>
          </router-link>
        </div>
        
        <nav class="flex items-center space-x-6">
          <router-link to="/" class="text-gray-600 hover:text-blue-600 transition">首页</router-link>
          
          <div v-if="authStore.isLoggedIn" class="relative">
            <button @click="showMenu = !showMenu" class="flex items-center space-x-2">
              <span class="text-gray-600">{{ authStore.userInfo?.nickname || authStore.userInfo?.username || (authStore.userRole === 'admin' ? '管理员' : '用户') }}</span>
              <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M19 9l-7 7-7-7"></path>
              </svg>
            </button>
            
            <div v-if="showMenu" class="absolute right-0 mt-2 w-40 bg-white rounded-lg shadow-lg py-2">
              <router-link v-if="authStore.userRole === 'admin'" to="/admin" class="block px-4 py-2 text-gray-600 hover:bg-gray-100">管理后台</router-link>
              <router-link v-else to="/user" class="block px-4 py-2 text-gray-600 hover:bg-gray-100">个人中心</router-link>
              <button @click="handleLogout" class="w-full text-left px-4 py-2 text-gray-600 hover:bg-gray-100">退出登录</button>
            </div>
          </div>
          <button v-else @click="goToLogin" class="px-4 py-2 bg-blue-600 text-white rounded-lg hover:bg-blue-700 transition">
            登录
          </button>
        </nav>
      </div>
    </header>

    <main class="max-w-6xl mx-auto px-4 py-8">
      <div class="flex gap-8">
        <div class="flex-1">
          <div class="mb-6">
            <h1 class="text-2xl font-bold text-gray-800">{{ categoryName }}</h1>
            <p class="text-gray-500 mt-2">共 {{ total }} 篇文章</p>
          </div>
          
          <div class="space-y-6">
            <article v-for="article in articles" :key="article.id" @click="goToArticle(article.id)" class="bg-white rounded-lg shadow-sm p-6 hover:shadow-md transition cursor-pointer">
              <h2 class="text-xl font-semibold text-gray-800 mb-2 hover:text-blue-600">
                {{ article.title }}
              </h2>
              <p class="text-gray-500 text-sm mb-3">{{ article.summary }}</p>
              <div class="flex items-center justify-between text-sm text-gray-400">
                <span>{{ article.categoryName }}</span>
                <span>{{ article.createTime }}</span>
                <span>阅读 {{ article.viewCount }}</span>
                <span>点赞 {{ article.likeCount }}</span>
              </div>
            </article>
            
            <div v-if="articles.length === 0" class="text-center text-gray-500 py-16">
              该分类暂无文章
            </div>
          </div>
          
          <!-- 分页 -->
          <div v-if="total > pageSize" class="flex justify-center mt-6">
            <button @click="prevPage" :disabled="page <= 1" class="px-4 py-2 mx-1 bg-gray-100 rounded hover:bg-gray-200 disabled:opacity-50">上一页</button>
            <span class="px-4 py-2">{{ page }} / {{ totalPages }}</span>
            <button @click="nextPage" :disabled="page >= totalPages" class="px-4 py-2 mx-1 bg-gray-100 rounded hover:bg-gray-200 disabled:opacity-50">下一页</button>
          </div>
        </div>

        <div class="w-64">
          <div class="bg-white rounded-lg shadow-sm p-4 mb-6">
            <h3 class="font-semibold text-gray-800 mb-4">所有分类</h3>
            <div class="space-y-2">
              <button v-for="category in categories" :key="category.id" @click="goToCategory(category.id)" :class="['block w-full text-left py-2 px-3 rounded-lg transition', currentCategoryId === category.id ? 'bg-blue-100 text-blue-600' : 'text-gray-600 hover:bg-gray-100']">
                {{ category.name }}
              </button>
            </div>
          </div>

          <div class="bg-white rounded-lg shadow-sm p-4">
            <h3 class="font-semibold text-gray-800 mb-4">热门文章</h3>
            <div class="space-y-2">
              <button v-for="article in hotArticles" :key="article.id" @click="goToArticle(article.id)" class="flex items-center space-x-2 w-full">
                <span class="text-gray-400 text-sm">{{ article.id }}</span>
                <span class="text-gray-600 text-sm hover:text-blue-600 text-left">{{ article.title }}</span>
              </button>
            </div>
          </div>
        </div>
      </div>
    </main>

    <footer class="bg-white border-t mt-8">
      <div class="max-w-6xl mx-auto px-4 py-6 text-center text-gray-500">
        <p>© 2024 博客系统. All rights reserved.</p>
      </div>
    </footer>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { categoryApi } from '@/api/category'
import { articleApi } from '@/api/article'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()

const showMenu = ref(false)
const articles = ref<any[]>([])
const categories = ref<any[]>([])
const hotArticles = ref<any[]>([])
const categoryName = ref('')
const currentCategoryId = ref<number | null>(null)
const page = ref(1)
const pageSize = ref(10)
const total = ref(0)

const totalPages = computed(() => Math.ceil(total.value / pageSize.value))

onMounted(async () => {
  currentCategoryId.value = parseInt(route.params.id as string)
  await fetchArticles()
  await fetchCategories()
  await fetchHotArticles()
  await fetchCategoryName()
})

watch(() => route.params.id, async (newId) => {
  if (newId) {
    currentCategoryId.value = parseInt(newId as string)
    page.value = 1
    await fetchArticles()
    await fetchCategoryName()
  }
})

async function fetchArticles() {
  try {
    const id = parseInt(route.params.id as string)
    const response = await categoryApi.getDetail(id, page.value, pageSize.value)
    if (response.code === 1 && response.data) {
      articles.value = response.data.result || response.data || []
      total.value = response.data.total || articles.value.length
    }
  } catch (error) {
    console.error('获取文章列表失败', error)
  }
}

async function fetchCategories() {
  try {
    const response = await categoryApi.getList()
    if (response.code === 1) {
      categories.value = response.data || []
    }
  } catch (error) {
    console.error('获取分类列表失败', error)
  }
}

async function fetchCategoryName() {
  const category = categories.value.find(c => c.id === currentCategoryId.value)
  if (category) {
    categoryName.value = category.name
  }
}

async function fetchHotArticles() {
  try {
    const response = await articleApi.getHot()
    if (response.code === 1) {
      hotArticles.value = (response.data || []).slice(0, 5)
    }
  } catch (error) {
    console.error('获取热门文章失败', error)
  }
}

function goToLogin() {
  router.push('/login')
}

function goToArticle(id: number) {
  router.push(`/article/${id}`)
}

function goToCategory(id: number) {
  router.push(`/category/${id}`)
}

function prevPage() {
  if (page.value > 1) {
    page.value--
    fetchArticles()
  }
}

function nextPage() {
  if (page.value < totalPages.value) {
    page.value++
    fetchArticles()
  }
}

async function handleLogout() {
  await authStore.logout()
  router.push('/')
}
</script>
