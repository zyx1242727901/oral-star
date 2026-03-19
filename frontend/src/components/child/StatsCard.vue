<template>
  <view class="stats-card">
    <!-- 连续打卡 -->
    <view class="stat-item">
      <view class="stat-icon fire">🔥</view>
      <view class="stat-content">
        <text class="stat-value">{{ streakDays }}</text>
        <text class="stat-label">连续打卡</text>
      </view>
    </view>
    
    <!-- 累计答对 -->
    <view class="stat-item">
      <view class="stat-icon correct">✓</view>
      <view class="stat-content">
        <text class="stat-value">{{ totalCorrect }}</text>
        <text class="stat-label">累计答对</text>
      </view>
    </view>
    
    <!-- 当前等级 -->
    <view class="stat-item">
      <view class="stat-icon level">⭐</view>
      <view class="stat-content">
        <view class="level-info">
          <text class="stat-value">Lv.{{ level }}</text>
          <view class="exp-bar">
            <view class="exp-fill" :style="{ width: expPercent + '%' }"></view>
          </view>
        </view>
        <text class="stat-label">{{ exp }}/{{ expToNextLevel }}</text>
      </view>
    </view>
  </view>
</template>

<script setup lang="ts">
import { computed } from 'vue'

interface Props {
  streakDays: number
  totalCorrect: number
  level: number
  exp: number
  expToNextLevel: number
}

const props = withDefaults(defineProps<Props>(), {
  streakDays: 0,
  totalCorrect: 0,
  level: 1,
  exp: 0,
  expToNextLevel: 100
})

// 经验值百分比
const expPercent = computed(() => {
  if (props.expToNextLevel <= 0) return 0
  return Math.min((props.exp / props.expToNextLevel) * 100, 100)
})
</script>

<style lang="scss" scoped>
.stats-card {
  display: flex;
  justify-content: space-between;
  background: #fff;
  border-radius: 24rpx;
  padding: 32rpx 24rpx;
  margin: 24rpx;
  box-shadow: 0 4rpx 20rpx rgba(0, 0, 0, 0.08);
}

.stat-item {
  display: flex;
  align-items: center;
  gap: 12rpx;
  flex: 1;
  
  &:not(:last-child) {
    border-right: 1rpx solid #f0f0f0;
    padding-right: 16rpx;
    margin-right: 16rpx;
  }
}

.stat-icon {
  width: 64rpx;
  height: 64rpx;
  border-radius: 16rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 32rpx;
  
  &.fire {
    background: linear-gradient(135deg, #ff6b6b 0%, #ffa500 100%);
  }
  
  &.correct {
    background: linear-gradient(135deg, #52c41a 0%, #73d13d 100%);
    color: #fff;
    font-weight: bold;
  }
  
  &.level {
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  }
}

.stat-content {
  display: flex;
  flex-direction: column;
  gap: 4rpx;
  flex: 1;
  min-width: 0;
}

.stat-value {
  font-size: 32rpx;
  font-weight: bold;
  color: #333;
}

.stat-label {
  font-size: 22rpx;
  color: #999;
}

.level-info {
  display: flex;
  align-items: center;
  gap: 8rpx;
}

.exp-bar {
  flex: 1;
  height: 8rpx;
  background: #f0f0f0;
  border-radius: 4rpx;
  overflow: hidden;
}

.exp-fill {
  height: 100%;
  background: linear-gradient(90deg, #667eea 0%, #764ba2 100%);
  border-radius: 4rpx;
  transition: width 0.3s ease;
}
</style>
