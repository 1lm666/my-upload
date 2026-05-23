<template>
  <div class="min-h-screen bg-gradient-to-br from-green-50 to-teal-100 flex items-center justify-center p-8">
    <div class="bg-white rounded-2xl shadow-2xl overflow-hidden flex max-w-4xl w-full">
      <div class="hidden md:block w-1/2 bg-cover bg-center" style="background-image: url('https://picsum.photos/seed/register/800/1000')">
        <div class="h-full bg-gradient-to-br from-green-600/80 to-teal-600/80 flex items-center justify-center p-12">
          <div class="text-white text-center">
            <h2 class="text-3xl font-bold mb-4">加入我们</h2>
            <p class="text-green-100">开启你的博客之旅</p>
          </div>
        </div>
      </div>
      <div class="w-full md:w-1/2 p-8 md:p-12">
        <div class="text-center mb-8">
        <div class="inline-flex items-center justify-center w-16 h-16 bg-green-100 rounded-full mb-4">
          <svg class="w-8 h-8 text-green-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M18 9v3m0 0v3m0-3h3m-3 0h-3m-2-5a4 4 0 11-8 0 4 4 0 018 0zM3 20a6 6 0 0112 0v1H3v-1z"></path>
          </svg>
        </div>
        <h1 class="text-2xl font-bold text-gray-800">创建账号</h1>
        <p class="text-gray-500 mt-2">注册成为用户</p>
      </div>

      <form @submit.prevent="handleRegister" class="space-y-4">
        <div>
          <label class="block text-sm font-medium text-gray-700 mb-1">用户名</label>
          <input v-model="form.username" type="text" placeholder="请输入用户名(1-10个字符)" class="w-full px-4 py-3 border border-gray-300 rounded-lg focus:ring-2 focus:ring-green-500 focus:border-transparent outline-none transition" />
        </div>
        
        <div>
          <label class="block text-sm font-medium text-gray-700 mb-1">密码</label>
          <input v-model="form.password" type="password" placeholder="请输入密码(5-12个字符)" class="w-full px-4 py-3 border border-gray-300 rounded-lg focus:ring-2 focus:ring-green-500 focus:border-transparent outline-none transition" />
        </div>
        
        <div>
          <label class="block text-sm font-medium text-gray-700 mb-1">确认密码</label>
          <input v-model="form.confirmPassword" type="password" placeholder="请再次输入密码" class="w-full px-4 py-3 border border-gray-300 rounded-lg focus:ring-2 focus:ring-green-500 focus:border-transparent outline-none transition" />
        </div>

        <button type="submit" :disabled="loading" class="w-full py-3 bg-green-600 text-white rounded-lg font-medium hover:bg-green-700 focus:ring-4 focus:ring-green-300 transition disabled:opacity-50 disabled:cursor-not-allowed">
          {{ loading ? '注册中...' : '注 册' }}
        </button>
      </form>

      <p class="text-center text-gray-500 mt-6">
        已有账号? <a href="/login" class="text-blue-600 hover:underline">立即登录</a>
      </p>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { ElMessage } from 'element-plus'

const router = useRouter()
const authStore = useAuthStore()

const loading = ref(false)
const form = reactive({
  username: '',
  password: '',
  confirmPassword: ''
})

async function handleRegister() {
  if (!form.username || !form.password || !form.confirmPassword) {
    ElMessage.error('请填写完整信息')
    return
  }
  
  if (form.username.length < 1 || form.username.length > 10) {
    ElMessage.error('用户名长度应在1-10个字符之间')
    return
  }
  
  if (form.password.length < 5 || form.password.length > 12) {
    ElMessage.error('密码长度应在5-12个字符之间')
    return
  }
  
  if (form.password !== form.confirmPassword) {
    ElMessage.error('两次输入的密码不一致')
    return
  }
  
  loading.value = true
  
  const success = await authStore.register(form.username, form.password)
  
  if (success) {
    router.push('/login')
  }
  
  loading.value = false
}
</script>
