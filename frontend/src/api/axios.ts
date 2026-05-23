import axios, { type AxiosRequestConfig, type AxiosResponse } from 'axios'
import { useAuthStore } from '@/stores/auth'
import { ElMessage } from 'element-plus'
import type { ApiResponse } from './types'

const instance = axios.create({
  baseURL: '/api',
  timeout: 10000
})

instance.interceptors.request.use(
  (config) => {
    const authStore = useAuthStore()
    if (authStore.token) {
      config.headers.Authorization = authStore.token
    }
    return config
  },
  (error) => {
    return Promise.reject(error)
  }
)

instance.interceptors.response.use(
  (response: AxiosResponse<ApiResponse>) => {
    return response
  },
  (error) => {
    if (error.response) {
      const status = error.response.status
      const message = error.response.data?.message || '请求失败'
      
      if (status === 401) {
        const authStore = useAuthStore()
        authStore.logout()
        ElMessage.error('登录已过期，请重新登录')
      } else {
        ElMessage.error(message)
      }
    } else {
      ElMessage.error('网络错误')
    }
    return Promise.reject(error)
  }
)

function request<T = any>(config: AxiosRequestConfig): Promise<ApiResponse<T>> {
  return instance(config).then(res => res.data)
}

const http = {
  get<T = any>(url: string, config?: AxiosRequestConfig): Promise<ApiResponse<T>> {
    return request({ method: 'get', url, ...config })
  },
  post<T = any>(url: string, data?: any, config?: AxiosRequestConfig): Promise<ApiResponse<T>> {
    return request({ method: 'post', url, data, ...config })
  },
  put<T = any>(url: string, data?: any, config?: AxiosRequestConfig): Promise<ApiResponse<T>> {
    return request({ method: 'put', url, data, ...config })
  },
  delete<T = any>(url: string, config?: AxiosRequestConfig): Promise<ApiResponse<T>> {
    return request({ method: 'delete', url, ...config })
  }
}

// 登录专用：发送表单格式数据
export function login(url: string, data: Record<string, any>): Promise<ApiResponse<any>> {
  const params = new URLSearchParams()
  for (const key in data) {
    params.append(key, data[key])
  }
  return instance.post(url, params, {
    headers: { 'Content-Type': 'application/x-www-form-urlencoded' }
  }).then(res => res.data)
}

export default http
