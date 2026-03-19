<script setup lang="ts">
/**
 * 练习结算页
 * 展示本次练习的统计数据、动画效果、升级特效和勋章解锁
 */
import { ref, computed, onMounted } from 'vue'
import { ResultAnimation, LevelUpEffect, AchievementUnlock } from '@/components/result'
import { getPracticeResult } from '@/api/practice'
import type { PracticeResult } from '@/types/practice'

// 页面状态
const loading = ref(true)
const error = ref('')
const sessionId = ref('')

// 练习结果数据
const practiceResult = ref<PracticeResult | null>(null)

// 动画控制
const showAnimation = ref(false)
const animationComplete = ref(false)
const showLevelUp = ref(false)
const showAchievement = ref(false)

// 升级信息（从接口扩展字段获取，当前版本暂不显示升级特效）
const levelUpInfo = ref({
  oldLevel: 0,
  newLevel: 0,
  levelTitle: ''
})

// 新解锁的勋章
const unlockedAchievement = ref<{
  code: string
  name: string
  icon: string
  description: string
} | null>(null)

// 计算属性
const totalQuestions = computed(() => practiceResult.value?.totalCount || 0)
const correctCount = computed(() => practiceResult.value?.correctCount || 0)
const wrongCount = computed(() => practiceResult.value?.wrongCount || 0)
const accuracy = computed(() => practiceResult.value?.accuracy || 0)
const duration = computed(() => practiceResult.value?.duration || 0)
const hasWrongQuestions = computed(() => wrongCount.value > 0)
const isPerfect = computed(() => accuracy.value === 100 && totalQuestions.value > 0)

// 模拟获得的经验值（实际应从接口获取）
const expGained = computed(() => {
  const baseExp = correctCount.value * 10
  const bonusExp = isPerfect.value ? 50 : 0
  return baseExp + bonusExp
})

// 连续打卡天数（实际应从接口获取）
const streakDays = ref(1)

// 获取练习结果
const fetchPracticeResult = async () => {
  try {
    loading.value = true
    error.value = ''
    
    // 从URL获取sessionId
    const pages = getCurrentPages()
    const currentPage = pages[pages.length - 1]
    const options = (currentPage as any)?.options || {}
    sessionId.value = options.sessionId || ''
    
    if (!sessionId.value) {
      error.value = '缺少练习会话ID'
      return
    }
    
    // 调用接口获取练习结果
    const result = await getPracticeResult(sessionId.value)
    practiceResult.value = result
    
    // 开始播放动画
    setTimeout(() => {
      showAnimation.value = true
    }, 300)
    
    // 检查是否升级（实际应从接口返回）
    checkLevelUp()
    
    // 检查是否有新勋章（实际应从接口返回）
    checkAchievements()
    
  } catch (err: any) {
    console.error('获取练习结果失败:', err)
    error.value = err.message || '获取练习结果失败'
  } finally {
    loading.value = false
  }
}

// 检查是否升级（基于接口返回的扩展字段）
const checkLevelUp = () => {
  // 当接口返回 levelUp 字段时使用，当前版本接口暂未返回该字段
  // 预留接口对接逻辑：
  // const result = practiceResult.value as any
  // if (result?.levelUp) {
  //   levelUpInfo.value = {
  //     oldLevel: result.levelUp.oldLevel,
  //     newLevel: result.levelUp.newLevel,
  //     levelTitle: result.levelUp.levelTitle
  //   }
  // }
  
  // 当前版本：不显示升级特效，等待后端接口扩展
  levelUpInfo.value = {
    oldLevel: 0,
    newLevel: 0,
    levelTitle: ''
  }
}

// 检查是否有新勋章（基于接口返回的扩展字段）
const checkAchievements = () => {
  // 当接口返回 unlockedAchievements 字段时使用，当前版本接口暂未返回该字段
  // 预留接口对接逻辑：
  // const result = practiceResult.value as any
  // if (result?.unlockedAchievements?.length > 0) {
  //   const achievement = result.unlockedAchievements[0]
  //   unlockedAchievement.value = {
  //     code: achievement.code,
  //     name: achievement.name,
  //     icon: achievement.icon,
  //     description: achievement.description
  //   }
  // }
  
  // 当前版本：仅在100%正确率时显示完美通关勋章（前端本地判断）
  if (isPerfect.value) {
    unlockedAchievement.value = {
      code: 'perfect_score',
      name: '完美通关',
      icon: '🏆',
      description: '在一次练习中答对所有题目'
    }
  } else {
    unlockedAchievement.value = null
  }
}

// 动画完成回调
const handleAnimationComplete = () => {
  animationComplete.value = true
  
  // 如果有升级，显示升级特效
  if (levelUpInfo.value.newLevel > levelUpInfo.value.oldLevel) {
    setTimeout(() => {
      showLevelUp.value = true
    }, 500)
  }
}

// 关闭升级弹窗
const handleLevelUpClose = () => {
  showLevelUp.value = false
  
  // 如果有新勋章，显示勋章解锁
  if (unlockedAchievement.value) {
    setTimeout(() => {
      showAchievement.value = true
    }, 300)
  }
}

// 关闭勋章弹窗
const handleAchievementClose = () => {
  showAchievement.value = false
}

// 再来一轮
const handlePlayAgain = () => {
  uni.navigateTo({
    url: '/pages/practice-settings/index'
  })
}

// 查看错题
const handleViewWrong = () => {
  uni.navigateTo({
    url: `/pages/wrong-questions/index?sessionId=${sessionId.value}`
  })
}

// 分享成绩
const handleShare = () => {
  // 调用微信分享
  uni.showShareMenu({
    withShareTicket: true,
    menus: ['shareAppMessage', 'shareTimeline']
  })
}

