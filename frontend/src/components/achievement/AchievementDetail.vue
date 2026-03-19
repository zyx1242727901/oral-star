<script setup lang="ts">
/**
 * 成就详情弹窗组件
 * 展示成就的详细信息、解锁条件和进度
 */
import { computed } from 'vue'
import type { Achievement, AchievementProgress } from '@/types/achievement'

interface Props {
  /** 是否显示 */
  visible: boolean
  /** 成就信息 */
  achievement: Achievement | null
  /** 成就进度 */
  progress: AchievementProgress | null
}

const props = defineProps<Props>()

const emit = defineEmits<{
  (e: 'close'): void
  (e: 'claim', achievementId: number): void
}>()

// 是否已解锁
const isUnlocked = computed(() => props.progress?.isCompleted || false)

// 是否可领取奖励
const canClaim = computed(() => isUnlocked.value && !props.progress?.isClaimed)

// 进度百分比
const progressPercent = computed(() => {
  if (!props.progress || !props.achievement) return 0
  return Math.min(100, Math.round((props.progress.current / props.achievement.target) * 100))
})

// 获取成就图标
const achievementIcon = computed(() => {
  if (!props.achievement) return '🏅'
  if (props.achievement.icon) return props.achievement.icon
  
  const iconMap: Record<string, string> = {
    'practice_count': '📚',
    'correct_count': '✅',
    'streak_days': '🔥',
    'accuracy': '🎯',
    'speed': '⚡',
    'master_difficulty': '🏆',
    'complete_all': '👑'
  }
  return iconMap[props.achievement.type] || '🏅'
})

// 格式化完成时间
const formattedCompletedTime = computed(() => {
  if (!props.progress?.completedTime) return ''
  const date = new Date(props.progress.completedTime)
  return `${date.getFullYear()}年${date.getMonth() + 1}月${date.getDate()}日`
})

// 获取解锁条件描述
const unlockCondition = computed(() => {
  if (!props.achievement) return ''
  
  const typeDescMap: Record<string, string> = {
    'practice_count': '完成练习',
    'correct_count': '答对题目',
    'streak_days': '连续打卡',
    'accuracy': '正确率达到',
    'speed': '答题速度达到',
    'master_difficulty': '掌握难度',
    'complete_all': '完成所有成就'
  }
  
  const desc = typeDescMap[props.achievement.type] || '完成目标'
  return `${desc} ${props.achievement.target}`
})

// 关闭弹窗
const handleClose = () => {
  emit('close')
}

// 领取奖励
const handleClaim = () => {
  if (props.achievement && canClaim.value) {
    emit('claim', props.achievement.id)
  }
}

// 阻止冒泡
const stopPropagation = (e: Event) => {
  e.stopPropagation()
}
</script>

<template>
  <view 
    v-if="visible && achievement" 
    class="achievement-detail-overlay"
    @click="handleClose"
  >
    <view class="achievement-detail-modal" @click="stopPropagation">
      <!-- 关闭按钮 -->
      <view class="close-btn" @click="handleClose">
        <text class="close-icon">×</text>
      </view>
      
      <!-- 勋章图标 -->
      <view class="medal-section" :class="{ unlocked: isUnlocked }">
        <view class="medal-glow" v-if="isUnlocked"></view>
        <view class="medal-icon-wrapper">
          <text class="medal-icon">{{ achievementIcon }}</text>
        </view>
        <view v-if="!isUnlocked" class="medal-lock">
          <text class="lock-icon">🔒</text>
        </view>
      </view>
      
      <!-- 成就名称 -->
      <text class="achievement-title">{{ achievement.title }}</text>
      
      <!-- 成就描述 -->
      <text class="achievement-desc">{{ achievement.description }}</text>
      
      <!-- 解锁状态 -->
      <view class="status-section">
        <view v-if="isUnlocked" class="unlocked-status">
          <text class="status-icon">✅</text>
          <text class="status-text">已解锁</text>
          <text class="unlock-date">{{ formattedCompletedTime }}</text>
        </view>
        
        <view v-else class="locked-status">
          <text class="condition-label">解锁条件</text>
          <text class="condition-text">{{ unlockCondition }}</text>
          
          <!-- 进度条 -->
          <view class="progress-section">
            <view class="progress-bar">
              <view 
                class="progress-fill" 
                :style="{ width: progressPercent + '%' }"
              ></view>
            </view>
            <text class="progress-text">
              {{ progress?.current || 0 }} / {{ achievement.target }}
            </text>
          </view>
        </view>
      </view>
      
      <!-- 奖励信息 -->
      <view v-if="achievement.reward" class="reward-section">
        <text class="reward-label">奖励</text>
        <view class="reward-content">
          <text class="reward-icon">🎁</text>
          <text class="reward-text">{{ achievement.reward }}</text>
        </view>
      </view>
      
      <!-- 操作按钮 -->
      <view class="action-section">
        <button 
          v-if="canClaim" 
          class="btn-claim"
          @click="handleClaim"
        >
          领取奖励
        </button>
        
        <button 
          v-else-if="isUnlocked && progress?.isClaimed"
          class="btn-claimed"
          disabled
        >
          已领取
        </button>
        
        <button 
          v-else
          class="btn-close"
          @click="handleClose"
        >
          继续努力
        </button>
      </view>
    </view>
  </view>
</template>

