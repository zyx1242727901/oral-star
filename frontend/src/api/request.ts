/**
 * HTTP 请求封装
 * 基于 uni.request 封装，包含拦截器和 token 处理
 */

import type { ApiResponse } from '../types/api'

// 请求配置接口
export interface RequestConfig {
  url: string
  method?: 'GET' | 'POST' | 'PUT' | 'DELETE'
  data?: any
  header?: Record<string, string>
  timeout?: number
}

// 请求拦截器类型
type RequestInterceptor = (config: RequestConfig) => RequestConfig
// 响应拦截器类型
type ResponseInterceptor = (response: any) => any

class Request {
  private baseURL: string
  private requestInterceptors: RequestInterceptor[] = []
  private responseInterceptors: ResponseInterceptor[] = []

  constructor() {
    // 根据环境设置基础 URL
    this.baseURL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080'
  }

  /**
   * 添加请求拦截器
   */
  addRequestInterceptor(interceptor: RequestInterceptor) {
    this.requestInterceptors.push(interceptor)
  }

  /**
   * 添加响应拦截器
   */
  addResponseInterceptor(interceptor: ResponseInterceptor) {
    this.responseInterceptors.push(interceptor)
  }

  /**
   * 发送请求
   */
  request<T = any>(config: RequestConfig): Promise<ApiResponse<T>> {
    // 应用请求拦截器
    let finalConfig = { ...config }
    for (const interceptor of this.requestInterceptors) {
      finalConfig = interceptor(finalConfig)
    }

    return new Promise((resolve, reject) => {
      uni.request({
        url: this.baseURL + finalConfig.url,
        method: finalConfig.method || 'GET',
        data: finalConfig.data,
        header: {
          'Content-Type': 'application/json',
          ...finalConfig.header
        },
        timeout: finalConfig.timeout || 30000,
        success: (res: any) => {
          // 应用响应拦截器
          let response = res
          for (const interceptor of this.responseInterceptors) {
            response = interceptor(response)
          }
          resolve(response.data)
        },
        fail: (err: any) => {
          reject(err)
        }
      })
    })
  }

  /**
   * GET 请求
   */
  get<T = any>(url: string, data?: any): Promise<ApiResponse<T>> {
    return this.request<T>({ url, method: 'GET', data })
  }

  /**
   * POST 请求
   */
  post<T = any>(url: string, data?: any): Promise<ApiResponse<T>> {
    return this.request<T>({ url, method: 'POST', data })
  }

  /**
   * PUT 请求
   */
  put<T = any>(url: string, data?: any): Promise<ApiResponse<T>> {
    return this.request<T>({ url, method: 'PUT', data })
  }

  /**
   * DELETE 请求
   */
  delete<T = any>(url: string, data?: any): Promise<ApiResponse<T>> {
    return this.request<T>({ url, method: 'DELETE', data })
  }
}

// 创建请求实例
const request = new Request()

// 添加 token 拦截器
request.addRequestInterceptor((config) => {
  // 从本地存储获取 token
  const token = uni.getStorageSync('token')
  if (token) {
    config.header = {
      ...config.header,
      'Authorization': `Bearer ${token}`
    }
  }
  return config
})

// 添加响应拦截器
request.addResponseInterceptor((response) => {
  // 统一处理响应
  if (response.statusCode >= 200 && response.statusCode < 300) {
    return response
  }
  
  // 处理错误
  if (response.statusCode === 401) {
    // token 过期，跳转登录
    uni.showToast({
      title: '登录已过期，请重新登录',
      icon: 'none'
    })
    // 跳转到登录页
    uni.navigateTo({ url: '/pages/login/index' })
  }
  
  return response
})

export default request
