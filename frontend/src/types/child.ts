/**
 * 孩子类型定义
 */

/**
 * 孩子信息
 */
export interface ChildInfo {
  id: number
  name: string
  nickname?: string
  avatar?: string
  gender?: 'male' | 'female'
  age?: number
  grade?: number
  level?: number
  exp?: number
  dailyGoal?: number
  isActive?: boolean
  isFrozen?: boolean
  parentId?: number
  createTime?: string
  updateTime?: string
}

/**
 * 创建孩子请求
 */
export interface CreateChildRequest {
  name: string
  nickname?: string
  avatar?: string
  gender?: 'male' | 'female'
  age?: number
  grade?: number
  dailyGoal?: number
}

/**
 * 更新孩子请求
 */
export interface UpdateChildRequest {
  name?: string
  nickname?: string
  avatar?: string
  gender?: 'male' | 'female'
  age?: number
  grade?: number
  dailyGoal?: number
}

/**
 * 年级选项
 */
export const GRADE_OPTIONS = [
  { value: 1, label: '一年级' },
  { value: 2, label: '二年级' },
  { value: 3, label: '三年级' },
  { value: 4, label: '四年级' },
  { value: 5, label: '五年级' },
  { value: 6, label: '六年级' }
]

/**
 * 头像选项
 */
export const AVATAR_OPTIONS = [
  '👦', '👧', '🧒', '👶', '🐱', '🐶', '🐰', '🐼', '🦊', '🐻', '🐯', '🦁'
]
