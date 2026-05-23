<template>
  <div class="min-h-screen bg-gray-50">
    <header class="bg-white shadow-sm sticky top-0 z-50">
      <div class="max-w-4xl mx-auto px-4 py-4 flex items-center justify-between">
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

    <main class="max-w-4xl mx-auto px-4 py-8">
      <div v-if="article" class="bg-white rounded-lg shadow-sm overflow-hidden">
        <div class="h-64 bg-cover bg-center" :style="{ backgroundImage: `url(https://picsum.photos/seed/${article.id}/1200/400)` }">
          <div class="h-full bg-gradient-to-t from-black/60 to-transparent flex items-end">
            <div class="p-6 w-full">
              <span class="inline-block px-3 py-1 bg-blue-600 text-white text-sm rounded-full mb-3">{{ article.categoryName }}</span>
            </div>
          </div>
        </div>
        <article class="p-6">
          <h1 class="text-3xl font-bold text-gray-800 mb-4">{{ article.title }}</h1>
          
          <div class="flex items-center space-x-4 text-sm text-gray-500 mb-6">
            <span>{{ article.createTime }}</span>
            <span>阅读 {{ article.viewCount }}</span>
            <span>点赞 {{ article.likeCount }}</span>
          </div>
          
          <div class="prose prose-lg max-w-none">
            <div v-html="renderedContent"></div>
          </div>
        </article>

        <div class="px-6 py-4 border-t flex items-center justify-between">
          <div class="flex items-center space-x-4">
            <button @click="handleLike" :class="['flex items-center space-x-2 transition', liked ? 'text-red-500' : 'text-gray-600 hover:text-red-500']">
              <svg class="w-5 h-5" :class="{ 'fill-red-500': liked }" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M4.318 6.318a4.5 4.5 0 000 6.364L12 20.364l7.682-7.682a4.5 4.5 0 00-6.364-6.364L12 7.636l-1.318-1.318a4.5 4.5 0 00-6.364 0z"></path>
              </svg>
              <span>{{ article.likeCount }}</span>
            </button>
          </div>
        </div>
      </div>

      <div class="bg-white rounded-lg shadow-sm mt-8 p-6">
        <h3 class="text-lg font-semibold text-gray-800 mb-4">评论列表 ({{ comments.length }})</h3>
        
        <div v-if="authStore.isLoggedIn" class="mb-4">
          <textarea v-model="commentContent" placeholder="写下你的评论..." class="w-full px-4 py-3 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent outline-none transition resize-none" rows="3"></textarea>
          <button @click="handleAddComment" class="mt-2 px-4 py-2 bg-blue-600 text-white rounded-lg hover:bg-blue-700 transition">
            发表评论
          </button>
        </div>
        
        <div v-else class="mb-4 p-4 bg-gray-50 rounded-lg text-center text-gray-500">
          <router-link to="/login" class="text-blue-600 hover:underline">登录</router-link> 后可以发表评论
        </div>

        <!-- 评论列表 -->
        <div class="space-y-4">
          <div v-for="comment in rootComments" :key="comment.id" class="border-b border-gray-100 pb-4 last:border-0">
            <!-- 主评论 -->
            <div class="flex items-start space-x-3">
              <div class="w-10 h-10 bg-gradient-to-br from-blue-400 to-purple-500 rounded-full flex items-center justify-center text-white font-medium flex-shrink-0">
                {{ (comment.nickname || 'U').charAt(0).toUpperCase() }}
              </div>
              <div class="flex-1">
                <div class="flex items-center justify-between">
                  <span @click="goToUserHome(comment.userId)" class="font-medium text-gray-800 hover:text-blue-600 cursor-pointer">{{ comment.nickname || '匿名用户' }}</span>
                  <span class="text-sm text-gray-400">{{ comment.createTime }}</span>
                </div>
                <p class="text-gray-600 mt-1">{{ comment.content }}</p>
                <div class="mt-2 flex items-center space-x-4">
                  <button v-if="authStore.isLoggedIn" @click="startReply(comment)" class="text-sm text-gray-400 hover:text-blue-600 transition">
                    回复
                  </button>
                </div>
                
                <!-- 回复输入框 -->
                <div v-if="replyingTo === comment.id" class="mt-3">
                  <textarea v-model="replyContent" :placeholder="`回复 @${comment.nickname}...`" class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent outline-none transition resize-none text-sm" rows="2"></textarea>
                  <div class="mt-2 flex space-x-2">
                    <button @click="submitReply(comment.articleId)" class="px-3 py-1 bg-blue-600 text-white text-sm rounded-lg hover:bg-blue-700 transition">提交回复</button>
                    <button @click="cancelReply" class="px-3 py-1 bg-gray-200 text-gray-600 text-sm rounded-lg hover:bg-gray-300 transition">取消</button>
                  </div>
                </div>
                
                <!-- 回复列表 -->
                <div v-if="comment.replies && comment.replies.length > 0" class="mt-3 space-y-3 pl-4 border-l-2 border-blue-100">
                  <div v-for="reply in comment.replies" :key="reply.id" class="flex items-start space-x-3">
                    <div class="w-8 h-8 bg-gradient-to-br from-green-400 to-blue-500 rounded-full flex items-center justify-center text-white text-sm font-medium flex-shrink-0">
                      {{ (reply.nickname || 'U').charAt(0).toUpperCase() }}
                    </div>
                    <div class="flex-1">
                      <div class="flex items-center justify-between">
                        <span @click="goToUserHome(reply.userId)" class="font-medium text-gray-800 hover:text-blue-600 cursor-pointer text-sm">{{ reply.nickname || '匿名用户' }}</span>
                        <span class="text-xs text-gray-400">{{ reply.createTime }}</span>
                      </div>
                      <p class="text-gray-600 text-sm mt-0.5">{{ reply.content }}</p>
                      <div class="mt-1">
                        <button v-if="authStore.isLoggedIn" @click="startReply(comment, reply)" class="text-xs text-gray-400 hover:text-blue-600 transition">
                          回复
                        </button>
                      </div>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>
          
          <div v-if="rootComments.length === 0" class="text-center text-gray-500 py-8">
            暂无评论，来说两句吧
          </div>
        </div>
      </div>
    </main>

    <footer class="bg-white border-t mt-8">
      <div class="max-w-4xl mx-auto px-4 py-6 text-center text-gray-500">
        <p>© 2024 博客系统. All rights reserved.</p>
      </div>
    </footer>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { articleApi } from '@/api/article'
