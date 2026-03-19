/**
 * 设置相关类型定义
 */

/**
 * 练习设置
 */
export interface PracticeSettings {
  /** 题型设置 */
  operations: OperationType[]
  /** 难度模式 */
  difficultyMode: 'auto' | 'manual'
  /** 手动难度等级 */
  difficultyLevel?: string
  /** 每日目标题数 */
  dailyTarget: number
  /** 答题倒计时 */
  enableTimer: boolean
  /** 音效 */
  enableSound: boolean
  /** 震动反馈 */
  enableVibration: boolean
}

/**
 * 题型
 */
export type OperationType = 'add' | 'sub' | 'mul' | 'div' | 'mixed' | 'decimal' | 'fraction'

/**
 * 题型配置
 */
export interface OperationConfig {
  type: OperationType
  label: string
  icon: string
  description?: string
  minGrade?: number
  isPremium?: boolean
}

/**
 * 难度等级配置
 */
export interface DifficultyConfig {
  level: string
  label: string
  description: string
  grade: number
}
