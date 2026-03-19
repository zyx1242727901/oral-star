/**
 * 练习相关接口
 */

import request from './request'
import type { 
  PracticeSession,
  PracticeResult,
  PracticeSummary
} from '../types/practice'

/**
 * 获取练习会话
 */
export const getPracticeSession = (sessionId: string): Promise<PracticeSession> => {
  return request.get<PracticeSession>(`/api/practice/session/${sessionId}`)
}

/**
 * 获取练习结果
 */
export const getPracticeResult = (sessionId: string): Promise<PracticeResult> => {
  return request.get<PracticeResult>(`/api/practice/result/${sessionId}`)
}

/**
 * 获取练习汇总
 */
export const getPracticeSummary = (childId: number): Promise<PracticeSummary> => {
  return request.get<PracticeSummary>(`/api/practice/summary/${childId}`)
}

/**
 * 结束练习
 */
export const endPractice = (sessionId: string): Promise<void> => {
  return request.post<void>(`/api/practice/end/${sessionId}`)
}

/**
 * 获取练习历史
 */
export const getPracticeHistory = (params: { 
  childId: number
  page: number
  pageSize: number 
}): Promise<PracticeSession[]> => {
  return request.get<PracticeSession[]>('/api/practice/history', params)
}

/**
 * 完成练习
 */
export const completePractice = (sessionId: string): Promise<PracticeResult> => {
  return request.post<PracticeResult>(`/api/practice/complete/${sessionId}`)
}

/**
 * 开始练习
 */
export const startPractice = (params: {
  childId: number
  difficulty: string
  questionCount: number
  operations: string[]
}): Promise<{ sessionId: string; questions: any[] }> => {
  return request.post<{ sessionId: string; questions: any[] }>('/api/practice/start', params)
}
