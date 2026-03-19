/**
 * 应用状态管理
 */

import { defineStore } from 'pinia'
import { ref } from 'vue'

export const useAppStore = defineStore('app', () => {
  // 状态
  const isLoading = ref(false)
  const networkStatus = ref('online')
  const theme = ref<'light' | 'dark'>('light')
  const language = ref('zh-CN')

  /**
   * 设置加载状态
   */
  function setLoading(loading: boolean) {
    isLoading.value = loading
  }

  /**
   * 设置网络状态
   */
  function setNetworkStatus(status: string) {
    networkStatus.value = status
  }

  /**
   * 切换主题
   */
  function toggleTheme() {
    theme.value = theme.value === 'light' ? 'dark' : 'light'
    uni.setStorageSync('theme', theme.value)
  }

  /**
   * 设置语言
   */
  function setLanguage(lang: string) {
    language.value = lang
    uni.setStorageSync('language', lang)
  }

  /**
   * 初始化应用
   */
  function initApp() {
    // 从本地存储恢复设置
    const savedTheme = uni.getStorageSync('theme')
    if (savedTheme) {
      theme.value = savedTheme
    }
    
    const savedLanguage = uni.getStorageSync('language')
    if (savedLanguage) {
      language.value = savedLanguage
    }

    // 监听网络状态
    uni.onNetworkStatusChange((res) => {
      networkStatus.value = res.isConnected ? 'online' : 'offline'
    })
  }

  return {
    isLoading,
    networkStatus,
    theme,
    language,
    setLoading,
    setNetworkStatus,
    toggleTheme,
    setLanguage,
    initApp
  }
})
