/**
 * 纸质练习录入相关接口
 */

import request from './request'
import type { PaperSubmitRequest, PaperSubmitResponse, TodayPaperStatus } from '../types/paper'

/**
 * 提交纸质练习记录
 */
export const submitPaper = (data: PaperSubmitRequest): Promise<PaperSubmitResponse> => {
  return request.post<PaperSubmitResponse>('/api/v1/paper/submit', data)
}

/**
 * 获取今日录入状态
 */
export const getTodayPaperStatus = (childId: number): Promise<TodayPaperStatus> => {
  return request.get<TodayPaperStatus>(`/api/v1/paper/today-status?childId=${childId}`)
}
