/**
 * 用户相关接口
 */

import request from './request'
import type { LoginRequest, LoginResponse, UserInfo } from '../types/user'

/**
 * 微信登录
 */
export const wxLogin = (code: string): Promise<LoginResponse> => {
  return request.post<LoginResponse>('/api/v1/user/login', { code })
}

/**
 * 用户登录（兼容旧接口）
 */
export const login = (data: LoginRequest): Promise<LoginResponse> => {
  return request.post<LoginResponse>('/api/v1/user/login', data)
}

/**
 * 获取用户信息
 */
export const getUserInfo = (): Promise<UserInfo> => {
  return request.get<UserInfo>('/api/v1/user/info')
}

/**
 * 更新用户信息
 */
export const updateUserInfo = (data: Partial<UserInfo>): Promise<UserInfo> => {
  return request.put<UserInfo>('/api/v1/user/info', data)
}

/**
 * 退出登录
 */
export const logout = (): Promise<void> => {
  return request.post<void>('/api/v1/user/logout')
}

/**
 * 设置家长密码
 */
export const setPassword = (password: string): Promise<{ success: boolean }> => {
  return request.post<{ success: boolean }>('/api/v1/user/password/set', { password })
}

/**
 * 验证家长密码
 */
export const verifyPassword = (password: string): Promise<{ success: boolean; verified: boolean }> => {
  return request.post<{ success: boolean; verified: boolean }>('/api/v1/user/password/verify', { password })
}

/**
 * 重置家长密码
 */
export const resetPassword = (newPassword: string): Promise<{ success: boolean }> => {
  return request.post<{ success: boolean }>('/api/v1/user/password/reset', { newPassword })
}
