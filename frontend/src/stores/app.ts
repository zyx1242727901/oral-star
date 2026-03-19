import { defineStore } from 'pinia'
import { ref } from 'vue'

export interface UserInfo {
  nickName?: string
  avatarUrl?: string
  openId?: string
}

export const useAppStore = defineStore('app', () => {
  // 应用是否显示
  const isAppShow = ref(true)
  
  // 用户信息
  const userInfo = ref<UserInfo | null>(null)
  
  // 是否已初始化
  const isInitialized = ref(false)

  // 初始化应用
  function initApp() {
    if (isInitialized.value) return
    isInitialized.value = true
    console.log('App initialized')
  }

  // 设置应用显示状态
  function setAppShow(show: boolean) {
    isAppShow.value = show
  }

  // 设置用户信息
  function setUserInfo(info: UserInfo | null) {
    userInfo.value = info
    if (info) {
      try {
        uni.setStorageSync('userInfo', info)
      } catch (e) {
        console.error('保存用户信息失败', e)
      }
    }
  }

  // 清除用户信息
  function clearUserInfo() {
    userInfo.value = null
    try {
      uni.removeStorageSync('userInfo')
    } catch (e) {
      console.error('清除用户信息失败', e)
    }
  }

  return {
    isAppShow,
    userInfo,
    isInitialized,
    initApp,
    setAppShow,
    setUserInfo,
    clearUserInfo
  }
})
