/**
 * 练习状态管理
 */

import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import type { PracticeSession, PracticeResult } from '../types/practice'
import type { Question } from '../types/question'
import * as practiceApi from '../api/practice'
import * as questionApi from '../api/question'

export const usePracticeStore = defineStore('practice', () => {
  // 状态
  const currentSession = ref<PracticeSession | null>(null)
  const questions = ref<Question[]>([])
  const currentQuestionIndex = ref(0)
  const answers = ref<Record<number, string>>({})

  /**
   * 获取当前问题
   */
  const currentQuestion = computed(() => {
    return questions.value[currentQuestionIndex.value]
  })

  /**
   * 获取进度
   */
  const progress = computed(() => {
    if (questions.value.length === 0) return 0
    return ((currentQuestionIndex.value + 1) / questions.value.length) * 100
  })

  /**
   * 生成题目
   */
  async function generateQuestions(data: any) {
    const response = await questionApi.generateQuestions(data)
    currentSession.value = response.session
    questions.value = response.questions
    currentQuestionIndex.value = 0
    answers.value = {}
  }

  /**
   * 提交答案
   */
  async function submitAnswer(questionId: number, answer: string) {
    const response = await questionApi.submitAnswer({
      sessionId: currentSession.value?.sessionId || '',
      questionId,
      answer
    })
    
    answers.value[questionId] = answer
    
    // 更新当前会话状态
    if (currentSession.value) {
      currentSession.value.correctCount = response.correctCount
      currentSession.value.wrongCount = response.wrongCount
    }
    
    return response
  }

  /**
   * 下一题
   */
  function nextQuestion() {
    if (currentQuestionIndex.value < questions.value.length - 1) {
      currentQuestionIndex.value++
    }
  }

  /**
   * 上一题
   */
  function previousQuestion() {
    if (currentQuestionIndex.value > 0) {
      currentQuestionIndex.value--
    }
  }

  /**
   * 跳转到指定题目
   */
  function goToQuestion(index: number) {
    if (index >= 0 && index < questions.value.length) {
      currentQuestionIndex.value = index
    }
  }

  /**
   * 结束练习
   */
  async function endPractice() {
    if (currentSession.value?.sessionId) {
      await practiceApi.endPractice(currentSession.value.sessionId)
    }
    currentSession.value = null
    questions.value = []
    currentQuestionIndex.value = 0
    answers.value = {}
  }

  /**
   * 获取练习结果
   */
  async function getPracticeResult(sessionId: string) {
    const result = await practiceApi.getPracticeResult(sessionId)
    return result
  }

  /**
   * 获取练习历史
   */
  async function getPracticeHistory(childId: number, page: number = 1, pageSize: number = 10) {
    const history = await practiceApi.getPracticeHistory({ childId, page, pageSize })
    return history
  }

  return {
    currentSession,
    questions,
    currentQuestionIndex,
    answers,
    currentQuestion,
    progress,
    generateQuestions,
    submitAnswer,
    nextQuestion,
    previousQuestion,
    goToQuestion,
    endPractice,
    getPracticeResult,
    getPracticeHistory
  }
})
