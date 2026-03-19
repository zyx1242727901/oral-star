/**
 * 报告相关接口
 */

import request from './request'
import type { WeeklyReport } from '@/types/report'

/**
 * 获取周报数据
 */
export const getWeeklyReport = (childId: number): Promise<WeeklyReport> => {
  return request.get<WeeklyReport>(`/api/v1/report/weekly/${childId}`)
}

/**
 * 获取学习报告
 */
export const getStudyReport = (childId: number, period: string): Promise<WeeklyReport> => {
  return request.get<WeeklyReport>(`/api/v1/report/study/${childId}`, { params: { period } })
}

/**
 * 获取能力分析
 */
export const getAbilityAnalysis = (childId: number): Promise<{ weakPoints: WeeklyReport['weakPoints'] }> => {
  return request.get<{ weakPoints: WeeklyReport['weakPoints'] }>(`/api/v1/report/ability/${childId}`)
}

/**
 * 获取知识点掌握情况
 */
export const getKnowledgeMastery = (childId: number): Promise<{ masteryList: { type: string; mastery: number }[] }> => {
  return request.get<{ masteryList: { type: string; mastery: number }[] }>(`/api/v1/report/knowledge/${childId}`)
}

/**
 * 导出报告
 */
export const exportReport = (childId: number, period: string): Promise<{ downloadUrl: string }> => {
  return request.get<{ downloadUrl: string }>(`/api/v1/report/export/${childId}`, { params: { period } })
}
