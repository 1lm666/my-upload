<template>
  <div class="min-h-screen bg-gray-100 flex">
    <aside class="w-64 bg-gray-800 text-white min-h-screen">
      <div class="p-4">
        <div class="flex items-center space-x-2">
          <svg class="w-8 h-8 text-blue-400" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M10.325 4.317c.426-1.756 2.924-1.756 3.35 0a1.724 1.724 0 002.573 1.066c1.543-.94 3.31.826 2.37 2.37a1.724 1.724 0 001.065 2.572c1.756.426 1.756 2.924 0 3.35a1.724 1.724 0 00-1.066 2.573c.94 1.543-.826 3.31-2.37 2.37a1.724 1.724 0 00-2.572 1.065c-.426 1.756-2.924 1.756-3.35 0a1.724 1.724 0 00-2.573-1.066c-1.543.94-3.31-.826-2.37-2.37a1.724 1.724 0 00-1.065-2.572c-1.756-.426-1.756-2.924 0-3.35a1.724 1.724 0 001.066-2.573c-.94-1.543.826-3.31 2.37-2.37.996.608 2.296.07 2.572-1.065z"></path>
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 12a3 3 0 11-6 0 3 3 0 016 0z"></path>
          </svg>
          <span class="text-xl font-bold">管理后台</span>
        </div>
      </div>
      
      <nav class="mt-6">
        <a href="/admin" :class="['flex items-center px-4 py-3 hover:bg-gray-700 transition', currentRoute === '/admin' ? 'bg-gray-700 border-l-4 border-blue-500' : '']">
          <svg class="w-5 h-5 mr-3" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M3 12l2-2m0 0l7-7 7 7M5 10v10a1 1 0 001 1h3m10-11l2 2m-2-2v10a1 1 0 01-1 1h-3m-6 0a1 1 0 001-1v-4a1 1 0 011-1h2a1 1 0 011 1v4a1 1 0 001 1m-6 0h6"></path>
          </svg>
          首页
        </a>
        <a href="/admin/users" :class="['flex items-center px-4 py-3 hover:bg-gray-700 transition', currentRoute === '/admin/users' ? 'bg-gray-700 border-l-4 border-blue-500' : '']">
          <svg class="w-5 h-5 mr-3" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 4.354a4 4 0 110 5.292M15 21H3v-1a6 6 0 0112 0v1zm0 0h6v-1a6 6 0 00-9-5.197M13 7a4 4 0 11-8 0 4 4 0 018 0z"></path>
          </svg>
          用户管理
        </a>
        <a href="/admin/articles" :class="['flex items-center px-4 py-3 hover:bg-gray-700 transition', currentRoute === '/admin/articles' ? 'bg-gray-700 border-l-4 border-blue-500' : '']">
          <svg class="w-5 h-5 mr-3" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 12h6m-6 4h6m2 5H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z"></path>
          </svg>
          文章管理
        </a>
        <a href="/admin/categories" :class="['flex items-center px-4 py-3 hover:bg-gray-700 transition', currentRoute === '/admin/categories' ? 'bg-gray-700 border-l-4 border-blue-500' : '']">
          <svg class="w-5 h-5 mr-3" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M4 6h16M4 10h16M4 14h16M4 18h16"></path>
          </svg>
          分类管理
        </a>
        <a href="/admin/tags" :class="['flex items-center px-4 py-3 hover:bg-gray-700 transition', currentRoute === '/admin/tags' ? 'bg-gray-700 border-l-4 border-blue-500' : '']">
          <svg class="w-5 h-5 mr-3" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M7 21a4 4 0 01-4-4V5a2 2 0 012-2h4a2 2 0 012 2v12a4 4 0 01-4 4zm0 0h12a2 2 0 002-2v-4a2 2 0 00-2-2h-2.343M11 7.343l1.657-1.657a2 2 0 012.828 0l2.829 2.829a2 2 0 010 2.828l-8.486 8.485M7 17h.01"></path>
          </svg>
          标签管理
        </a>
        <a href="/admin/comments" :class="['flex items-center px-4 py-3 hover:bg-gray-700 transition', currentRoute === '/admin/comments' ? 'bg-gray-700 border-l-4 border-blue-500' : '']">
          <svg class="w-5 h-5 mr-3" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M8 10h.01M12 10h.01M16 10h.01M9 16H5a2 2 0 01-2-2V6a2 2 0 012-2h14a2 2 0 012 2v8a2 2 0 01-2 2h-5l-5 5v-5z"></path>
          </svg>
          评论管理
        </a>
        <a href="/admin/profile" :class="['flex items-center px-4 py-3 hover:bg-gray-700 transition', currentRoute === '/admin/profile' ? 'bg-gray-700 border-l-4 border-blue-500' : '']">
          <svg class="w-5 h-5 mr-3" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M16 7a4 4 0 11-8 0 4 4 0 018 0zM12 14a7 7 0 00-7 7h14a7 7 0 00-7-7z"></path>
          </svg>
          个人信息
        </a>
      </nav>
    </aside>

    <div class="flex-1">
      <header class="bg-white shadow-sm px-6 py-4 flex items-center justify-between">
        <h2 class="text-xl font-semibold text-gray-800">{{ pageTitle }}</h2>
        <button @click="handleLogout" class="flex items-center space-x-2 text-gray-600 hover:text-red-500 transition">
          <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M17 16l4-4m0 0l-4-4m4 4H7m6 4v1a3 3 0 01-3 3H6a3 3 0 01-3-3V7a3 3 0 013-3h4a3 3 0 013 3v1"></path>
          </svg>
          <span>退出登录</span>
        </button>
      </header>
      
      <main class="p-6">
        <router-view />
      </main>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()

const currentRoute = computed(() => route.path)

const pageTitles: Record<string, string> = {
  '/admin': '首页',
  '/admin/users': '用户管理',
  '/admin/articles': '文章管理',
  '/admin/categories': '分类管理',
  '/admin/tags': '标签管理',
  '/admin/comments': '评论管理',
  '/admin/profile': '个人信息'
}

const pageTitle = computed(() => pageTitles[route.path] || '管理后台')

async function handleLogout() {
  await authStore.logout()
  router.push('/')
}
</script>
