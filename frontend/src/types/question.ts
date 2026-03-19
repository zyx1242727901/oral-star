/**
 * 题目类型定义
 */

/**
 * 题目
 */
export interface Question {
  id: number
  num1: number
  num2: number
  operator: '+' | '-' | '*' | '/'
  answer: number
  difficulty: string
  createTime?: string
}

/**
 * 生成题目请求
 */
export interface GenerateQuestionRequest {
  difficulty?: string
  questionsPerSheet?: number
  practiceMode?: 'online' | 'pdf'
  operations?: string[]
  childId?: number
  // 摸底测试参数
  grade?: number
  count?: number
  type?: 'placement_test' | 'practice'
}

/**
 * 生成题目响应
 */
export interface GenerateQuestionResponse {
  session: any
  questions: Question[]
}

/**
 * 提交答案请求
 */
export interface SubmitAnswerRequest {
  sessionId: string
  questionId: number
  answer: string
}

/**
 * 提交答案响应
 */
export interface SubmitAnswerResponse {
  success: boolean
  message?: string
  isCorrect: boolean
  correctAnswer: number
  correctCount: number
  wrongCount: number
}
