<template>
  <div class="min-h-screen bg-gradient-to-br from-gray-50 via-blue-50 to-purple-50">
    <!-- 导航栏 -->
    <header class="bg-white/80 backdrop-blur-md shadow-sm sticky top-0 z-50 border-b border-gray-100">
      <div class="max-w-7xl mx-auto px-6 py-4 flex items-center justify-between">
        <div class="flex items-center space-x-3">
          <div class="w-10 h-10 bg-gradient-to-br from-blue-500 to-purple-600 rounded-xl flex items-center justify-center shadow-lg">
            <svg class="w-6 h-6 text-white" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 6.253v13m0-13C10.832 5.477 9.246 5 7.5 5S4.168 5.477 3 6.253v13C4.168 18.477 5.754 18 7.5 18s3.332.477 4.5 1.253m0-13C13.168 5.477 14.754 5 16.5 5c1.747 0 3.332.477 4.5 1.253v13C19.832 18.477 18.247 18 16.5 18c-1.746 0-3.332.477-4.5 1.253"></path>
            </svg>
          </div>
          <span class="text-xl font-bold bg-gradient-to-r from-blue-600 to-purple-600 bg-clip-text text-transparent">Blog</span>
        </div>
        
        <nav class="flex items-center space-x-8">
          <router-link to="/" class="text-gray-700 hover:text-blue-600 transition font-medium">首页</router-link>
          <a href="#" class="text-gray-700 hover:text-blue-600 transition font-medium">关于</a>
          
          <div class="flex items-center space-x-3">
            <button v-if="!authStore.isLoggedIn" @click="goToLogin" class="px-5 py-2 text-gray-600 hover:text-blue-600 transition font-medium">
              登录
            </button>
            <button v-if="!authStore.isLoggedIn" @click="goToRegister" class="px-5 py-2 bg-gradient-to-r from-blue-500 to-purple-600 text-white rounded-xl hover:shadow-lg hover:scale-105 transition-all duration-300 font-medium">
              注册
            </button>
            
            <div v-else class="relative">
              <button @click="showMenu = !showMenu" class="flex items-center space-x-2 px-4 py-2 rounded-xl hover:bg-gray-100 transition">
                <div class="w-8 h-8 bg-gradient-to-br from-blue-400 to-purple-500 rounded-full flex items-center justify-center text-white text-sm font-medium">
                  {{ (authStore.userInfo?.username || 'U').charAt(0).toUpperCase() }}
                </div>
                <span class="text-gray-700 font-medium">{{ authStore.userInfo?.nickname || authStore.userInfo?.username || (authStore.userRole === 'admin' ? '管理员' : '用户') }}</span>
                <svg class="w-4 h-4 text-gray-400" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M19 9l-7 7-7-7"></path>
                </svg>
              </button>
              
              <div v-if="showMenu" class="absolute right-0 mt-2 w-48 bg-white rounded-xl shadow-xl py-2 border border-gray-100">
                <router-link v-if="authStore.userRole === 'admin'" to="/admin" class="block px-4 py-2 text-gray-600 hover:bg-blue-50 hover:text-blue-600 transition">管理后台</router-link>
                <router-link v-else to="/user" class="block px-4 py-2 text-gray-600 hover:bg-blue-50 hover:text-blue-600 transition">个人中心</router-link>
                <div class="border-t border-gray-100 my-1"></div>
                <button @click="handleLogout" class="w-full text-left px-4 py-2 text-gray-600 hover:bg-red-50 hover:text-red-600 transition">退出登录</button>
              </div>
            </div>
          </div>
        </nav>
      </div>
    </header>

    <!-- Hero 区域 -->
    <section class="relative overflow-hidden">
      <div class="absolute inset-0 bg-gradient-to-r from-blue-600/10 to-purple-600/10"></div>
      <div class="max-w-7xl mx-auto px-6 py-16 relative">
        <div class="text-center mb-12">
          <h1 class="text-5xl font-bold text-gray-800 mb-4">
            <span class="bg-gradient-to-r from-blue-600 to-purple-600 bg-clip-text text-transparent">探索精彩世界</span>
          </h1>
          <p class="text-xl text-gray-500 mb-8">分享知识，记录生活，发现更多可能</p>
          
          <!-- 搜索框 -->
          <div class="max-w-2xl mx-auto">
            <div class="relative">
              <input v-model="searchKeyword" @keyup.enter="handleSearch" type="text" placeholder="搜索你感兴趣的文章..." class="w-full px-6 py-4 bg-white rounded-2xl shadow-lg border-2 border-transparent focus:border-blue-500 focus:ring-0 outline-none transition text-gray-700 placeholder-gray-400">
              <button @click="handleSearch" class="absolute right-2 top-1/2 -translate-y-1/2 px-6 py-2 bg-gradient-to-r from-blue-500 to-purple-600 text-white rounded-xl hover:shadow-lg transition-all duration-300">
                搜索
              </button>
            </div>
          </div>
        </div>
        
        <!-- 统计数据 -->
        <div class="flex justify-center gap-12">
          <div class="text-center">
            <div class="text-3xl font-bold text-blue-600">{{ total }}</div>
            <div class="text-gray-500">篇文章</div>
          </div>
          <div class="text-center">
            <div class="text-3xl font-bold text-purple-600">{{ categories.length }}</div>
            <div class="text-gray-500">个分类</div>
          </div>
          <div class="text-center">
            <div class="text-3xl font-bold text-pink-600">{{ tags.length }}</div>
            <div class="text-gray-500">个标签</div>
          </div>
        </div>
      </div>
    </section>

    <!-- 主内容区 -->
    <main class="max-w-7xl mx-auto px-6 py-8">
      <div class="flex gap-8">
        <!-- 文章列表 -->
        <div class="flex-1">
          <div class="flex items-center justify-between mb-8">
            <div class="flex items-center gap-4">
              <h2 class="text-2xl font-bold text-gray-800">{{ selectedAuthorId ? '该用户的文章' : '最新文章' }}</h2>
              <button v-if="selectedAuthorId" @click="clearAuthorFilter" class="px-4 py-1.5 bg-gray-100 text-gray-600 rounded-lg hover:bg-gray-200 transition text-sm font-medium">
                ✕ 清除筛选
              </button>
            </div>
          </div>
          
          <div class="grid gap-6">
            <article v-for="(article, index) in articles" :key="article.id" @click="goToArticle(article.id)" class="group bg-white rounded-2xl shadow-sm hover:shadow-xl transition-all duration-300 cursor-pointer overflow-hidden border border-gray-100 hover:border-blue-200">
              <div class="flex">
                <div class="w-56 h-40 flex-shrink-0 relative overflow-hidden">
                  <img :src="getArticleImage(article)" :alt="article.title" class="w-full h-full object-cover group-hover:scale-110 transition-transform duration-500">
                  <div class="absolute top-3 left-3">
                    <span class="px-3 py-1 bg-blue-500 text-white text-xs rounded-full font-medium shadow-lg">{{ article.categoryName || '默认' }}</span>
                  </div>
                </div>
                <div class="flex-1 p-6 flex flex-col justify-between">
                  <div>
                    <h3 class="text-xl font-semibold text-gray-800 mb-2 group-hover:text-blue-600 transition line-clamp-1">{{ article.title }}</h3>
                    <p class="text-gray-500 text-sm mb-4 line-clamp-2 leading-relaxed">{{ article.summary }}</p>
                  </div>
                  <div class="flex items-center justify-between text-sm">
                    <div class="flex items-center gap-4 text-gray-400">
                      <span v-if="article.authorName" class="flex items-center gap-1">
                        <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M16 7a4 4 0 11-8 0 4 4 0 018 0zM12 14a7 7 0 00-7 7h14a7 7 0 00-7-7z"></path></svg>
                        {{ article.authorName }}
                      </span>
                      <span class="flex items-center gap-1">
                        <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M8 7V3m8 4V3m-9 8h10M5 21h14a2 2 0 002-2V7a2 2 0 00-2-2H5a2 2 0 00-2 2v12a2 2 0 002 2z"></path></svg>
                        {{ article.createTime }}
                      </span>
                    </div>
                    <div class="flex items-center gap-4 text-gray-400">
                      <span class="flex items-center gap-1">
                        <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 12a3 3 0 11-6 0 3 3 0 016 0z"></path><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M2.458 12C3.732 7.943 7.523 5 12 5c4.478 0 8.268 2.943 9.542 7-1.274 4.057-5.064 7-9.542 7-4.477 0-8.268-2.943-9.542-7z"></path></svg>
                        {{ article.viewCount }}
                      </span>
                      <span class="flex items-center gap-1">
                        <svg class="w-4 h-4 text-red-400" fill="currentColor" viewBox="0 0 24 24"><path d="M12 21.35l-1.45-1.32C5.4 15.36 2 12.28 2 8.5 2 5.42 4.42 3 7.5 3c1.74 0 3.41.81 4.5 2.09C13.09 3.81 14.76 3 16.5 3 19.58 3 22 5.42 22 8.5c0 3.78-3.4 6.86-8.55 11.54L12 21.35z"></path></svg>
                        {{ article.likeCount }}
                      </span>
                    </div>
                  </div>
                </div>
              </div>
            </article>
          </div>

          <!-- 空状态 -->
          <div v-if="articles.length === 0" class="text-center py-20">
            <div class="w-32 h-32 mx-auto mb-6 bg-gradient-to-br from-blue-100 to-purple-100 rounded-full flex items-center justify-center">
              <svg class="w-16 h-16 text-blue-400" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 12h6m-6 4h6m2 5H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z"></path>
              </svg>
            </div>
            <p class="text-gray-500 text-xl font-medium">暂无文章</p>
            <p class="text-gray-400 mt-2">敬请期待更多精彩内容</p>
          </div>

          <!-- 分页 -->
          <div v-if="articles.length > 0" class="mt-10 flex items-center justify-center gap-4">
            <button @click="prevPage" :disabled="currentPage === 1" class="px-6 py-2.5 bg-white text-gray-600 rounded-xl hover:bg-gray-50 transition disabled:opacity-40 disabled:cursor-not-allowed border border-gray-200 font-medium">
              ← 上一页
            </button>
            <div class="px-6 py-2.5 bg-gradient-to-r from-blue-500 to-purple-600 text-white rounded-xl font-medium">
              {{ currentPage }} / {{ totalPages }}
            </div>
            <button @click="nextPage" :disabled="currentPage >= totalPages" class="px-6 py-2.5 bg-white text-gray-600 rounded-xl hover:bg-gray-50 transition disabled:opacity-40 disabled:cursor-not-allowed border border-gray-200 font-medium">
              下一页 →
            </button>
          </div>
        </div>

        <!-- 侧边栏 -->
        <div class="w-80 space-y-6">
          <!-- 分类卡片 -->
          <div class="bg-white rounded-2xl shadow-sm p-6 border border-gray-100">
            <div class="flex items-center gap-2 mb-5">
              <div class="w-8 h-8 bg-blue-100 rounded-lg flex items-center justify-center">
                <svg class="w-5 h-5 text-blue-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M7 7h.01M7 3h5c.512 0 1.024.195 1.414.586l7 7a2 2 0 010 2.828l-7 7a2 2 0 01-2.828 0l-7-7A1.994 1.994 0 013 12V7a4 4 0 014-4z"></path>
                </svg>
              </div>
              <h3 class="font-bold text-gray-800">分类</h3>
            </div>
            <div class="space-y-2">
              <button v-for="category in categories" :key="category.id" @click="goToCategory(category.id)" class="w-full text-left px-4 py-2.5 text-gray-600 hover:bg-blue-50 hover:text-blue-600 rounded-xl transition flex items-center justify-between group">
                <span>{{ category.name }}</span>
                <svg class="w-4 h-4 opacity-0 group-hover:opacity-100 transition" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 5l7 7-7 7"></path></svg>
              </button>
            </div>
          </div>

          <!-- 标签卡片 -->
          <div class="bg-white rounded-2xl shadow-sm p-6 border border-gray-100">
            <div class="flex items-center gap-2 mb-5">
              <div class="w-8 h-8 bg-purple-100 rounded-lg flex items-center justify-center">
                <svg class="w-5 h-5 text-purple-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M7 7h.01M7 3h5c.512 0 1.024.195 1.414.586l7 7a2 2 0 010 2.828l-7 7a2 2 0 01-2.828 0l-7-7A1.994 1.994 0 013 12V7a4 4 0 014-4z"></path>
                </svg>
              </div>
              <h3 class="font-bold text-gray-800">热门标签</h3>
            </div>
            <div class="flex flex-wrap gap-2">
              <button v-for="tag in tags" :key="tag.id" @click="goToTag(tag.id)" class="px-4 py-1.5 bg-gray-100 text-gray-600 rounded-lg text-sm hover:bg-gradient-to-r hover:from-blue-500 hover:to-purple-600 hover:text-white transition-all duration-300">
                #{{ tag.name }}
              </button>
            </div>
          </div>

          <!-- 热门文章卡片 -->
          <div class="bg-white rounded-2xl shadow-sm p-6 border border-gray-100">
            <div class="flex items-center gap-2 mb-5">
              <div class="w-8 h-8 bg-orange-100 rounded-lg flex items-center justify-center">
                <svg class="w-5 h-5 text-orange-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M17.657 18.657A8 8 0 009 10H5m10 0a5 5 0 00-10 0m10 0h2m-2 0l-2-2m2 2l2 2"></path>
                </svg>
              </div>
              <h3 class="font-bold text-gray-800">热门文章</h3>
            </div>
            <div class="space-y-3">
              <button v-for="(article, index) in hotArticles" :key="article.id" @click="goToArticle(article.id)" class="w-full text-left group">
                <div class="flex items-start gap-3 p-2 rounded-xl hover:bg-gray-50 transition">
                  <div class="w-7 h-7 bg-gradient-to-br from-orange-400 to-red-500 rounded-lg flex items-center justify-center text-white text-sm font-bold flex-shrink-0">
                    {{ index + 1 }}
                  </div>
                  <span class="text-gray-600 text-sm group-hover:text-blue-600 transition line-clamp-2 pt-0.5">{{ article.title }}</span>
                </div>
              </button>
            </div>
          </div>
        </div>
      </div>
    </main>

    <!-- 页脚 -->
    <footer class="bg-white border-t border-gray-100 mt-12">
      <div class="max-w-7xl mx-auto px-6 py-8">
        <div class="flex flex-col md:flex-row items-center justify-between gap-4">
          <div class="flex items-center space-x-3">
            <div class="w-8 h-8 bg-gradient-to-br from-blue-500 to-purple-600 rounded-lg flex items-center justify-center">
              <svg class="w-5 h-5 text-white" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 6.253v13m0-13C10.832 5.477 9.246 5 7.5 5S4.168 5.477 3 6.253v13C4.168 18.477 5.754 18 7.5 18s3.332.477 4.5 1.253m0-13C13.168 5.477 14.754 5 16.5 5c1.747 0 3.332.477 4.5 1.253v13C19.832 18.477 18.247 18 16.5 18c-1.746 0-3.332.477-4.5 1.253"></path>
              </svg>
            </div>
            <span class="text-gray-600">© 2024 Blog. All rights reserved.</span>
          </div>
          <div class="flex items-center gap-6 text-gray-400">
            <a href="#" class="hover:text-blue-600 transition">关于我们</a>
            <a href="#" class="hover:text-blue-600 transition">联系方式</a>
            <a href="#" class="hover:text-blue-600 transition">隐私政策</a>
          </div>
        </div>
      </div>
    </footer>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { articleApi } from '@/api/article'
