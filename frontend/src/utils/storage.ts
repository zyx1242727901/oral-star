/**
 * 本地存储封装
 * 统一管理本地存储操作
 */

/**
 * 存储数据
 */
export function setStorage(key: string, value: any): void {
  try {
    const data = JSON.stringify(value)
    uni.setStorageSync(key, data)
  } catch (error) {
    console.error('存储数据失败:', error)
  }
}

/**
 * 获取数据
 */
export function getStorage<T = any>(key: string): T | null {
  try {
    const data = uni.getStorageSync(key)
    if (data) {
      return JSON.parse(data)
    }
    return null
  } catch (error) {
    console.error('获取数据失败:', error)
    return null
  }
}

/**
 * 删除数据
 */
export function removeStorage(key: string): void {
  try {
    uni.removeStorageSync(key)
  } catch (error) {
    console.error('删除数据失败:', error)
  }
}

/**
 * 清空所有数据
 */
export function clearStorage(): void {
  try {
    uni.clearStorageSync()
  } catch (error) {
    console.error('清空数据失败:', error)
  }
}

/**
 * 获取存储信息
 */
export function getStorageInfo(): any {
  try {
    return uni.getStorageInfoSync()
  } catch (error) {
    console.error('获取存储信息失败:', error)
    return null
  }
}
