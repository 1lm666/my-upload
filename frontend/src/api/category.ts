import http from './axios'
import type { ApiResponse } from './types'

export interface Category {
  id: number
  name: string
  description: string
  createTime: string
  updateTime: string
}

export const categoryApi = {
  // 获取分类列表
  getList(): Promise<ApiResponse<Category[]>> {
    return http.get('/category/list')
  },
  
  // 获取分类下的文章（分页）
  getDetail(id: number, page = 1, pageSize = 10): Promise<ApiResponse<any>> {
    return http.get(`/category/detail/${id}`, { params: { page, pageSize } })
  }
}
