<template>
  <!-- 家长首页模式 -->
  <view v-if="pageMode === 'home'" class="parent-home-page">
    <!-- 顶部孩子切换器 -->
    <ChildSwitcher
      :child-info="homeData?.childInfo || null"
      @manage-children="goToChildrenManage"
      @open-settings="goToSettings"
    />
    
    <!-- 无孩子提示 -->
    <view v-if="!homeData?.hasChild" class="no-child-tip">
      <view class="tip-content">
        <text class="tip-icon">👶</text>
        <text class="tip-title">还没有添加孩子</text>
        <text class="tip-desc">添加孩子后即可开始学习之旅</text>
        <button class="add-child-btn" @click="goToAddChild">添加孩子</button>
      </view>
    </view>
    
    <!-- 有孩子时显示首页内容 -->
    <view v-else class="home-content">
      <!-- 今日概览卡片 -->
      <TodayCard
        :stats="homeData?.todayStats || defaultTodayStats"
        @enter-child-mode="enterChildMode"
      />
      
      <!-- 本周数据卡片 -->
      <WeekCard
        :stats="homeData?.weekStats || defaultWeekStats"
        @view-report="goToWeekReport"
      />
      
      <!-- 快捷入口 -->
      <view class="quick-actions">
        <view class="action-item" @click="startPractice">
          <view class="action-icon practice">📝</view>
          <text class="action-text">开始练习</text>
        </view>
        <view class="action-item" @click="goToWrongQuestions">
          <view class="action-icon wrong">
            <text class="wrong-count" v-if="homeData?.wrongCount">{{ homeData.wrongCount > 99 ? '99+' : homeData.wrongCount }}</text>
            <text v-else>❌</text>
          </view>
          <text class="action-text">错题本</text>
        </view>
        <view class="action-item" @click="goToPdfGenerate">
          <view class="action-icon pdf">📄</view>
          <text class="action-text">生成试卷</text>
        </view>
        <view class="action-item" @click="goToPaperInput">
          <view class="action-icon paper">✏️</view>
          <text class="action-text">纸质录入</text>
        </view>
      </view>
    </view>
  </view>
  
  <!-- 引导流程模式 -->
  <view v-else class="onboarding-page">
    <!-- 步骤1: 欢迎页面 -->
    <view v-if="currentStep === 'welcome'" class="step-container welcome-step">
      <view class="welcome-content">
        <image class="logo" src="/static/images/logo.png" mode="aspectFit" />
        <text class="title">欢迎来到口算星球</text>
        <text class="subtitle">让孩子爱上数学，快乐成长</text>
        <view class="features">
          <view class="feature-item">
            <text class="feature-icon">🎯</text>
            <text class="feature-text">智能出题，因材施教</text>
          </view>
          <view class="feature-item">
            <text class="feature-icon">🏆</text>
            <text class="feature-text">成就系统，激励学习</text>
          </view>
          <view class="feature-item">
            <text class="feature-icon">📊</text>
            <text class="feature-text">学习报告，掌握进度</text>
          </view>
        </view>
      </view>
      <button class="primary-btn" @click="goToNameStep">开始使用</button>
    </view>

    <!-- 步骤2: 输入孩子姓名 -->
    <view v-else-if="currentStep === 'name'" class="step-container name-step">
      <view class="step-header">
        <text class="step-title">请输入孩子的姓名</text>
        <text class="step-desc">姓名将用于个性化学习体验</text>
      </view>
      <view class="input-wrapper">
        <input
          v-model="childName"
          class="name-input"
          :class="{ 'input-error': nameError }"
          type="text"
          placeholder="请输入姓名（最多8个字符）"
          maxlength="8"
          @input="validateName"
        />
        <text v-if="nameError" class="error-text">{{ nameError }}</text>
      </view>
      <view class="btn-group">
        <button class="secondary-btn" @click="goToWelcome">上一步</button>
        <button class="primary-btn" :disabled="!isNameValid" @click="goToGradeStep">下一步</button>
      </view>
    </view>

    <!-- 步骤3: 选择年级 -->
    <view v-else-if="currentStep === 'grade'" class="step-container grade-step">
      <view class="step-header">
        <text class="step-title">选择孩子的年级</text>
        <text class="step-desc">我们将根据年级推荐合适的题目难度</text>
      </view>
      <view class="grade-list">
        <view
          v-for="grade in gradeOptions"
          :key="grade.value"
          class="grade-item"
          :class="{ 'grade-selected': selectedGrade === grade.value }"
          @click="selectGrade(grade.value)"
        >
          <text class="grade-icon">{{ grade.icon }}</text>
          <text class="grade-name">{{ grade.label }}</text>
        </view>
      </view>
      <view class="btn-group">
        <button class="secondary-btn" @click="goToNameStep">上一步</button>
        <button class="primary-btn" :disabled="!selectedGrade" @click="goToTestStep">下一步</button>
      </view>
    </view>

    <!-- 步骤4: 摸底测试 -->
    <view v-else-if="currentStep === 'test'" class="step-container test-step">
      <view class="step-header">
        <text class="step-title">摸底测试</text>
        <text class="step-desc">完成3道题目，帮助我们了解孩子的水平</text>
      </view>
      <view class="test-progress">
        <view class="progress-bar">
          <view class="progress-fill" :style="{ width: `${(currentTestIndex + 1) / 3 * 100}%` }"></view>
        </view>
        <text class="progress-text">{{ currentTestIndex + 1 }} / 3</text>
      </view>
      <view v-if="testQuestions.length > 0" class="question-card">
        <text class="question-text">{{ testQuestions[currentTestIndex]?.content }}</text>
        <view class="answer-input-wrapper">
          <input
            v-model="currentAnswer"
            class="answer-input"
            type="number"
            placeholder="请输入答案"
            @confirm="submitTestAnswer"
          />
        </view>
        <view v-if="answerFeedback" class="feedback" :class="answerFeedback.correct ? 'correct' : 'wrong'">
          <text class="feedback-icon">{{ answerFeedback.correct ? '✓' : '✗' }}</text>
          <text class="feedback-text">{{ answerFeedback.correct ? '回答正确！' : `正确答案是 ${answerFeedback.correctAnswer}` }}</text>
        </view>
      </view>
      <view class="btn-group">
        <button class="text-btn" @click="skipTest">跳过测试</button>
        <button class="primary-btn" :disabled="!currentAnswer" @click="submitTestAnswer">
          {{ currentTestIndex < 2 ? '下一题' : '完成测试' }}
        </button>
      </view>
    </view>

    <!-- 步骤5: 完成 -->
    <view v-else-if="currentStep === 'complete'" class="step-container complete-step">
      <view class="complete-content">
        <text class="complete-icon">🎉</text>
        <text class="complete-title">设置完成！</text>
        <text class="complete-desc">{{ childName }}的学习之旅即将开始</text>
        <view v-if="recommendedDifficulty" class="difficulty-card">
          <text class="difficulty-label">推荐难度</text>
          <text class="difficulty-value">{{ getDifficultyLabel(recommendedDifficulty) }}</text>
        </view>
        <view class="test-result" v-if="testResults.length > 0">
          <text class="result-label">测试结果</text>
          <text class="result-value">答对 {{ correctCount }} / 3 题</text>
        </view>
      </view>
      <button class="primary-btn" :loading="isCreating" @click="createChildAndEnter">进入首页</button>
    </view>

    <!-- 加载中 -->
    <view v-if="isLoading" class="loading-overlay">
      <view class="loading-spinner"></view>
      <text class="loading-text">加载中...</text>
    </view>
  </view>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useUserStore } from '@/store/user'
