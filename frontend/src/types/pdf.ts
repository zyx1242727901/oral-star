/**
 * PDF 相关类型定义
 */

/**
 * PDF 生成设置
 */
export interface PdfSettings {
  /** 题目数量 */
  questionCount: 20 | 50 | 100
  /** 题型选择 */
  operations: ('add' | 'sub' | 'mul' | 'div')[]
  /** 难度选择 */
  difficultyMode: 'follow' | 'manual'
  /** 手动选择的难度 */
  difficulty?: string
  /** 是否包含答案页 */
  includeAnswer: boolean
  /** 纸张方向 */
  paperOrientation: 'portrait' | 'landscape'
}

/**
 * PDF 生成请求
 */
export interface PdfGenerateRequest {
  childId: number
  questionCount: number
  operations: string[]
  difficulty?: string
  includeAnswer: boolean
  paperOrientation: string
}

/**
 * PDF 生成响应
 */
export interface PdfGenerateResponse {
  success: boolean
  fileId?: string
  fileUrl?: string
  message?: string
}

/**
 * PDF 文件信息
 */
export interface PdfFileInfo {
  id: string
  fileName: string
  fileUrl: string
  questionCount: number
  createTime: string
  fileSize?: number
}

/**
 * PDF 生成状态
 */
export type PdfGenerateStatus = 'idle' | 'generating' | 'success' | 'error'
