<template>
  <div class="min-h-screen bg-gray-100 flex">
    <aside class="w-64 bg-gray-800 text-white min-h-screen">
      <div class="p-4">
        <div class="flex items-center space-x-2">
          <svg class="w-8 h-8 text-blue-400" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M16 7a4 4 0 11-8 0 4 4 0 018 0zM12 14a7 7 0 00-7 7h14a7 7 0 00-7-7z"></path>
          </svg>
          <span class="text-xl font-bold">个人中心</span>
        </div>
      </div>
      

      <nav class="mt-6">
        <a href="/" @click.prevent="goToHome" class="flex items-center px-4 py-3 hover:bg-gray-700 transition text-blue-300 hover:text-blue-200">
          <svg class="w-5 h-5 mr-3" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M3 12l2-2m0 0l7-7 7 7M5 10v10a1 1 0 001 1h3m10-11l2 2m-2-2v10a1 1 0 01-1 1h-3m-6 0a1 1 0 001-1v-4a1 1 0 011-1h2a1 1 0 011 1v4a1 1 0 001 1m-6 0h6"></path>
          </svg>
          博客首页
        </a>
        <a href="/user" :class="['flex items-center px-4 py-3 hover:bg-gray-700 transition', currentRoute === '/user' ? 'bg-gray-700 border-l-4 border-blue-500' : '']">
          <svg class="w-5 h-5 mr-3" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M4 6a2 2 0 012-2h2a2 2 0 012 2v2a2 2 0 01-2 2H6a2 2 0 01-2-2V6zM14 6a2 2 0 012-2h2a2 2 0 012 2v2a2 2 0 01-2 2h-2a2 2 0 01-2-2V6zM4 16a2 2 0 012-2h2a2 2 0 012 2v2a2 2 0 01-2 2H6a2 2 0 01-2-2v-2zM14 16a2 2 0 012-2h2a2 2 0 012 2v2a2 2 0 01-2 2h-2a2 2 0 01-2-2v-2z"></path>
          </svg>
          个人首页
        </a>
        <a href="/user/profile" :class="['flex items-center px-4 py-3 hover:bg-gray-700 transition', currentRoute === '/user/profile' ? 'bg-gray-700 border-l-4 border-blue-500' : '']">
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
  '/user': '个人首页',
  '/user/profile': '个人信息'
}

const pageTitle = computed(() => pageTitles[route.path] || '个人中心')

function goToHome() {
  router.push('/')
}

async function handleLogout() {
  await authStore.logout()
  router.push('/')
}
</script>