import { useChildStore } from '@/store/child'
import * as childApi from '@/api/child'
import * as questionApi from '@/api/question'
import { getParentHomeData, type ParentHomeResponse, type TodayStats, type WeekStats } from '@/api/home'
import TodayCard from '@/components/home/TodayCard.vue'
import WeekCard from '@/components/home/WeekCard.vue'
import ChildSwitcher from '@/components/child/ChildSwitcher.vue'

// 页面模式类型
type PageMode = 'home' | 'onboarding'

// 步骤类型
type Step = 'welcome' | 'name' | 'grade' | 'test' | 'complete'

// 页面模式状态
const pageMode = ref<PageMode>('onboarding')

// 家长首页数据
const homeData = ref<ParentHomeResponse | null>(null)

// 默认统计数据
const defaultTodayStats: TodayStats = {
  completed: 0,
  target: 10,
  accuracy: 0,
  streakDays: 0
}

const defaultWeekStats: WeekStats = {
  totalQuestions: 0,
  avgAccuracy: 0,
  practiceDays: 0
}

// 引导流程状态
const currentStep = ref<Step>('welcome')
const childName = ref('')
const nameError = ref('')
const selectedGrade = ref<number | null>(null)
const testQuestions = ref<any[]>([])
const currentTestIndex = ref(0)
const currentAnswer = ref('')
const answerFeedback = ref<{ correct: boolean; correctAnswer: string } | null>(null)
const testResults = ref<boolean[]>([])
const recommendedDifficulty = ref('')
const isLoading = ref(false)
const isCreating = ref(false)