import { commentApi, type Comment } from '@/api/comment'
import MarkdownIt from 'markdown-it'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()

const showMenu = ref(false)
const article = ref<any>(null)
const comments = ref<Comment[]>([])
const commentContent = ref('')
const liked = ref(false)
const replyingTo = ref<number | null>(null)
const replyContent = ref('')
const replyToReply = ref<number | null>(null)

const md = new MarkdownIt()
const renderedContent = computed(() => {
  if (!article.value) return ''
  return md.render(article.value.content || '')
})

// 过滤出主评论（parentId 为 null 或 0 的评论）
const rootComments = computed(() => {
  const roots: Comment[] = []
  const replies: Comment[] = []
  
  comments.value.forEach(comment => {
    if (!comment.parentId || comment.parentId === 0) {
      comment.replies = []
      roots.push(comment)
    } else {
      replies.push(comment)
    }
  })
  
  // 将回复分配给对应的主评论
  replies.forEach(reply => {
    const parent = roots.find(r => r.id === reply.parentId)
    if (parent) {
      parent.replies!.push(reply)
    }
  })
  
  return roots
})

onMounted(async () => {
  const id = parseInt(route.params.id as string)
  await fetchArticle(id)
  await fetchComments(id)
})

async function fetchArticle(id: number) {
  try {
    const response = await articleApi.getDetail(id)
    if (response.code === 1) {
      article.value = response.data
    }
  } catch (error) {
    console.error('获取文章详情失败', error)
  }
}

async function fetchComments(id: number) {
  try {
    const response = await commentApi.getList(id)
    if (response.code === 1) {
      comments.value = response.data || []
    }
  } catch (error) {
    console.error('获取评论列表失败', error)
  }
}

async function handleLike() {
  if (!authStore.isLoggedIn) {
    router.push('/login')
    return
  }
  
  try {
    const id = parseInt(route.params.id as string)
    const response = await articleApi.like(id)
    if (response.code === 1) {
      liked.value = true
      article.value.likeCount++
    }
  } catch (error) {
    console.error('点赞失败', error)
  }
}

async function handleAddComment() {
  if (!commentContent.value.trim()) return
  
  try {
    const id = parseInt(route.params.id as string)
    const response = await commentApi.add(id, commentContent.value)
    if (response.code === 1) {
      commentContent.value = ''
      await fetchComments(id)
    }
  } catch (error) {
    console.error('添加评论失败', error)
  }
}

function startReply(comment: Comment, reply?: Comment) {
  replyingTo.value = comment.id
  replyToReply.value = reply ? reply.id : null
  replyContent.value = ''
}

function cancelReply() {
  replyingTo.value = null
  replyToReply.value = null
  replyContent.value = ''
}

async function submitReply(articleId: number) {
  if (!replyContent.value.trim()) return
  
  try {
    const parentId = replyToReply.value || replyingTo.value
    const response = await commentApi.add(articleId, replyContent.value, parentId!)
    if (response.code === 1) {
      replyContent.value = ''
      replyingTo.value = null
      replyToReply.value = null
      await fetchComments(articleId)
    }
  } catch (error) {
    console.error('添加回复失败', error)
  }
}

function goToLogin() {
  router.push('/login')
}

function goToUserHome(userId: number) {
  router.push({ path: '/', query: { authorId: userId.toString() } })
}

async function handleLogout() {
  await authStore.logout()
  router.push('/')
}
</script>
