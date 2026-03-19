/**
 * PDF 相关接口
 */

import request from './request'
import type { GenerateQuestionRequest } from '../types/question'

/**
 * 生成 PDF
 */
export const generatePdf = (data: GenerateQuestionRequest): Promise<any> => {
  return request.post<any>('/api/pdf/generate', data)
}

/**
 * 下载 PDF
 */
export const downloadPdf = (fileId: string): Promise<any> => {
  return request.get<any>(`/api/pdf/download/${fileId}`)
}

/**
 * 获取 PDF 列表
 */
export const getPdfList = (childId: number): Promise<any[]> => {
  return request.get<any[]>(`/api/pdf/list/${childId}`)
}

/**
 * 删除 PDF
 */
export const deletePdf = (fileId: string): Promise<void> => {
  return request.delete<void>(`/api/pdf/${fileId}`)
}

/**
 * 预览 PDF
 */
export const previewPdf = (fileId: string): Promise<any> => {
  return request.get<any>(`/api/pdf/preview/${fileId}`)
}
