/**
 * 首页相关接口
 */

import request from './request'

/**
 * 孩子信息（首页展示用）
 */
export interface ChildInfoForHome {
  id: number
  name: string
  grade: number
  avatarId: number
  level: number
  exp: number
  expToNextLevel: number
  themeColor: string
}

/**
 * 今日统计
 */
export interface TodayStats {
  completed: number
  target: number
  accuracy: number
  streakDays: number
}

/**
 * 本周统计
 */
export interface WeekStats {
  totalQuestions: number
  avgAccuracy: number
  practiceDays: number
}

/**
 * 家长首页响应
 */
export interface ParentHomeResponse {
  hasChild: boolean
  childInfo: ChildInfoForHome | null
  todayStats: TodayStats
  weekStats: WeekStats
  wrongCount: number
}

/**
 * 获取家长首页数据
 */
export const getParentHomeData = (childId?: number): Promise<ParentHomeResponse> => {
  const params = childId ? { childId } : {}
  return request.get<ParentHomeResponse>('/api/v1/home/parent', params)
}

/**
 * 孩子首页响应
 */
export interface ChildHomeResponse {
  childInfo: {
    id: number
    name: string
    grade: number
    avatarId: number
    level: number
    themeColor: string
  } | null
  todayProgress: {
    completed: number
    target: number
    isTargetReached: boolean
  }
  achievementsPreview: Array<{
    code: string
    name: string
    icon: string
    unlockedAt: string
  }>
  stats: {
    streakDays: number
    totalCorrect: number
    level: number
    exp: number
    expToNextLevel: number
  }
}

/**
 * 获取孩子首页数据
 */
export const getChildHomeData = (childId?: number): Promise<ChildHomeResponse> => {
  const params = childId ? { childId } : {}
  return request.get<ChildHomeResponse>('/api/v1/home/child', params)
}
