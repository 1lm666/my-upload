import http from './axios'
import type { ApiResponse } from './types'

export interface Article {
  id: number
  title: string
  content: string
  summary: string
  categoryId: number
  categoryName: string
  tagIds: number[]
  viewCount: number
  likeCount: number
  status: number
  createTime: string
  updateTime: string
}

export interface PageResponse<T> {
  list: T[]
  pageNum: number
  pageSize: number
  total: number
  pages: number
}

export interface ArticleQuery {
  page?: number
  pageSize?: number
  categoryId?: number
  tagId?: number
  keyword?: string
  authorId?: number
}

export const articleApi = {
  getList(params?: ArticleQuery): Promise<ApiResponse<PageResponse<Article>>> {
    return http.get('/article/list', { params })
  },
  
  getDetail(id: number): Promise<ApiResponse<Article>> {
    return http.get(`/article/detail/${id}`)
  },
  
  getHot(): Promise<ApiResponse<Article[]>> {
    return http.get('/article/hot')
  },
  
  like(id: number): Promise<ApiResponse<void>> {
    return http.post('/article/like', null, { params: { id } })
  }
}
