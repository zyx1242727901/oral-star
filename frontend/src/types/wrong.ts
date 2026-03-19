/**
 * 错题相关类型定义
 */

/**
 * 题目类型枚举
 */
export type QuestionType = 'add' | 'subtract' | 'multiply' | 'divide' | 'mixed'

/**
 * 错题记录
 */
export interface WrongQuestion {
  /** 错题ID */
  id: number
  /** 题目ID */
  questionId: number
  /** 第一个操作数 */
  num1: number
  /** 第二个操作数 */
  num2: number
  /** 运算符 */
  operator: string
  /** 题目类型 */
  questionType: QuestionType
  /** 用户答案 */
  userAnswer: string
  /** 正确答案 */
  correctAnswer: string
  /** 错误次数 */
  wrongCount: number
  /** 最近错误时间 */
  lastWrongTime: string
  /** 创建时间 */
  createdAt: string
}

/**
 * 错题统计
 */
export interface WrongQuestionStats {
  /** 总错题数 */
  totalCount: number
  /** 加法错题数 */
  addCount: number
  /** 减法错题数 */
  subtractCount: number
  /** 乘法错题数 */
  multiplyCount: number
  /** 除法错题数 */
  divideCount: number
  /** 混合运算错题数 */
  mixedCount: number
  /** 各题型占比 */
  typePercentage: {
    add: number
    subtract: number
    multiply: number
    divide: number
    mixed: number
  }
  /** 最近7天错题趋势 */
  weeklyTrend: {
    date: string
    count: number
  }[]
}

/**
 * 错题列表请求参数
 */
export interface WrongQuestionListParams {
  /** 孩子ID */
  childId: number
  /** 题型筛选 */
  questionType?: QuestionType | 'all'
  /** 页码 */
  page?: number
  /** 每页数量 */
  pageSize?: number
}

/**
 * 错题列表响应
 */
export interface WrongQuestionListResponse {
  /** 错题列表 */
  list: WrongQuestion[]
  /** 总数 */
  total: number
  /** 当前页 */
  page: number
  /** 每页数量 */
  pageSize: number
}

/**
 * 筛选选项
 */
export const QUESTION_TYPE_OPTIONS = [
  { label: '全部', value: 'all' },
  { label: '加法', value: 'add' },
  { label: '减法', value: 'subtract' },
  { label: '乘法', value: 'multiply' },
  { label: '除法', value: 'divide' },
  { label: '混合', value: 'mixed' }
] as const

/**
 * 运算符映射
 */
export const OPERATOR_MAP: Record<string, string> = {
  '+': '加法',
  '-': '减法',
  '×': '乘法',
  '÷': '除法'
}