// Store
const userStore = useUserStore()
const childStore = useChildStore()

// 年级选项
const gradeOptions = [
  { value: 1, label: '一年级', icon: '1️⃣' },
  { value: 2, label: '二年级', icon: '2️⃣' },
  { value: 3, label: '三年级', icon: '3️⃣' },
  { value: 4, label: '四年级', icon: '4️⃣' },
  { value: 5, label: '五年级', icon: '5️⃣' }
]

// 计算属性
const isNameValid = computed(() => {
  return childName.value.length > 0 && childName.value.length <= 8 && !nameError.value
})

const correctCount = computed(() => {
  return testResults.value.filter(r => r).length
})

// 生命周期
onMounted(async () => {
  // 检查是否已登录且有孩子档案
  await checkUserStatus()
})

// 检查用户状态
async function checkUserStatus() {
  try {
    isLoading.value = true
    // 从本地存储恢复状态
    userStore.restoreFromStorage()
    
    // 如果已登录，检查是否有孩子档案
    if (userStore.isLoggedIn) {
      try {
        await childStore.fetchChildren()
        if (childStore.children.length > 0) {
          // 已有孩子档案，显示家长首页
          pageMode.value = 'home'
          await loadHomeData()
          return
        }
      } catch (error) {
        console.log('获取孩子列表失败，继续引导流程')
      }
    }
    // 没有孩子档案，显示引导流程
    pageMode.value = 'onboarding'
  } catch (error) {
    console.error('检查用户状态失败:', error)
    pageMode.value = 'onboarding'
  } finally {
    isLoading.value = false
  }
}

// 加载家长首页数据
async function loadHomeData() {
  try {
    isLoading.value = true
    const currentChildId = childStore.currentChild?.id
    homeData.value = await getParentHomeData(currentChildId)
  } catch (error) {
    console.error('加载首页数据失败:', error)
    // 使用默认数据
    homeData.value = {
      hasChild: childStore.children.length > 0,
      childInfo: childStore.currentChild ? {
        id: childStore.currentChild.id,
        name: childStore.currentChild.name,
        grade: childStore.currentChild.grade || 1,
        avatarId: 1,
        level: 1,
        exp: 0,
        expToNextLevel: 100,
        themeColor: '#4A90E2'
      } : null,
      todayStats: defaultTodayStats,
      weekStats: defaultWeekStats,
      wrongCount: 0
    }
  } finally {
    isLoading.value = false
  }
}

// ========== 家长首页方法 ==========

// 进入孩子模式
function enterChildMode() {
  uni.navigateTo({ url: '/pages/child/index' })
}

// 开始练习
function startPractice() {
  uni.navigateTo({ url: '/pages/answer/index' })
}

// 跳转到错题本
function goToWrongQuestions() {
  uni.showToast({ title: '错题本功能开发中', icon: 'none' })
}

// 跳转到PDF生成
function goToPdfGenerate() {
  uni.navigateTo({ url: '/pages/pdf/index' })
}

// 跳转到纸质录入
function goToPaperInput() {
  uni.navigateTo({ url: '/pages/paper/index' })
}

// 跳转到周报
function goToWeekReport() {
  uni.showToast({ title: '周报功能开发中', icon: 'none' })
}

