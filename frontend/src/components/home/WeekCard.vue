<script setup lang="ts">
import type { WeekStats } from '@/api/home'

interface Props {
  stats: WeekStats
}

defineProps<Props>()

const emit = defineEmits<{
  (e: 'viewReport'): void
}>()

// 格式化正确率
const formatAccuracy = (accuracy: number) => {
  if (accuracy === 0) return '0%'
  return `${Math.round(accuracy)}%`
}

// 查看周报
const handleViewReport = () => {
  emit('viewReport')
}
</script>

<template>
  <view class="week-card">
    <view class="card-header">
      <text class="card-title">本周数据</text>
      <view class="view-report-btn" @click="handleViewReport">
        <text class="btn-text">查看周报</text>
        <text class="btn-icon">›</text>
      </view>
    </view>
    
    <view class="stats-row">
      <!-- 本周完成题数 -->
      <view class="stat-item">
        <text class="stat-value">{{ stats?.totalQuestions || 0 }}</text>
        <text class="stat-label">完成题数</text>
      </view>
      
      <!-- 分隔线 -->
      <view class="divider"></view>
      
      <!-- 平均正确率 -->
      <view class="stat-item">
        <text class="stat-value accent">{{ formatAccuracy(stats?.avgAccuracy || 0) }}</text>
        <text class="stat-label">平均正确率</text>
      </view>
      
      <!-- 分隔线 -->
      <view class="divider"></view>
      
      <!-- 练习天数 -->
      <view class="stat-item">
        <text class="stat-value highlight">{{ stats?.practiceDays || 0 }}</text>
        <text class="stat-label">练习天数</text>
      </view>
    </view>
  </view>
</template>

<script lang="ts">
export default {
  name: 'WeekCard'
}
</script>

<style scoped lang="scss">
@import '@/uni.scss';

.week-card {
  background: #FFFFFF;
  border-radius: $border-radius-lg;
  padding: $spacing-lg;
  box-shadow: $shadow-sm;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: $spacing-md;
  
  .card-title {
    font-size: $font-size-md;
    font-weight: $font-weight-bold;
    color: $text-color-primary;
  }
  
  .view-report-btn {
    display: flex;
    align-items: center;
    
    .btn-text {
      font-size: $font-size-sm;
      color: $primary-color;
    }
    
    .btn-icon {
      font-size: $font-size-md;
      color: $primary-color;
      margin-left: $spacing-xs;
    }
  }
}

.stats-row {
  display: flex;
  justify-content: space-around;
  align-items: center;
}

.stat-item {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  
  .stat-value {
    font-size: $font-size-xl;
    font-weight: $font-weight-bold;
    color: $text-color-primary;
    
    &.accent {
      color: $success-color;
    }
    
    &.highlight {
      color: $primary-color;
    }
  }
  
  .stat-label {
    font-size: $font-size-sm;
    color: $text-color-secondary;
    margin-top: $spacing-xs;
  }
}

.divider {
  width: 2rpx;
  height: 60rpx;
  background: $border-color-lighter;
}
</style>
