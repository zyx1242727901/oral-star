/**
 * API 响应类型定义
 */

/**
 * 通用 API 响应
 */
export interface ApiResponse<T = any> {
  success: boolean
  message?: string
  data?: T
  code?: number
  timestamp?: number
}

/**
 * 分页请求
 */
export interface PageRequest {
  page: number
  pageSize: number
}

/**
 * 分页响应
 */
export interface PageResponse<T> {
  list: T[]
  total: number
  page: number
  pageSize: number
  totalPages: number
}

/**
 * 列表响应
 */
export interface ListResponse<T> {
  list: T[]
  total: number
}
