/**
 * 周报相关类型定义
 */

/**
 * 周报数据
 */
export interface WeeklyReport {
  /** 周开始日期 */
  weekStart: string
  /** 周结束日期 */
  weekEnd: string
  /** 本周练习天数 */
  practiceDays: number
  /** 本周完成总题数 */
  totalQuestions: number
  /** 本周正确题数 */
  correctQuestions: number
  /** 本周平均正确率 */
  accuracy: number
  /** 正确率趋势（7天） */
  accuracyTrend: DailyAccuracy[]
  /** 与上周对比（付费功能） */
  weekComparison?: WeekComparison
  /** 薄弱题型分析（付费功能） */
  weakPoints?: WeakPoint[]
}

/**
 * 每日正确率
 */
export interface DailyAccuracy {
  /** 日期 */
  date: string
  /** 正确率 */
  accuracy: number
  /** 题目数量 */
  questionCount: number
}

/**
 * 周对比数据
 */
export interface WeekComparison {
  /** 练习天数变化 */
  practiceDaysChange: number
  /** 题目数量变化 */
  questionsChange: number
  /** 正确率变化 */
  accuracyChange: number
}

/**
 * 薄弱点分析
 */
export interface WeakPoint {
  /** 题型 */
  type: 'add' | 'subtract' | 'multiply' | 'divide' | 'mixed'
  /** 题型名称 */
  typeName: string
  /** 正确率 */
  accuracy: number
  /** 错题数量 */
  wrongCount: number
  /** 建议 */
  suggestion: string
}

/**
 * 题型名称映射
 */
export const TYPE_NAME_MAP: Record<string, string> = {
  add: '加法',
  subtract: '减法',
  multiply: '乘法',
  divide: '除法',
  mixed: '混合运算'
}

/**
 * 题型颜色映射
 */
export const TYPE_COLOR_MAP: Record<string, string> = {
  add: '#52c41a',
  subtract: '#1890ff',
  multiply: '#faad14',
  divide: '#722ed1',
  mixed: '#eb2f96'
}
