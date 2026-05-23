import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { adminApi } from '@/api/admin'
import { userApi } from '@/api/user'
import { ElMessage } from 'element-plus'

export const useAuthStore = defineStore('auth', () => {
  const token = ref<string | null>(localStorage.getItem('token'))
  const userRole = ref<string | null>(localStorage.getItem('userRole'))
  const userInfo = ref<Record<string, any> | null>(null)

  const isLoggedIn = computed(() => !!token.value)

  async function login(username: string, password: string, role: 'admin' | 'user') {
    try {
      let response
      if (role === 'admin') {
        response = await adminApi.login({ username, password })
      } else {
        response = await userApi.login({ username, password })
      }
      
      // 后端返回 code: 1 表示成功
      if (response.code === 1) {
        token.value = response.data
        userRole.value = role
        localStorage.setItem('token', response.data)
        localStorage.setItem('userRole', role)
        await getInfo()
        ElMessage.success('登录成功')
        return true
      } else {
        ElMessage.error(response.msg || '登录失败')
        return false
      }
    } catch (error) {
      ElMessage.error('登录失败')
      return false
    }
  }

  async function register(username: string, password: string) {
    try {
      const response = await userApi.register({ username, password })
      if (response.code === 1) {
        ElMessage.success('注册成功')
        return true
      } else {
        ElMessage.error(response.msg || '注册失败')
        return false
      }
    } catch (error) {
      ElMessage.error('注册失败')
      return false
    }
  }

  async function getInfo() {
    try {
      let response
      if (userRole.value === 'admin') {
        response = await adminApi.getInfo()
      } else {
        response = await userApi.getInfo()
      }
      
      if (response.code === 1) {
        userInfo.value = response.data
        return response.data
      }
    } catch (error) {
      console.error('获取用户信息失败', error)
    }
    return null
  }

  async function logout() {
    try {
      if (userRole.value === 'admin') {
        await adminApi.logout()
      } else {
        await userApi.logout()
      }
    } catch (error) {
      console.error('登出失败', error)
    } finally {
      token.value = null
      userRole.value = null
      userInfo.value = null
      localStorage.removeItem('token')
      localStorage.removeItem('userRole')
      ElMessage.success('登出成功')
    }
  }

  return {
    token,
    userRole,
    userInfo,
    isLoggedIn,
    login,
    register,
    getInfo,
    logout
  }
})