// 跳转到孩子管理
function goToChildrenManage() {
  uni.navigateTo({ url: '/pages/children/index' })
}

// 跳转到设置
function goToSettings() {
  uni.switchTab({ url: '/pages/settings/index' })
}

// 添加孩子
function goToAddChild() {
  pageMode.value = 'onboarding'
  currentStep.value = 'name'
}

// ========== 引导流程方法 ==========

// 姓名校验
function validateName() {
  const name = childName.value
  // 校验：仅中英文数字，最多8字符
  const validPattern = /^[\u4e00-\u9fa5a-zA-Z0-9]*$/
  
  if (!name) {
    nameError.value = ''
    return
  }
  
  if (!validPattern.test(name)) {
    nameError.value = '姓名只能包含中英文和数字'
    return
  }
  
  if (name.length > 8) {
    nameError.value = '姓名最多8个字符'
    return
  }
  
  nameError.value = ''
}

// 步骤导航
function goToWelcome() {
  currentStep.value = 'welcome'
}

function goToNameStep() {
  currentStep.value = 'name'
}

function goToGradeStep() {
  if (!isNameValid.value) return
  currentStep.value = 'grade'
}

function selectGrade(grade: number) {
  selectedGrade.value = grade
}

async function goToTestStep() {
  if (!selectedGrade.value) return
  
  try {
    isLoading.value = true
    // 生成摸底测试题目
    const response = await questionApi.generateQuestions({
      difficulty: `grade${selectedGrade.value}`,
      questionsPerSheet: 3,
      practiceMode: 'online'
    })
    
    if (response && response.questions) {
      testQuestions.value = response.questions.map((q, index) => ({
        id: index + 1,
        content: `${q.num1} ${q.operator} ${q.num2} = ?`,
        answer: String(q.answer)
      }))
    }
    
    // 如果没有获取到题目，使用模拟题目
    if (testQuestions.value.length === 0) {
      testQuestions.value = generateMockQuestions(selectedGrade.value)
    }
    
    currentStep.value = 'test'
  } catch (error) {
    console.error('获取测试题目失败:', error)
    // 使用模拟题目
    testQuestions.value = generateMockQuestions(selectedGrade.value)
    currentStep.value = 'test'
  } finally {
    isLoading.value = false
  }
}

// 生成模拟题目（后端不可用时使用）
function generateMockQuestions(grade: number): any[] {
  const questions = []
  const maxNum = grade <= 2 ? 20 : grade <= 3 ? 100 : 1000
  
  for (let i = 0; i < 3; i++) {
    const a = Math.floor(Math.random() * maxNum) + 1
    const b = Math.floor(Math.random() * Math.min(a, maxNum / 2)) + 1
    const isAdd = Math.random() > 0.5
    
    questions.push({
      id: i + 1,
      content: isAdd ? `${a} + ${b} = ?` : `${a} - ${b} = ?`,
      answer: isAdd ? String(a + b) : String(a - b)
    })
  }
  
  return questions
}

// 提交测试答案
function submitTestAnswer() {
  if (!currentAnswer.value) return
  
  const question = testQuestions.value[currentTestIndex.value]
  const isCorrect = currentAnswer.value === question.answer
  
  // 显示反馈
  answerFeedback.value = {
    correct: isCorrect,
    correctAnswer: question.answer
  }
  
  // 记录结果
  testResults.value.push(isCorrect)
  
  // 延迟后进入下一题或完成
  setTimeout(() => {
    answerFeedback.value = null
    currentAnswer.value = ''
    
    if (currentTestIndex.value < 2) {
      currentTestIndex.value++
    } else {
      // 计算推荐难度
      calculateRecommendedDifficulty()
      currentStep.value = 'complete'
    }
  }, 1500)
}

// 跳过测试
function skipTest() {
  // 使用默认难度
  recommendedDifficulty.value = `grade${selectedGrade.value}`
  currentStep.value = 'complete'
}

