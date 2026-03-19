/**
 * 成就类型定义
 */

/**
 * 成就
 */
export interface Achievement {
  id: number
  title: string
  description: string
  icon?: string
  type: string
  target: number
  reward?: string
  createTime?: string
}

/**
 * 成就进度
 */
export interface AchievementProgress {
  achievementId: number
  current: number
  target: number
  progress: number
  isCompleted: boolean
  completedTime?: string
  isClaimed: boolean
}

/**
 * 成就类型
 */
export type AchievementType = 
  | 'practice_count'      // 练习次数
  | 'correct_count'       // 正确题数
  | 'streak_days'         // 连续打卡天数
  | 'accuracy'            // 正确率
  | 'speed'               // 速度
  | 'master_difficulty'   // 掌握难度
  | 'complete_all'        // 完成所有成就
