import http from './axios'
import type { ApiResponse } from './types'

export interface Tag {
  id: number
  name: string
  createTime: string
  updateTime: string
}

export const tagApi = {
  // 获取标签列表
  getList(): Promise<ApiResponse<Tag[]>> {
    return http.get('/tag/list')
  },
  
  // 获取标签下的文章
  getArticles(id: number): Promise<ApiResponse<any[]>> {
    return http.get(`/tag/${id}/articles`)
  }
}
