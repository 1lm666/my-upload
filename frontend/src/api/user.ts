import http from './axios'
import { login } from './axios'
import type { ApiResponse } from './types'

export interface User {
  id: number
  username: string
  nickname?: string
  password?: string
  email?: string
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

export interface Tag {
  id: number
  name: string
}

export interface Category {
  id: number
  name: string
}

export interface Article {
  id: number
  title: string
  content: string
  summary: string
  categoryIds?: number[]
  categoryNames?: string[]
  status: number
  viewCount: number
  likeCount: number
  createTime: string
  tagIds?: number[]
  tagNames?: string[]
}

export const userApi = {
  register(data: LoginRequest): Promise<ApiResponse<void>> {
    return login('/user/register', data)
  },
  
  login(data: LoginRequest): Promise<ApiResponse<string>> {
    return login('/user/login', data)
  },
  
  getInfo(): Promise<ApiResponse<User>> {
    return http.get('/user/info')
  },
  
  updateInfo(data: Partial<User>): Promise<ApiResponse<void>> {
    return http.put('/user/update', data)
  },
  
  updatePassword(data: UpdatePasswordRequest): Promise<ApiResponse<string>> {
    return http.put('/user/updatepwd', data)
  },
  
  logout(): Promise<ApiResponse<string>> {
    return http.put('/user/logout')
  },
  
  getMyArticles(params?: { page?: number; pageSize?: number }): Promise<ApiResponse<PageResponse<Article>>> {
    return http.get('/user/articles', { params })
  },
  
  getMyArticleDetail(id: number): Promise<ApiResponse<Article>> {
    return http.get(`/user/article/${id}`)
  },

  addArticle(data: Partial<Article>): Promise<ApiResponse<Article>> {
    return http.post('/user/article', data)
  },

  updateArticle(data: Partial<Article>): Promise<ApiResponse<void>> {
    return http.put('/user/article', data)
  },

  deleteArticle(id: number): Promise<ApiResponse<void>> {
    return http.delete(`/user/article/${id}`)
  },

  getCategoryList(): Promise<ApiResponse<Category[]>> {
    return http.get('/category/list')
  },

  getTagList(): Promise<ApiResponse<Tag[]>> {
    return http.get('/tag/list')
  }
}
