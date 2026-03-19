/**
 * 纸质练习录入相关类型定义
 */

/**
 * 纸质练习录入请求
 */
export interface PaperSubmitRequest {
  /** 孩子ID */
  childId: number
  /** 总题数 */
  totalCount: number
  /** 正确题数 */
  correctCount: number
  /** 题型列表 */
  operations: string[]
  /** 录入日期 */
  date?: string
}

/**
 * 纸质练习录入响应
 */
export interface PaperSubmitResponse {
  /** 是否成功 */
  success: boolean
  /** 消息 */
  message?: string
  /** 获得的经验值 */
  expGained?: number
  /** 正确率 */
  accuracy?: number
  /** 是否完成打卡 */
  checkedIn?: boolean
}

/**
 * 今日录入状态
 */
export interface TodayPaperStatus {
  /** 今日是否已录入 */
  hasSubmitted: boolean
  /** 录入记录 */
  record?: {
    totalCount: number
    correctCount: number
    operations: string[]
    submitTime: string
  }
}
