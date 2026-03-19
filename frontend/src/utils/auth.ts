/**
 * 认证工具
 * 处理登录、权限验证等
 */

import { setStorage, getStorage, removeStorage } from './storage'

const TOKEN_KEY = 'token'
const USER_INFO_KEY = 'userInfo'

/**
 * 保存 token
 */
export function setToken(token: string): void {
  setStorage(TOKEN_KEY, token)
}

/**
 * 获取 token
 */
export function getToken(): string | null {
  return getStorage<string>(TOKEN_KEY)
}

/**
 * 删除 token
 */
export function removeToken(): void {
  removeStorage(TOKEN_KEY)
}

/**
 * 保存用户信息
 */
export function setUserInfo(userInfo: any): void {
  setStorage(USER_INFO_KEY, userInfo)
}

/**
 * 获取用户信息
 */
export function getUserInfo(): any | null {
  return getStorage(USER_INFO_KEY)
}

/**
 * 删除用户信息
 */
export function removeUserInfo(): void {
  removeStorage(USER_INFO_KEY)
}

/**
 * 检查是否已登录
 */
export function isLoggedIn(): boolean {
  return !!getToken()
}

/**
 * 清除所有认证信息
 */
export function clearAuth(): void {
  removeToken()
  removeUserInfo()
}

/**
 * 检查权限
 */
export function hasPermission(permission: string): boolean {
  // TODO: 实现权限检查逻辑
  return true
}