import { categoryApi } from '@/api/category'
import { tagApi } from '@/api/tag'

const router = useRouter()
const route = useRoute()
const authStore = useAuthStore()
const showMenu = ref(false)

const articles = ref<any[]>([])
const categories = ref<any[]>([])
const tags = ref<any[]>([])
const hotArticles = ref<any[]>([])
const currentPage = ref(1)
const totalPages = ref(1)
const total = ref(0)
const searchKeyword = ref('')
const selectedAuthorId = ref<number | undefined>(undefined)

onMounted(async () => {
  if (route.query.authorId) {
    selectedAuthorId.value = parseInt(route.query.authorId as string)
  }
  await fetchArticles()
  await fetchCategories()
  await fetchTags()
  await fetchHotArticles()
})

async function fetchArticles() {
  try {
    const response = await articleApi.getList({
      page: currentPage.value,
      pageSize: 10,
      keyword: searchKeyword.value || undefined,
      authorId: selectedAuthorId.value
    })
    if (response.code === 1) {
      articles.value = response.data?.list || response.data || []
      totalPages.value = response.data?.pages || 1
      total.value = response.data?.total || (response.data?.list?.length || 0)
    }
  } catch (error) {
    console.error('获取文章列表失败', error)
  }
}

function handleSearch() {
  currentPage.value = 1
  fetchArticles()
}

function clearAuthorFilter() {
  selectedAuthorId.value = undefined
  currentPage.value = 1
  router.push('/')
  fetchArticles()
}

function getArticleImage(article: any) {
  const seed = article.id || Math.floor(Math.random() * 1000)
  return `https://picsum.photos/seed/${seed}/400/300`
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

async function fetchTags() {
  try {
    const response = await tagApi.getList()
    if (response.code === 1) {
      tags.value = response.data || []
    }
  } catch (error) {
    console.error('获取标签列表失败', error)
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

function goToRegister() {
  router.push('/register')
}

function goToArticle(id: number) {
  router.push(`/article/${id}`)
}

function goToCategory(id: number) {
  router.push(`/category/${id}`)
}

function goToTag(id: number) {
  router.push(`/tag/${id}`)
}

async function handleLogout() {
  await authStore.logout()
  router.push('/')
}
</script>
