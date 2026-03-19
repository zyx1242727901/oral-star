/**
 * 成就相关接口
 */

import request from './request'
import type { Achievement, AchievementProgress } from '../types/achievement'

/**
 * 获取成就列表
 */
export const getAchievements = (childId: number): Promise<Achievement[]> => {
  return request.get<Achievement[]>(`/api/achievement/list/${childId}`)
}

/**
 * 获取成就进度
 */
export const getAchievementProgress = (childId: number): Promise<AchievementProgress[]> => {
  return request.get<AchievementProgress[]>(`/api/achievement/progress/${childId}`)
}

/**
 * 领取成就奖励
 */
export const claimAchievementReward = (achievementId: number): Promise<void> => {
  return request.post<void>(`/api/achievement/claim/${achievementId}`)
}

/**
 * 获取成就详情
 */
export const getAchievementDetail = (achievementId: number): Promise<Achievement> => {
  return request.get<Achievement>(`/api/achievement/${achievementId}`)
}
