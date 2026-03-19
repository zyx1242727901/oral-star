/**
 * 打卡相关接口
 */

import request from './request'

/**
 * 每日打卡
 */
export const dailyCheckIn = (childId: number): Promise<any> => {
  return request.post<any>(`/api/checkin/daily/${childId}`)
}

/**
 * 获取打卡记录
 */
export const getCheckInRecords = (childId: number): Promise<any[]> => {
  return request.get<any[]>(`/api/checkin/records/${childId}`)
}

/**
 * 获取连续打卡天数
 */
export const getCheckInStreak = (childId: number): Promise<number> => {
  return request.get<number>(`/api/checkin/streak/${childId}`)
}

/**
 * 获取打卡奖励
 */
export const getCheckInReward = (childId: number): Promise<any> => {
  return request.get<any>(`/api/checkin/reward/${childId}`)
}

/**
 * 领取打卡奖励
 */
export const claimCheckInReward = (childId: number, days: number): Promise<void> => {
  return request.post<void>(`/api/checkin/claim/${childId}`, { days })
}
