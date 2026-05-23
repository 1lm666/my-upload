import http from './axios'
import { login } from './axios'
import type { ApiResponse } from './types'

export interface Admin {
  id: number
  username: string
  password?: string
  createTime?: string
  updateTime?: string
}

export interface LoginRequest {
  username: string
  password: string
}

export interface UpdatePasswordRequest {
  oldPassword: string
  newPassword: string
}

export interface PageResponse<T> {
  list: T[]
  pageNum: number
  pageSize: number
  total: number
  pages: number
}

export const adminApi = {
  login(data: LoginRequest): Promise<ApiResponse<string>> {
    return login('/admin/login', data)
  },
  
  getInfo(): Promise<ApiResponse<Admin>> {
    return http.get('/admin/info')
  },
  
  logout(): Promise<ApiResponse<void>> {
    return http.post('/admin/logout')
  },
  
  updateInfo(data: Partial<Admin>): Promise<ApiResponse<void>> {
    return http.put('/admin/update', data)
  },
  
  updatePassword(data: UpdatePasswordRequest): Promise<ApiResponse<string>> {
    return http.put('/admin/updatepwd', data)
  },
  
  getUserList(params?: Record<string, any>): Promise<ApiResponse<PageResponse<any>>> {
    return http.get('/admin/user/list', { params })
  },
  
  getUserDetail(id: number): Promise<ApiResponse<any>> {
    return http.get(`/admin/user/${id}`)
  },
  
  updateUser(data: Record<string, any>): Promise<ApiResponse<void>> {
    return http.put('/admin/user/update', data)
  },
  
  deleteUser(id: number): Promise<ApiResponse<void>> {
    return http.delete(`/admin/user/delete/${id}`)
  },
  
  getArticleList(params?: Record<string, any>): Promise<ApiResponse<PageResponse<any>>> {
    return http.get('/admin/article/list', { params })
  },
  
  getArticleDetail(id: number): Promise<ApiResponse<any>> {
    return http.get(`/admin/article/${id}`)
  },
  
  addArticle(data: Record<string, any>): Promise<ApiResponse<void>> {
    return http.post('/admin/article/add', data)
  },
  
  updateArticle(data: Record<string, any>): Promise<ApiResponse<void>> {
    return http.put('/admin/article/update', data)
  },
  
  updateArticleStatus(data: Record<string, any>): Promise<ApiResponse<void>> {
    return http.put('/admin/article/status', data)
  },
  
  deleteArticle(id: number): Promise<ApiResponse<void>> {
    return http.delete(`/admin/article/delete/${id}`)
  },
  
  getCategoryList(): Promise<ApiResponse<any[]>> {
    return http.get('/admin/category/list')
  },
  
  addCategory(data: Record<string, any>): Promise<ApiResponse<void>> {
    return http.post('/admin/category/add', data)
  },
  
  updateCategory(data: Record<string, any>): Promise<ApiResponse<void>> {
    return http.put('/admin/category/update', data)
  },
  
  deleteCategory(id: number): Promise<ApiResponse<void>> {
    return http.delete(`/admin/category/delete/${id}`)
  },
  
  getCategoryCount(): Promise<ApiResponse<any[]>> {
    return http.get('/admin/category/count')
  },
  
  getTagList(): Promise<ApiResponse<any[]>> {
    return http.get('/admin/tag/list')
  },
  
  addTag(data: Record<string, any>): Promise<ApiResponse<void>> {
    return http.post('/admin/tag/add', data)
  },
  
  updateTag(data: Record<string, any>): Promise<ApiResponse<void>> {
    return http.put('/admin/tag/update', data)
  },
  
  deleteTag(id: number): Promise<ApiResponse<void>> {
    return http.delete(`/admin/tag/delete/${id}`)
  },
  
  getCommentList(params?: Record<string, any>): Promise<ApiResponse<PageResponse<any>>> {
    return http.get('/admin/comment/list', { params })
  },
  
  deleteComment(id: number): Promise<ApiResponse<void>> {
    return http.delete(`/admin/comment/delete/${id}`)
  }
}