// 计算推荐难度
function calculateRecommendedDifficulty() {
  const correct = correctCount.value
  const grade = selectedGrade.value || 1
  
  if (correct === 3) {
    // 全对，推荐更高难度
    recommendedDifficulty.value = `grade${Math.min(grade + 1, 5)}`
  } else if (correct >= 2) {
    // 答对2题，使用当前年级难度
    recommendedDifficulty.value = `grade${grade}`
  } else {
    // 答对0-1题，推荐更低难度
    recommendedDifficulty.value = `grade${Math.max(grade - 1, 1)}`
  }
}

// 获取难度标签
function getDifficultyLabel(difficulty: string): string {
  const gradeNum = parseInt(difficulty.replace('grade', ''))
  return `${gradeNum}年级难度`
}

// 创建孩子档案并进入首页
async function createChildAndEnter() {
  try {
    isCreating.value = true
    
    // 调用创建孩子接口
    const child = await childApi.createChild({
      name: childName.value,
      grade: selectedGrade.value || 1
    })
    
    if (child) {
      // 设置当前孩子
      childStore.setCurrentChildLocal(child)
      
      // 切换到家长首页模式
      uni.showToast({
        title: '创建成功',
        icon: 'success'
      })
      
      // 加载首页数据并切换模式
      setTimeout(async () => {
        await loadHomeData()
        pageMode.value = 'home'
      }, 1500)
      
      setTimeout(() => {
        uni.switchTab({ url: '/pages/index/index' })
      }, 1500)
    }
  } catch (error: any) {
    console.error('创建孩子档案失败:', error)
    uni.showToast({
      title: error.message || '创建失败，请重试',
      icon: 'none'
    })
  } finally {
    isCreating.value = false
  }
}
</script>

<style lang="scss" scoped>
@import '@/uni.scss';

