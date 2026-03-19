<template>
  <div class="answer-page">
    <!-- 顶部导航栏 -->
    <div class="nav-bar">
      <div class="nav-back" @click="handleBack">
        <text class="back-icon">←</text>
        <text class="back-text">返回</text>
      </div>
      <div class="nav-title">口算练习</div>
      <div class="nav-right">
        <text class="timer">{{ formatTime(elapsedTime) }}</text>
      </div>
    </div>
    
    <!-- 进度条 -->
    <div class="progress-section">
      <ProgressBar
        :current="currentIndex"
        :total="questions.length"
        :correct-count="correctCount"
        :wrong-count="wrongCount"
      />
    </div>
    
    <!-- 题目卡片 -->
    <div class="question-section">
      <QuestionCard
        v-if="currentQuestion"
        :question="currentQuestion"
        :index="currentIndex"
        :total="questions.length"
        :user-answer="userAnswer"
        :show-result="showResult"
      />
    </div>
    
    <!-- 数字键盘 -->
    <div class="keyboard-section">
      <NumberKeyboard
        v-model="userAnswer"
        :disabled="showResult || isSubmitting"
        @submit="handleSubmit"
      />
    </div>
    
    <!-- 答案反馈弹窗 -->
    <AnswerFeedback
      :visible="showFeedback"
      :is-correct="lastAnswerCorrect"
      :user-answer="lastUserAnswer"
      :correct-answer="lastCorrectAnswer"
      @close="handleFeedbackClose"
      @next="handleNextQuestion"
    />
    
    <!-- 练习完成弹窗 -->
    <div v-if="showComplete" class="complete-modal">
      <div class="complete-overlay" @click="handleCompleteClose"></div>
      <div class="complete-content">
        <div class="complete-icon">🎉</div>
        <div class="complete-title">练习完成！</div>
        <div class="complete-stats">
          <div class="stat-row">
            <span class="stat-label">总题数</span>
            <span class="stat-value">{{ questions.length }}</span>
          </div>
          <div class="stat-row">
            <span class="stat-label">正确</span>
            <span class="stat-value correct">{{ correctCount }}</span>
          </div>
          <div class="stat-row">
            <span class="stat-label">错误</span>
            <span class="stat-value wrong">{{ wrongCount }}</span>
          </div>
          <div class="stat-row">
            <span class="stat-label">正确率</span>
            <span class="stat-value">{{ accuracyPercent }}%</span>
          </div>
          <div class="stat-row">
            <span class="stat-label">用时</span>
            <span class="stat-value">{{ formatTime(elapsedTime) }}</span>
          </div>
        </div>
        <div class="complete-actions">
          <button class="btn-home" @click="handleGoHome">返回首页</button>
          <button class="btn-result" @click="handleViewResult">查看详情</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
/**
 * 答题页
 * 在线练习答题功能
 */
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { QuestionCard, ProgressBar, NumberKeyboard, AnswerFeedback } from '@/components/practice'
import { submitAnswer } from '@/api/question'
import { completePractice } from '@/api/practice'
import type { Question, SubmitAnswerResponse } from '@/types/question'

// 路由参数
const sessionId = ref('')

// 题目列表
const questions = ref<Question[]>([])

// 当前题目索引
const currentIndex = ref(0)

// 用户答案
const userAnswer = ref('')

// 统计数据
const correctCount = ref(0)
const wrongCount = ref(0)

// 状态控制
const showResult = ref(false)
const showFeedback = ref(false)
const showComplete = ref(false)
const isSubmitting = ref(false)

// 上一题答案信息
const lastAnswerCorrect = ref(false)
const lastUserAnswer = ref('')
const lastCorrectAnswer = ref(0)

// 计时器
const elapsedTime = ref(0)
let timerInterval: number | null = null

// 当前题目
const currentQuestion = computed(() => {
  return questions.value[currentIndex.value] || null
})

// 正确率
const accuracyPercent = computed(() => {
  const total = correctCount.value + wrongCount.value
  if (total === 0) return 0
  return Math.round((correctCount.value / total) * 100)
})

// 格式化时间
const formatTime = (seconds: number): string => {
  const mins = Math.floor(seconds / 60)
  const secs = seconds % 60
  return `${mins.toString().padStart(2, '0')}:${secs.toString().padStart(2, '0')}`
}

// 开始计时
const startTimer = () => {
  timerInterval = setInterval(() => {
    elapsedTime.value++
  }, 1000) as unknown as number
}

// 停止计时
const stopTimer = () => {
  if (timerInterval) {
    clearInterval(timerInterval)
    timerInterval = null
  }
}

// 返回上一页
const handleBack = () => {
  if (currentIndex.value > 0 || userAnswer.value) {
    // 有答题进度，提示确认
    uni.showModal({
      title: '提示',
      content: '确定要退出练习吗？当前进度将不会保存。',
      success: (res) => {
        if (res.confirm) {
          uni.navigateBack()
        }
      }
    })
  } else {
    uni.navigateBack()
  }
}

