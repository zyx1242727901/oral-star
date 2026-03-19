/**
 * 练习类型定义
 */

/**
 * 练习会话
 */
export interface PracticeSession {
  sessionId: string
  childId?: number
  startTime: string
  endTime?: string
  correctCount: number
  wrongCount: number
  totalCount: number
  difficulty?: string
  operations?: string[]
}

/**
 * 练习结果
 */
export interface PracticeResult {
  sessionId: string
  childId?: number
  correctCount: number
  wrongCount: number
  totalCount: number
  accuracy: number
  duration: number
  questions: any[]
  wrongQuestions: any[]
}

/**
 * 练习汇总
 */
export interface PracticeSummary {
  totalCount: number
  correctCount: number
  wrongCount: number
  accuracy: number
  totalDuration: number
  averageDuration: number
  dailyStats: any[]
}

/**
 * 首页数据
 */
export interface HomeData {
  todayCount: number
  totalCorrect: number
  totalWrong: number
  currentStreak: number
  recentSessions: PracticeSession[]
}

/**
 * 每日统计
 */
export interface DailyStats {
  date: string
  count: number
  correctCount: number
  wrongCount: number
  accuracy: number
  duration: number
}
