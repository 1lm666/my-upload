import http from './axios'
import type { ApiResponse } from './types'

export interface Comment {
  id: number
  articleId: number
  userId: number
  parentId: number | null
  content: string
  nickname?: string
  createTime: string
  replies?: Comment[]
}

export const commentApi = {
  // 获取文章下的评论列表
  getList(articleId: number): Promise<ApiResponse<Comment[]>> {
    return http.get(`/comment/list/${articleId}`)
  },
  
  // 添加评论
  add(articleId: number, content: string, parentId?: number): Promise<ApiResponse<void>> {
    return http.post('/comment/add', { articleId, content, parentId })
  },
  
  // 删除评论
  delete(id: number): Promise<ApiResponse<void>> {
    return http.delete(`/comment/delete/${id}`)
  }
}