// 提交答案
const handleSubmit = async () => {
  if (!userAnswer.value || isSubmitting.value) return
  
  isSubmitting.value = true
  
  try {
    const response: SubmitAnswerResponse = await submitAnswer({
      sessionId: sessionId.value,
      questionId: currentQuestion.value!.id,
      answer: userAnswer.value
    })
    
    // 更新统计
    if (response.isCorrect) {
      correctCount.value++
    } else {
      wrongCount.value++
    }
    
    // 更新当前题目状态
    if (currentQuestion.value) {
      currentQuestion.value.userAnswer = userAnswer.value
      currentQuestion.value.isCorrect = response.isCorrect
    }
    
    // 保存上一题信息
    lastAnswerCorrect.value = response.isCorrect
    lastUserAnswer.value = userAnswer.value
    lastCorrectAnswer.value = response.correctAnswer
    
    // 显示结果
    showResult.value = true
    showFeedback.value = true
    
  } catch (error) {
    console.error('提交答案失败:', error)
    uni.showToast({
      title: '提交失败，请重试',
      icon: 'none'
    })
  } finally {
    isSubmitting.value = false
  }
}

// 关闭反馈弹窗
const handleFeedbackClose = () => {
  showFeedback.value = false
}

// 下一题
const handleNextQuestion = () => {
  showFeedback.value = false
  showResult.value = false
  userAnswer.value = ''
  
  if (currentIndex.value < questions.value.length - 1) {
    // 还有下一题
    currentIndex.value++
  } else {
    // 练习完成
    handlePracticeComplete()
  }
}

// 练习完成
const handlePracticeComplete = async () => {
  stopTimer()
  
  try {
    await completePractice(sessionId.value)
  } catch (error) {
    console.error('完成练习失败:', error)
  }
  
  showComplete.value = true
}

// 关闭完成弹窗
const handleCompleteClose = () => {
  // 不允许点击遮罩关闭
}

// 返回首页
const handleGoHome = () => {
  uni.switchTab({
    url: '/pages/child/index'
  })
}

// 查看结果详情
const handleViewResult = () => {
  uni.navigateTo({
    url: `/pages/result/index?sessionId=${sessionId.value}`
  })
}

// 初始化
const initPractice = () => {
  // 获取路由参数
  const pages = getCurrentPages()
  const currentPage = pages[pages.length - 1]
  const options = (currentPage as any)?.options || {}
  
  sessionId.value = options.sessionId || ''
  
  // 解析题目数据（从页面参数或缓存获取）
  const questionsData = uni.getStorageSync('practice_questions')
  if (questionsData) {
    questions.value = JSON.parse(questionsData)
    uni.removeStorageSync('practice_questions')
  }
  
  // 如果没有题目数据，返回上一页
  if (questions.value.length === 0) {
    uni.showToast({
      title: '题目加载失败',
      icon: 'none'
    })
    setTimeout(() => {
      uni.navigateBack()
    }, 1500)
    return
  }
  
  // 开始计时
  startTimer()
}

onMounted(() => {
  initPractice()
})

onUnmounted(() => {
  stopTimer()
})
</script>

<style lang="scss" scoped>
.answer-page {
  min-height: 100vh;
  background: linear-gradient(180deg, #667eea 0%, #764ba2 100%);
  display: flex;
  flex-direction: column;
}

/* 导航栏 */
.nav-bar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 24rpx 32rpx;
  padding-top: calc(24rpx + env(safe-area-inset-top));
}

.nav-back {
  display: flex;
  align-items: center;
  gap: 8rpx;
  color: #fff;
  
  .back-icon {
    font-size: 32rpx;
  }
  
  .back-text {
    font-size: 28rpx;
  }
}

.nav-title {
  font-size: 32rpx;
  font-weight: bold;
  color: #fff;
}

.nav-right {
  .timer {
    font-size: 28rpx;
    color: rgba(255, 255, 255, 0.9);
    background: rgba(255, 255, 255, 0.2);
    padding: 8rpx 16rpx;
    border-radius: 20rpx;
  }
}

/* 进度条区域 */
.progress-section {
  padding: 0 32rpx 24rpx;
}

/* 题目区域 */
.question-section {
  flex: 1;
  padding: 0 32rpx;
  display: flex;
  align-items: center;
  justify-content: center;
}

/* 键盘区域 */
.keyboard-section {
  background: #fff;
  border-radius: 32rpx 32rpx 0 0;
  padding-bottom: env(safe-area-inset-bottom);
}

/* 完成弹窗 */
.complete-modal {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  z-index: 1000;
  display: flex;
  align-items: center;
  justify-content: center;
}

.complete-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.6);
}

.complete-content {
  position: relative;
  width: 85%;
  max-width: 600rpx;
  background: #fff;
  border-radius: 32rpx;
  padding: 48rpx;
  text-align: center;
}

.complete-icon {
  font-size: 80rpx;
  margin-bottom: 16rpx;
}

.complete-title {
  font-size: 40rpx;
  font-weight: bold;
  color: #333;
  margin-bottom: 32rpx;
}

.complete-stats {
  background: #f8f9fa;
  border-radius: 16rpx;
  padding: 24rpx;
  margin-bottom: 32rpx;
}

.stat-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12rpx 0;
  
  &:not(:last-child) {
    border-bottom: 1rpx solid #eee;
  }
}

.stat-label {
  font-size: 28rpx;
  color: #666;
}

.stat-value {
  font-size: 32rpx;
  font-weight: bold;
  color: #333;
  
  &.correct {
    color: #4caf50;
  }
  
  &.wrong {
    color: #f44336;
  }
}

.complete-actions {
  display: flex;
  gap: 24rpx;
}

.btn-home,
.btn-result {
  flex: 1;
  height: 88rpx;
  border: none;
  border-radius: 44rpx;
  font-size: 30rpx;
  font-weight: bold;
  display: flex;
  align-items: center;
  justify-content: center;
}

.btn-home {
  background: #f0f0f0;
  color: #666;
}

.btn-result {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
}
</style>