<style scoped lang="scss">
.achievement-detail-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.6);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
  animation: fadeIn 0.3s ease;
}

@keyframes fadeIn {
  from { opacity: 0; }
  to { opacity: 1; }
}

.achievement-detail-modal {
  position: relative;
  width: 600rpx;
  background: #fff;
  border-radius: 32rpx;
  padding: 48rpx 40rpx;
  display: flex;
  flex-direction: column;
  align-items: center;
  animation: slideUp 0.3s ease;
}

@keyframes slideUp {
  from {
    opacity: 0;
    transform: translateY(40rpx);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

/* 关闭按钮 */
.close-btn {
  position: absolute;
  top: 24rpx;
  right: 24rpx;
  width: 56rpx;
  height: 56rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f5f5f5;
  border-radius: 50%;
}

.close-icon {
  font-size: 40rpx;
  color: #999;
  line-height: 1;
}

/* 勋章区域 */
.medal-section {
  position: relative;
  width: 160rpx;
  height: 160rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 24rpx;
  
  &.unlocked {
    .medal-icon-wrapper {
      background: linear-gradient(135deg, #ffd700 0%, #ffb700 100%);
      box-shadow: 0 8rpx 32rpx rgba(255, 215, 0, 0.4);
    }
  }
}

.medal-glow {
  position: absolute;
  top: -20rpx;
  left: -20rpx;
  right: -20rpx;
  bottom: -20rpx;
  background: radial-gradient(circle, rgba(255, 215, 0, 0.3) 0%, transparent 70%);
  animation: glow 2s ease-in-out infinite;
}

@keyframes glow {
  0%, 100% { opacity: 0.5; transform: scale(1); }
  50% { opacity: 1; transform: scale(1.1); }
}

.medal-icon-wrapper {
  width: 140rpx;
  height: 140rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f0f0f0;
  border-radius: 50%;
  z-index: 1;
}

.medal-icon {
  font-size: 72rpx;
}

.medal-lock {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(0, 0, 0, 0.4);
  border-radius: 50%;
  z-index: 2;
}

.lock-icon {
  font-size: 48rpx;
}

/* 成就信息 */
.achievement-title {
  font-size: 36rpx;
  font-weight: bold;
  color: #333;
  margin-bottom: 12rpx;
  text-align: center;
}

.achievement-desc {
  font-size: 26rpx;
  color: #666;
  text-align: center;
  line-height: 1.5;
  margin-bottom: 32rpx;
}

/* 状态区域 */
.status-section {
  width: 100%;
  padding: 24rpx;
  background: #f8f9fa;
  border-radius: 16rpx;
  margin-bottom: 24rpx;
}

.unlocked-status {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.status-icon {
  font-size: 48rpx;
  margin-bottom: 8rpx;
}

.status-text {
  font-size: 28rpx;
  font-weight: bold;
  color: #52c41a;
  margin-bottom: 8rpx;
}

.unlock-date {
  font-size: 24rpx;
  color: #999;
}

.locked-status {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.condition-label {
  font-size: 24rpx;
  color: #999;
  margin-bottom: 8rpx;
}

.condition-text {
  font-size: 28rpx;
  color: #333;
  font-weight: 500;
  margin-bottom: 16rpx;
}

/* 进度条 */
.progress-section {
  width: 100%;
  display: flex;
  flex-direction: column;
  align-items: center;
}

.progress-bar {
  width: 100%;
  height: 16rpx;
  background: #e0e0e0;
  border-radius: 8rpx;
  overflow: hidden;
  margin-bottom: 8rpx;
}

.progress-fill {
  height: 100%;
  background: linear-gradient(90deg, #667eea 0%, #764ba2 100%);
  border-radius: 8rpx;
  transition: width 0.5s ease;
}

.progress-text {
  font-size: 24rpx;
  color: #666;
}

/* 奖励区域 */
.reward-section {
  width: 100%;
  padding: 20rpx 24rpx;
  background: linear-gradient(135deg, #fff9e6 0%, #fff3cc 100%);
  border-radius: 16rpx;
  margin-bottom: 24rpx;
}

.reward-label {
  font-size: 22rpx;
  color: #999;
  margin-bottom: 8rpx;
}

.reward-content {
  display: flex;
  align-items: center;
}

.reward-icon {
  font-size: 32rpx;
  margin-right: 12rpx;
}

.reward-text {
  font-size: 28rpx;
  color: #f5a623;
  font-weight: 500;
}

/* 操作按钮 */
.action-section {
  width: 100%;
  margin-top: 8rpx;
}

.btn-claim {
  width: 100%;
  height: 88rpx;
  background: linear-gradient(135deg, #ffd700 0%, #ffb700 100%);
  color: #333;
  font-size: 32rpx;
  font-weight: bold;
  border: none;
  border-radius: 44rpx;
  box-shadow: 0 8rpx 24rpx rgba(255, 215, 0, 0.4);
  
  &:active {
    transform: scale(0.98);
  }
}

.btn-claimed {
  width: 100%;
  height: 88rpx;
  background: #e0e0e0;
  color: #999;
  font-size: 32rpx;
  border: none;
  border-radius: 44rpx;
}

.btn-close {
  width: 100%;
  height: 88rpx;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
  font-size: 32rpx;
  font-weight: bold;
  border: none;
  border-radius: 44rpx;
  
  &:active {
    transform: scale(0.98);
  }
}
</style>