// 返回首页
const handleGoHome = () => {
  uni.switchTab({
    url: '/pages/home/index'
  })
}

onMounted(() => {
  fetchPracticeResult()
})

// 分享配置
onShareAppMessage(() => {
  return {
    title: `我在口算练习中答对了${correctCount.value}/${totalQuestions.value}题，正确率${accuracy.value}%！`,
    path: '/pages/home/index'
  }
})
</script>

<template>
  <view class="result-page">
    <!-- 导航栏 -->
    <view class="nav-bar">
      <view class="nav-title">练习完成</view>
    </view>
    
    <!-- 加载状态 -->
    <view v-if="loading" class="loading-container">
      <view class="loading-spinner"></view>
      <text class="loading-text">正在加载结果...</text>
    </view>
    
    <!-- 错误状态 -->
    <view v-else-if="error" class="error-container">
      <text class="error-icon">😢</text>
      <text class="error-text">{{ error }}</text>
      <button class="btn-retry" @click="fetchPracticeResult">重试</button>
    </view>
    
    <!-- 结果内容 -->
    <view v-else class="result-content">
      <!-- 结算动画 -->
      <ResultAnimation
        :visible="showAnimation"
        :total-questions="totalQuestions"
        :correct-count="correctCount"
        :wrong-count="wrongCount"
        :accuracy="accuracy"
        :exp-gained="expGained"
        :time-spent="duration"
        :streak-days="streakDays"
        @animation-complete="handleAnimationComplete"
      />
      
      <!-- 操作按钮 -->
      <view class="action-buttons" :class="{ show: animationComplete }">
        <button class="btn-primary" @click="handlePlayAgain">
          <text class="btn-icon">🔄</text>
          <text class="btn-text">再来一轮</text>
        </button>
        
        <button 
          v-if="hasWrongQuestions" 
          class="btn-secondary" 
          @click="handleViewWrong"
        >
          <text class="btn-icon">📝</text>
          <text class="btn-text">查看错题</text>
        </button>
        
        <button class="btn-secondary" @click="handleShare">
          <text class="btn-icon">📤</text>
          <text class="btn-text">分享成绩</text>
        </button>
        
        <button class="btn-text-only" @click="handleGoHome">
          返回首页
        </button>
      </view>
    </view>
    
    <!-- 升级特效 -->
    <LevelUpEffect
      :visible="showLevelUp"
      :old-level="levelUpInfo.oldLevel"
      :new-level="levelUpInfo.newLevel"
      :level-title="levelUpInfo.levelTitle"
      @close="handleLevelUpClose"
    />
    
    <!-- 勋章解锁 -->
    <AchievementUnlock
      :visible="showAchievement"
      :achievement="unlockedAchievement"
      @close="handleAchievementClose"
    />
  </view>
</template>

<style lang="scss" scoped>
.result-page {
  min-height: 100vh;
  background: linear-gradient(180deg, #667eea 0%, #764ba2 100%);
  padding-bottom: env(safe-area-inset-bottom);
}

/* 导航栏 */
.nav-bar {
  display: flex;
  align-items: center;
  justify-content: center;
  height: 88rpx;
  padding-top: var(--status-bar-height, 44px);
  background: transparent;
}

.nav-title {
  font-size: 36rpx;
  font-weight: bold;
  color: #fff;
}

/* 加载状态 */
.loading-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 60vh;
}

.loading-spinner {
  width: 80rpx;
  height: 80rpx;
  border: 6rpx solid rgba(255, 255, 255, 0.3);
  border-top-color: #fff;
  border-radius: 50%;
  animation: spin 1s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.loading-text {
  margin-top: 24rpx;
  font-size: 28rpx;
  color: rgba(255, 255, 255, 0.8);
}

/* 错误状态 */
.error-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 60vh;
  padding: 0 48rpx;
}

.error-icon {
  font-size: 80rpx;
  margin-bottom: 24rpx;
}

.error-text {
  font-size: 28rpx;
  color: rgba(255, 255, 255, 0.8);
  text-align: center;
  margin-bottom: 32rpx;
}

.btn-retry {
  width: 240rpx;
  height: 80rpx;
  background: rgba(255, 255, 255, 0.2);
  color: #fff;
  border: none;
  border-radius: 40rpx;
  font-size: 28rpx;
}

/* 结果内容 */
.result-content {
  padding: 32rpx;
}

/* 操作按钮 */
.action-buttons {
  margin-top: 48rpx;
  opacity: 0;
  transform: translateY(40rpx);
  transition: all 0.5s ease;
  
  &.show {
    opacity: 1;
    transform: translateY(0);
  }
}

.btn-primary {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 100%;
  height: 96rpx;
  background: linear-gradient(135deg, #ffd700 0%, #ffb700 100%);
  color: #333;
  border: none;
  border-radius: 48rpx;
  font-size: 32rpx;
  font-weight: bold;
  margin-bottom: 24rpx;
  box-shadow: 0 8rpx 24rpx rgba(255, 215, 0, 0.4);
  
  &:active {
    transform: scale(0.98);
  }
}

.btn-secondary {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 100%;
  height: 88rpx;
  background: rgba(255, 255, 255, 0.2);
  color: #fff;
  border: none;
  border-radius: 44rpx;
  font-size: 30rpx;
  margin-bottom: 20rpx;
  
  &:active {
    background: rgba(255, 255, 255, 0.3);
  }
}

.btn-icon {
  margin-right: 12rpx;
  font-size: 32rpx;
}

.btn-text {
  font-size: inherit;
}

.btn-text-only {
  width: 100%;
  height: 80rpx;
  background: transparent;
  color: rgba(255, 255, 255, 0.7);
  border: none;
  font-size: 28rpx;
  margin-top: 16rpx;
  
  &:active {
    color: #fff;
  }
}
</style>
