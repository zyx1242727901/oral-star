/**
 * 离线缓存工具
 * 用于管理离线数据缓存
 */

import { setStorage, getStorage, removeStorage } from './storage'

const CACHE_PREFIX = 'offline_cache_'
const CACHE_EXPIRY_PREFIX = 'offline_expiry_'

/**
 * 缓存数据
 */
export function setCache(key: string, data: any, expiryMinutes: number = 60): void {
  const cacheKey = CACHE_PREFIX + key
  const expiryKey = CACHE_EXPIRY_PREFIX + key
  
  const now = new Date()
  const expiry = new Date(now.getTime() + expiryMinutes * 60 * 1000)
  
  setStorage(cacheKey, data)
  setStorage(expiryKey, expiry.getTime())
}

/**
 * 获取缓存数据
 */
export function getCache<T = any>(key: string): T | null {
  const cacheKey = CACHE_PREFIX + key
  const expiryKey = CACHE_EXPIRY_PREFIX + key
  
  const expiry = getStorage<number>(expiryKey)
  
  // 检查是否过期
  if (expiry && expiry < Date.now()) {
    removeCache(key)
    return null
  }
  
  return getStorage<T>(cacheKey)
}

/**
 * 删除缓存
 */
export function removeCache(key: string): void {
  const cacheKey = CACHE_PREFIX + key
  const expiryKey = CACHE_EXPIRY_PREFIX + key
  
  removeStorage(cacheKey)
  removeStorage(expiryKey)
}

/**
 * 清空所有缓存
 */
export function clearCache(): void {
  const storageInfo = uni.getStorageInfoSync()
  const keys = storageInfo.keys
  
  keys.forEach(key => {
    if (key.startsWith(CACHE_PREFIX) || key.startsWith(CACHE_EXPIRY_PREFIX)) {
      uni.removeStorageSync(key)
    }
  })
}

/**
 * 检查网络状态
 */
export function checkNetworkStatus(): Promise<boolean> {
  return new Promise((resolve) => {
    uni.getNetworkType({
      success: (res) => {
        resolve(res.networkType !== 'none')
      },
      fail: () => {
        resolve(false)
      }
    })
  })
}

/**
 * 同步离线数据
 */
export async function syncOfflineData(): Promise<void> {
  const isOnline = await checkNetworkStatus()
  
  if (!isOnline) {
    console.log('当前离线，跳过同步')
    return
  }
  
  // TODO: 实现离线数据同步逻辑
  // 1. 获取本地未同步的数据
  // 2. 上传到服务器
  // 3. 清除本地缓存
}
