/**
 * 错题相关接口
 */

import request from './request'
import type { 
  WrongQuestion, 
  WrongQuestionStats, 
  WrongQuestionListParams,
  WrongQuestionListResponse 
} from '../types/wrong'

/**
 * 获取错题列表
 */
export const getWrongQuestionList = (params: WrongQuestionListParams): Promise<WrongQuestionListResponse> => {
  return request.get<WrongQuestionListResponse>('/api/v1/wrong-question/list', { params })
}

/**
 * 获取错题统计
 */
export const getWrongQuestionStats = (childId: number): Promise<WrongQuestionStats> => {
  return request.get<WrongQuestionStats>(`/api/v1/wrong-question/stats/${childId}`)
}

/**
 * 添加到错题本
 */
export const addToWrongBook = (questionId: number, childId: number): Promise<void> => {
  return request.post<void>('/api/v1/wrong-question/add', { questionId, childId })
}

/**
 * 从错题本移除
 */
export const removeFromWrongBook = (questionId: number, childId: number): Promise<void> => {
  return request.delete<void>(`/api/v1/wrong-question/remove/${questionId}/${childId}`)
}

/**
 * 错题练习
 */
export const practiceWrongQuestions = (childId: number): Promise<{ sessionId: string }> => {
  return request.post<{ sessionId: string }>(`/api/v1/wrong-question/practice/${childId}`)
}

/**
 * 清除错题本
 */
export const clearWrongBook = (childId: number): Promise<void> => {
  return request.delete<void>(`/api/v1/wrong-question/clear/${childId}`)
}

/**
 * 获取错题详情（付费功能）
 */
export const getWrongQuestionDetail = (wrongId: number): Promise<WrongQuestion & { errorHistory: { time: string; userAnswer: string }[] }> => {
  return request.get<WrongQuestion & { errorHistory: { time: string; userAnswer: string }[] }>(`/api/v1/wrong-question/detail/${wrongId}`)
}
