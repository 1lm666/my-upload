<template>
  <div class="min-h-screen bg-gradient-to-br from-blue-50 to-indigo-100 flex items-center justify-center p-8">
    <div class="bg-white rounded-2xl shadow-2xl overflow-hidden flex max-w-4xl w-full">
      <div class="hidden md:block w-1/2 bg-cover bg-center" style="background-image: url('https://picsum.photos/seed/login/800/1000')">
        <div class="h-full bg-gradient-to-br from-blue-600/80 to-indigo-600/80 flex items-center justify-center p-12">
          <div class="text-white text-center">
            <h2 class="text-3xl font-bold mb-4">欢迎使用博客系统</h2>
            <p class="text-blue-100">分享你的想法，记录你的生活</p>
          </div>
        </div>
      </div>
      <div class="w-full md:w-1/2 p-8 md:p-12">
        <div class="text-center mb-8">
        <div class="inline-flex items-center justify-center w-16 h-16 bg-blue-100 rounded-full mb-4">
          <svg class="w-8 h-8 text-blue-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M16 7a4 4 0 11-8 0 4 4 0 018 0zM12 14a7 7 0 00-7 7h14a7 7 0 00-7-7z"></path>
          </svg>
        </div>
        <h1 class="text-2xl font-bold text-gray-800">欢迎回来</h1>
        <p class="text-gray-500 mt-2">登录您的账号</p>
      </div>

      <div class="flex mb-6">
        <button @click="role = 'user'" :class="['flex-1 py-2 rounded-t-lg text-center font-medium transition', role === 'user' ? 'bg-blue-600 text-white' : 'bg-gray-100 text-gray-600 hover:bg-gray-200']">
          用户登录
        </button>
        <button @click="role = 'admin'" :class="['flex-1 py-2 rounded-t-lg text-center font-medium transition', role === 'admin' ? 'bg-blue-600 text-white' : 'bg-gray-100 text-gray-600 hover:bg-gray-200']">
          管理员登录
        </button>
      </div>

      <form @submit.prevent="handleLogin" class="space-y-4">
        <div>
          <label class="block text-sm font-medium text-gray-700 mb-1">用户名</label>
          <input v-model="form.username" type="text" placeholder="请输入用户名" class="w-full px-4 py-3 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent outline-none transition" />
        </div>
        
        <div>
          <label class="block text-sm font-medium text-gray-700 mb-1">密码</label>
          <input v-model="form.password" type="password" placeholder="请输入密码" class="w-full px-4 py-3 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent outline-none transition" />
        </div>

        <button type="submit" :disabled="loading" class="w-full py-3 bg-blue-600 text-white rounded-lg font-medium hover:bg-blue-700 focus:ring-4 focus:ring-blue-300 transition disabled:opacity-50 disabled:cursor-not-allowed">
          {{ loading ? '登录中...' : '登 录' }}
        </button>
      </form>

      <p class="text-center text-gray-500 mt-6">
        还没有账号? <a href="/register" class="text-blue-600 hover:underline">立即注册</a>
      </p>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'

const router = useRouter()
const authStore = useAuthStore()

const role = ref<'admin' | 'user'>('user')
const loading = ref(false)
const form = reactive({
  username: '',
  password: ''
})

async function handleLogin() {
  if (!form.username || !form.password) {
    return
  }
  
  loading.value = true
  
  const success = await authStore.login(form.username, form.password, role.value)
  
  if (success) {
    if (role.value === 'admin') {
      router.push('/admin')
    } else {
      router.push('/user')
    }
  }
  
  loading.value = false
}
</script>
