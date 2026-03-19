/**
 * 题目相关接口
 */

import request from './request'
import type { 
  GenerateQuestionRequest, 
  GenerateQuestionResponse,
  Question,
  SubmitAnswerRequest,
  SubmitAnswerResponse
} from '../types/question'

/**
 * 生成题目
 */
export const generateQuestions = (data: GenerateQuestionRequest): Promise<GenerateQuestionResponse> => {
  return request.post<GenerateQuestionResponse>('/api/v1/question/generate', data)
}

/**
 * 提交答案
 */
export const submitAnswer = (data: SubmitAnswerRequest): Promise<SubmitAnswerResponse> => {
  return request.post<SubmitAnswerResponse>('/api/v1/question/answer', data)
}

/**
 * 获取题目详情
 */
export const getQuestionDetail = (questionId: number): Promise<Question> => {
  return request.get<Question>(`/api/v1/question/${questionId}`)
}

/**
 * 获取题目列表
 */
export const getQuestionList = (params: { page: number; pageSize: number }): Promise<Question[]> => {
  return request.get<Question[]>('/api/v1/question/list', params)
}
