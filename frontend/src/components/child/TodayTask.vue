<template>
  <view class="today-task">
    <view class="task-header">
      <text class="task-title">今日任务</text>
      <view class="target-status" v-if="isTargetReached">
        <text class="status-icon">✓</text>
        <text class="status-text">今日目标已达成</text>
      </view>
    </view>
    
    <!-- 进度展示 -->
    <view class="progress-section">
      <view class="progress-text">
        <text class="completed">{{ completed }}</text>
        <text class="separator">/</text>
        <text class="target">{{ target }}</text>
        <text class="unit">题</text>
      </view>
      
      <!-- 进度条 -->
      <view class="progress-bar">
        <view 
          class="progress-fill" 
          :style="{ width: progressPercent + '%' }"
          :class="{ 'completed': isTargetReached }"
        >
          <view class="progress-glow"></view>
        </view>
      </view>
    </view>
    
    <!-- 开始练习按钮 -->
    <view 
      class="start-button" 
      :class="{ 'completed': isTargetReached }"
      @tap="handleStartPractice"
    >
      <text class="button-icon">{{ isTargetReached ? '🎉' : '🚀' }}</text>
      <text class="button-text">{{ isTargetReached ? '继续挑战' : '开始今日练习' }}</text>
    </view>
  </view>
</template>

<script setup lang="ts">
import { computed } from 'vue'

interface Props {
  completed: number
  target: number
  isTargetReached: boolean
}

const props = withDefaults(defineProps<Props>(), {
  completed: 0,
  target: 10,
  isTargetReached: false
})

const emit = defineEmits<{
  (e: 'start'): void
}>()

// 进度百分比
const progressPercent = computed(() => {
  if (props.target <= 0) return 0
  return Math.min((props.completed / props.target) * 100, 100)
})

// 开始练习
function handleStartPractice() {
  emit('start')
}
</script>

<style lang="scss" scoped>
.today-task {
  background: #fff;
  border-radius: 24rpx;
  padding: 32rpx;
  margin: 0 24rpx;
  box-shadow: 0 4rpx 20rpx rgba(0, 0, 0, 0.08);
}

.task-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24rpx;
}

.task-title {
  font-size: 32rpx;
  font-weight: bold;
  color: #333;
}

.target-status {
  display: flex;
  align-items: center;
  gap: 8rpx;
  background: linear-gradient(135deg, #52c41a 0%, #73d13d 100%);
  padding: 8rpx 16rpx;
  border-radius: 20rpx;
  
  .status-icon {
    font-size: 24rpx;
    color: #fff;
  }
  
  .status-text {
    font-size: 22rpx;
    color: #fff;
    font-weight: 500;
  }
}

.progress-section {
  margin-bottom: 32rpx;
}

.progress-text {
  display: flex;
  align-items: baseline;
  justify-content: center;
  margin-bottom: 16rpx;
  
  .completed {
    font-size: 56rpx;
    font-weight: bold;
    color: #667eea;
  }
  
  .separator {
    font-size: 32rpx;
    color: #999;
    margin: 0 8rpx;
  }
  
  .target {
    font-size: 32rpx;
    color: #666;
  }
  
  .unit {
    font-size: 24rpx;
    color: #999;
    margin-left: 8rpx;
  }
}

.progress-bar {
  height: 16rpx;
  background: #f0f0f0;
  border-radius: 8rpx;
  overflow: hidden;
}

.progress-fill {
  height: 100%;
  background: linear-gradient(90deg, #667eea 0%, #764ba2 100%);
  border-radius: 8rpx;
  transition: width 0.5s ease;
  position: relative;
  
  &.completed {
    background: linear-gradient(90deg, #52c41a 0%, #73d13d 100%);
  }
  
  .progress-glow {
    position: absolute;
    right: 0;
    top: 0;
    bottom: 0;
    width: 20rpx;
    background: linear-gradient(90deg, transparent, rgba(255, 255, 255, 0.5));
    animation: glow 1.5s ease-in-out infinite;
  }
}

@keyframes glow {
  0%, 100% { opacity: 0.5; }
  50% { opacity: 1; }
}

.start-button {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12rpx;
  height: 96rpx;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 48rpx;
  box-shadow: 0 8rpx 24rpx rgba(102, 126, 234, 0.4);
  
  &:active {
    transform: scale(0.98);
    box-shadow: 0 4rpx 12rpx rgba(102, 126, 234, 0.4);
  }
  
  &.completed {
    background: linear-gradient(135deg, #52c41a 0%, #73d13d 100%);
    box-shadow: 0 8rpx 24rpx rgba(82, 196, 26, 0.4);
    
    &:active {
      box-shadow: 0 4rpx 12rpx rgba(82, 196, 26, 0.4);
    }
  }
  
  .button-icon {
    font-size: 36rpx;
  }
  
  .button-text {
    font-size: 32rpx;
    font-weight: bold;
    color: #fff;
  }
}
</style>
