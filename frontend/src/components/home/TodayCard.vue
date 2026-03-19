<script setup lang="ts">
import type { TodayStats } from '@/api/home'

interface Props {
  stats: TodayStats
  onEnterChildMode?: () => void
}

const props = defineProps<Props>()
const emit = defineEmits<{
  (e: 'enterChildMode'): void
}>()

// 计算进度百分比
const progressPercent = computed(() => {
  if (!props.stats || props.stats.target === 0) return 0
  return Math.min(100, Math.round((props.stats.completed / props.stats.target) * 100))
})

// 格式化正确率
const formatAccuracy = (accuracy: number) => {
  if (accuracy === 0) return '0%'
  return `${Math.round(accuracy)}%`
}

// 进入孩子模式
const handleEnterChildMode = () => {
  emit('enterChildMode')
}
</script>

<template>
  <view class="today-card">
    <view class="card-header">
      <text class="card-title">今日概览</text>
    </view>
    
    <view class="stats-grid">
      <!-- 完成进度 -->
      <view class="stat-item progress-item">
        <view class="stat-value-row">
          <text class="stat-value">{{ stats?.completed || 0 }}</text>
          <text class="stat-unit">/{{ stats?.target || 0 }}题</text>
        </view>
        <view class="progress-bar">
          <view class="progress-fill" :style="{ width: `${progressPercent}%` }"></view>
        </view>
        <text class="stat-label">今日完成</text>
      </view>
      
      <!-- 正确率 -->
      <view class="stat-item">
        <text class="stat-value accent">{{ formatAccuracy(stats?.accuracy || 0) }}</text>
        <text class="stat-label">今日正确率</text>
      </view>
      
      <!-- 连续打卡 -->
      <view class="stat-item">
        <view class="stat-value-row">
          <text class="stat-value highlight">{{ stats?.streakDays || 0 }}</text>
          <text class="stat-unit">天</text>
        </view>
        <text class="stat-label">连续打卡</text>
      </view>
    </view>
    
    <!-- 交给孩子按钮 -->
    <view class="action-row">
      <button class="child-mode-btn" @click="handleEnterChildMode">
        <text class="btn-icon">🌟</text>
        <text class="btn-text">交给孩子</text>
      </button>
    </view>
  </view>
</template>

<script lang="ts">
import { computed } from 'vue'
export default {
  name: 'TodayCard'
}
</script>

<style scoped lang="scss">
@import '@/uni.scss';

.today-card {
  background: #FFFFFF;
  border-radius: $border-radius-lg;
  padding: $spacing-lg;
  box-shadow: $shadow-sm;
}

.card-header {
  margin-bottom: $spacing-md;
  
  .card-title {
    font-size: $font-size-md;
    font-weight: $font-weight-bold;
    color: $text-color-primary;
  }
}

.stats-grid {
  display: flex;
  justify-content: space-between;
  margin-bottom: $spacing-lg;
}

.stat-item {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  
  &.progress-item {
    flex: 1.5;
    align-items: flex-start;
  }
  
  .stat-value-row {
    display: flex;
    align-items: baseline;
  }
  
  .stat-value {
    font-size: $font-size-xxl;
    font-weight: $font-weight-bold;
    color: $text-color-primary;
    
    &.accent {
      color: $success-color;
    }
    
    &.highlight {
      color: $warning-color;
    }
  }
  
  .stat-unit {
    font-size: $font-size-sm;
    color: $text-color-secondary;
    margin-left: $spacing-xs;
  }
  
  .stat-label {
    font-size: $font-size-sm;
    color: $text-color-secondary;
    margin-top: $spacing-xs;
  }
}

.progress-bar {
  width: 100%;
  height: 12rpx;
  background: $border-color-lighter;
  border-radius: 6rpx;
  margin-top: $spacing-sm;
  overflow: hidden;
  
  .progress-fill {
    height: 100%;
    background: linear-gradient(90deg, $primary-color, $primary-light);
    border-radius: 6rpx;
    transition: width $animation-duration-base;
  }
}

.action-row {
  display: flex;
  justify-content: center;
}

.child-mode-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 100%;
  height: 88rpx;
  background: linear-gradient(135deg, #FFB347, #FFCC33);
  border-radius: $border-radius-xl;
  border: none;
  
  .btn-icon {
    font-size: $font-size-lg;
    margin-right: $spacing-sm;
  }
  
  .btn-text {
    font-size: $font-size-md;
    font-weight: $font-weight-medium;
    color: #FFFFFF;
  }
}
</style>
