/**
 * 邀请相关接口
 */

import request from './request'
import type { InviteStats, InviteRecord, InviteReward } from '../types/invite'

/**
 * 获取邀请统计信息
 */
export const getInviteStats = (): Promise<InviteStats> => {
  return request.get<InviteStats>('/api/v1/invite/stats')
}

/**
 * 生成邀请码
 */
export const generateInviteCode = (): Promise<{ code: string }> => {
  return request.post<{ code: string }>('/api/v1/invite/generate')
}

/**
 * 验证邀请码
 */
export const verifyInviteCode = (code: string): Promise<{ valid: boolean; message?: string }> => {
  return request.post<{ valid: boolean; message?: string }>('/api/v1/invite/verify', { code })
}

/**
 * 获取邀请记录
 */
export const getInviteRecords = (params: { page: number; pageSize: number }): Promise<{ list: InviteRecord[]; total: number }> => {
  return request.get<{ list: InviteRecord[]; total: number }>('/api/v1/invite/records', params)
}

/**
 * 获取邀请奖励
 */
export const getInviteRewards = (): Promise<InviteReward> => {
  return request.get<InviteReward>('/api/v1/invite/rewards')
}

/**
 * 分享邀请
 */
export const shareInvite = (code: string): Promise<{ success: boolean }> => {
  return request.post<{ success: boolean }>('/api/v1/invite/share', { code })
}
