/**
 * 用户状态管理
 */

import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import type { UserInfo } from '../types/user'
import * as userApi from '../api/user'

export const useUserStore = defineStore('user', () => {
  // 状态
  const userInfo = ref<UserInfo | null>(null)
  const token = ref<string>('')
  const isLoggedIn = computed(() => !!token.value)

  /**
   * 登录
   */
  async function login(data: any) {
    const response = await userApi.login(data)
    token.value = response.token
    userInfo.value = response.user
    // 保存到本地存储
    uni.setStorageSync('token', response.token)
    uni.setStorageSync('userInfo', response.user)
  }

  /**
   * 获取用户信息
   */
  async function fetchUserInfo() {
    const info = await userApi.getUserInfo()
    userInfo.value = info
    uni.setStorageSync('userInfo', info)
  }

  /**
   * 更新用户信息
   */
  async function updateUserInfo(data: Partial<UserInfo>) {
    const info = await userApi.updateUserInfo(data)
    userInfo.value = info
    uni.setStorageSync('userInfo', info)
  }

  /**
   * 退出登录
   */
  async function logout() {
    await userApi.logout()
    token.value = ''
    userInfo.value = null
    // 清除本地存储
    uni.removeStorageSync('token')
    uni.removeStorageSync('userInfo')
  }

  /**
   * 从本地存储恢复状态
   */
  function restoreFromStorage() {
    const savedToken = uni.getStorageSync('token')
    const savedUserInfo = uni.getStorageSync('userInfo')
    if (savedToken) {
      token.value = savedToken
    }
    if (savedUserInfo) {
      userInfo.value = savedUserInfo
    }
  }

  return {
    userInfo,
    token,
    isLoggedIn,
    login,
    fetchUserInfo,
    updateUserInfo,
    logout,
    restoreFromStorage
  }
})
