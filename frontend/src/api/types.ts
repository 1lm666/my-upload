// 后端返回格式: { code: 1/0, msg: string, data: T }
export interface ApiResponse<T = any> {
  code: number
  msg?: string
  data: T
}
