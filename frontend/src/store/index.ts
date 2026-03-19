/**
 * Pinia 状态管理入口
 */

import { createPinia } from 'pinia'

// 创建 pinia 实例
const pinia = createPinia()

export default pinia

// 导出所有 store
export { useUserStore } from './user'
export { useChildStore } from './child'
export { usePracticeStore } from './practice'
export { useAppStore } from './app'