.onboarding-page {
  min-height: 100vh;
  background: linear-gradient(180deg, #E8F4FD 0%, #FFFFFF 100%);
  padding: $spacing-lg;
  box-sizing: border-box;
}

.step-container {
  display: flex;
  flex-direction: column;
  min-height: calc(100vh - #{$spacing-lg * 2});
}

.step-header {
  text-align: center;
  margin-bottom: $spacing-xl;
  
  .step-title {
    display: block;
    font-size: $font-size-xl;
    font-weight: $font-weight-bold;
    color: $text-color-primary;
    margin-bottom: $spacing-sm;
  }
  
  .step-desc {
    display: block;
    font-size: $font-size-base;
    color: $text-color-secondary;
  }
}

/* 欢迎页 */
.welcome-step {
  justify-content: center;
  align-items: center;
  
  .welcome-content {
    flex: 1;
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    
    .logo {
      width: 200rpx;
      height: 200rpx;
      margin-bottom: $spacing-lg;
    }
    
    .title {
      font-size: $font-size-xxl;
      font-weight: $font-weight-bold;
      color: $primary-color;
      margin-bottom: $spacing-sm;
    }
    
    .subtitle {
      font-size: $font-size-md;
      color: $text-color-secondary;
      margin-bottom: $spacing-xl;
    }
    
    .features {
      width: 100%;
      
      .feature-item {
        display: flex;
        align-items: center;
        padding: $spacing-md;
        background: #FFFFFF;
        border-radius: $border-radius-lg;
        margin-bottom: $spacing-sm;
        box-shadow: $shadow-sm;
        
        .feature-icon {
          font-size: $font-size-xl;
          margin-right: $spacing-md;
        }
        
        .feature-text {
          font-size: $font-size-base;
          color: $text-color-primary;
        }
      }
    }
  }
}

/* 姓名输入 */
.name-step {
  .input-wrapper {
    flex: 1;
    display: flex;
    flex-direction: column;
    justify-content: center;
    
    .name-input {
      width: 100%;
      height: 100rpx;
      padding: 0 $spacing-md;
      font-size: $font-size-lg;
      border: $border-width-base solid $border-color-base;
      border-radius: $border-radius-lg;
      background: #FFFFFF;
      box-sizing: border-box;
      
      &.input-error {
        border-color: $error-color;
      }
    }
    
    .error-text {
      display: block;
      margin-top: $spacing-sm;
      font-size: $font-size-sm;
      color: $error-color;
    }
  }
}

/* 年级选择 */
.grade-step {
  .grade-list {
    flex: 1;
    display: flex;
    flex-direction: column;
    gap: $spacing-md;
    
    .grade-item {
      display: flex;
      align-items: center;
      padding: $spacing-lg;
      background: #FFFFFF;
      border: $border-width-base solid $border-color-base;
      border-radius: $border-radius-lg;
      transition: all $animation-duration-fast;
      
      &.grade-selected {
        border-color: $primary-color;
        background: rgba($primary-color, 0.05);
      }
      
      .grade-icon {
        font-size: $font-size-xxl;
        margin-right: $spacing-md;
      }
      
      .grade-name {
        font-size: $font-size-lg;
        color: $text-color-primary;
      }
    }
  }
}

/* 摸底测试 */
.test-step {
  .test-progress {
    display: flex;
    align-items: center;
    margin-bottom: $spacing-lg;
    
    .progress-bar {
      flex: 1;
      height: 12rpx;
      background: $border-color-lighter;
      border-radius: 6rpx;
      overflow: hidden;
      
      .progress-fill {
        height: 100%;
        background: $primary-color;
        border-radius: 6rpx;
        transition: width $animation-duration-base;
      }
    }
    
    .progress-text {
      margin-left: $spacing-md;
      font-size: $font-size-sm;
      color: $text-color-secondary;
    }
  }
  
  .question-card {
    flex: 1;
    display: flex;
    flex-direction: column;
    justify-content: center;
    align-items: center;
    padding: $spacing-xl;
    background: #FFFFFF;
    border-radius: $border-radius-xl;
    box-shadow: $shadow-base;
    
    .question-text {
      font-size: 60rpx;
      font-weight: $font-weight-bold;
      color: $text-color-primary;
      margin-bottom: $spacing-xl;
    }
    
    .answer-input-wrapper {
      width: 100%;
      
      .answer-input {
        width: 100%;
        height: 100rpx;
        text-align: center;
        font-size: $font-size-xl;
        border: $border-width-base solid $border-color-base;
        border-radius: $border-radius-lg;
        background: $bg-color;
      }
    }
    
    .feedback {
      display: flex;
      align-items: center;
      margin-top: $spacing-lg;
      padding: $spacing-md $spacing-lg;
      border-radius: $border-radius-lg;
      
      &.correct {
        background: rgba($success-color, 0.1);
        color: $success-color;
      }
      
      &.wrong {
        background: rgba($error-color, 0.1);
        color: $error-color;
      }
      
      .feedback-icon {
        font-size: $font-size-xl;
        margin-right: $spacing-sm;
      }
      
      .feedback-text {
        font-size: $font-size-base;
      }
    }
  }
}

/* 完成页 */
.complete-step {
  justify-content: center;
  align-items: center;
  
  .complete-content {
    flex: 1;
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    
    .complete-icon {
      font-size: 120rpx;
      margin-bottom: $spacing-lg;
    }
    
    .complete-title {
      font-size: $font-size-xxl;
      font-weight: $font-weight-bold;
      color: $text-color-primary;
      margin-bottom: $spacing-sm;
    }
    
    .complete-desc {
      font-size: $font-size-md;
      color: $text-color-secondary;
      margin-bottom: $spacing-xl;
    }
    
    .difficulty-card,
    .test-result {
      width: 100%;
      padding: $spacing-lg;
      background: #FFFFFF;
      border-radius: $border-radius-lg;
      box-shadow: $shadow-sm;
      margin-bottom: $spacing-md;
      text-align: center;
      
      .difficulty-label,
      .result-label {
        display: block;
        font-size: $font-size-sm;
        color: $text-color-secondary;
        margin-bottom: $spacing-xs;
      }
      
      .difficulty-value,
      .result-value {
        display: block;
        font-size: $font-size-lg;
        font-weight: $font-weight-bold;
        color: $primary-color;
      }
    }
  }
}

/* 按钮样式 */
.btn-group {
  display: flex;
  gap: $spacing-md;
  margin-top: $spacing-lg;
}

.primary-btn {
  flex: 1;
  height: 96rpx;
  line-height: 96rpx;
  background: $primary-color;
  color: #FFFFFF;
  font-size: $font-size-md;
  font-weight: $font-weight-medium;
  border-radius: $border-radius-xl;
  border: none;
  
  &:disabled {
    opacity: $opacity-disabled;
  }
  
  &[loading] {
    opacity: $opacity-loading;
  }
}

.secondary-btn {
  flex: 1;
  height: 96rpx;
  line-height: 96rpx;
  background: #FFFFFF;
  color: $text-color-primary;
  font-size: $font-size-md;
  border: $border-width-base solid $border-color-base;
  border-radius: $border-radius-xl;
}

.text-btn {
  flex: 1;
  height: 96rpx;
  line-height: 96rpx;
  background: transparent;
  color: $text-color-secondary;
  font-size: $font-size-base;
  border: none;
}

/* 加载遮罩 */
.loading-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: $bg-color-overlay;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  z-index: $z-index-modal;
  
  .loading-spinner {
    width: 60rpx;
    height: 60rpx;
    border: 4rpx solid #FFFFFF;
    border-top-color: transparent;
    border-radius: 50%;
    animation: spin 1s linear infinite;
  }
  
  .loading-text {
    margin-top: $spacing-md;
    color: #FFFFFF;
    font-size: $font-size-base;
  }
}

/* ========== 家长首页样式 ========== */
.parent-home-page {
  min-height: 100vh;
  background: linear-gradient(180deg, #E8F4FD 0%, #F5F5F5 30%);
  padding: $spacing-lg;
  padding-bottom: calc(#{$spacing-lg} + 100rpx);
  box-sizing: border-box;
  
  > * {
    margin-bottom: $spacing-md;
  }
}

.no-child-tip {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 400rpx;
  
  .tip-content {
    display: flex;
    flex-direction: column;
    align-items: center;
    padding: $spacing-xl;
    background: #FFFFFF;
    border-radius: $border-radius-lg;
    box-shadow: $shadow-sm;
    
    .tip-icon {
      font-size: 80rpx;
      margin-bottom: $spacing-md;
    }
    
    .tip-title {
      font-size: $font-size-lg;
      font-weight: $font-weight-bold;
      color: $text-color-primary;
      margin-bottom: $spacing-sm;
    }
    
    .tip-desc {
      font-size: $font-size-base;
      color: $text-color-secondary;
      margin-bottom: $spacing-lg;
    }
    
    .add-child-btn {
      width: 300rpx;
      height: 80rpx;
      line-height: 80rpx;
      background: $primary-color;
      color: #FFFFFF;
      font-size: $font-size-md;
      border-radius: $border-radius-xl;
      border: none;
    }
  }
}

.home-content {
  > * {
    margin-bottom: $spacing-md;
  }
}

.quick-actions {
  display: flex;
  flex-wrap: wrap;
  gap: $spacing-md;
  padding: $spacing-lg;
  background: #FFFFFF;
  border-radius: $border-radius-lg;
  box-shadow: $shadow-sm;
  
  .action-item {
    flex: 1;
    min-width: calc(50% - #{$spacing-md});
    display: flex;
    flex-direction: column;
    align-items: center;
    padding: $spacing-lg $spacing-md;
    background: $bg-color;
    border-radius: $border-radius-lg;
    transition: all $animation-duration-fast;
    
    &:active {
      transform: scale(0.98);
      background: $border-color-lighter;
    }
    
    .action-icon {
      width: 80rpx;
      height: 80rpx;
      display: flex;
      align-items: center;
      justify-content: center;
      font-size: 48rpx;
      margin-bottom: $spacing-sm;
      border-radius: $border-radius-lg;
      
      &.practice {
        background: rgba($primary-color, 0.1);
      }
      
      &.wrong {
        background: rgba($error-color, 0.1);
        position: relative;
        
        .wrong-count {
          font-size: $font-size-sm;
          font-weight: $font-weight-bold;
          color: $error-color;
        }
      }
      
      &.pdf {
        background: rgba($success-color, 0.1);
      }
      
      &.paper {
        background: rgba($warning-color, 0.1);
      }
    }
    
    .action-text {
      font-size: $font-size-sm;
      color: $text-color-primary;
    }
  }
}

@keyframes spin {
  to {
    transform: rotate(360deg);
  }
}
</style>
