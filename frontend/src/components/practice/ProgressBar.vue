<script setup lang="ts">
/**
 * 进度条组件
 * 显示答题进度
 */
import { computed } from 'vue'

interface Props {
  current: number
  total: number
  correctCount?: number
  wrongCount?: number
}

const props = withDefaults(defineProps<Props>(), {
  correctCount: 0,
  wrongCount: 0
})

// 计算进度百分比
const progressPercent = computed(() => {
  if (props.total === 0) return 0
  return Math.round((props.current / props.total) * 100)
})

// 计算正确率
const accuracyPercent = computed(() => {
  const answered = props.correctCount + props.wrongCount
  if (answered === 0) return 0
  return Math.round((props.correctCount / answered) * 100)
})
</script>

<template>
  <div class="progress-bar">
    <!-- 进度信息 -->
    <div class="progress-info">
      <div class="progress-text">
        <span class="current">{{ current }}</span>
        <span class="separator">/</span>
        <span class="total">{{ total }}</span>
      </div>
      <div class="progress-percent">{{ progressPercent }}%</div>
    </div>
    
    <!-- 进度条 -->
    <div class="progress-track">
      <div 
        class="progress-fill" 
        :style="{ width: `${progressPercent}%` }"
      ></div>
      <!-- 进度点标记 -->
      <div class="progress-dots">
        <div 
          v-for="i in total" 
          :key="i"
          class="progress-dot"
          :class="{
            'completed': i <= current,
            'current': i === current + 1
          }"
        ></div>
      </div>
    </div>
    
    <!-- 统计信息 -->
    <div v-if="correctCount > 0 || wrongCount > 0" class="progress-stats">
      <div class="stat-item correct">
        <span class="stat-icon">✓</span>
        <span class="stat-value">{{ correctCount }}</span>
      </div>
      <div class="stat-item wrong">
        <span class="stat-icon">✗</span>
        <span class="stat-value">{{ wrongCount }}</span>
      </div>
      <div class="stat-item accuracy">
        <span class="stat-label">正确率</span>
        <span class="stat-value">{{ accuracyPercent }}%</span>
      </div>
    </div>
  </div>
</template>

<style scoped lang="scss">
.progress-bar {
  background: #fff;
  border-radius: 16rpx;
  padding: 24rpx;
  box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.05);
}

.progress-info {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16rpx;
}

.progress-text {
  font-size: 28rpx;
  color: #333;
  
  .current {
    font-weight: bold;
    color: #667eea;
    font-size: 32rpx;
  }
  
  .separator {
    margin: 0 8rpx;
    color: #999;
  }
  
  .total {
    color: #666;
  }
}

.progress-percent {
  font-size: 24rpx;
  color: #667eea;
  font-weight: bold;
}

.progress-track {
  position: relative;
  height: 16rpx;
  background: #f0f0f0;
  border-radius: 8rpx;
  overflow: hidden;
}

.progress-fill {
  position: absolute;
  top: 0;
  left: 0;
  height: 100%;
  background: linear-gradient(90deg, #667eea 0%, #764ba2 100%);
  border-radius: 8rpx;
  transition: width 0.3s ease;
}

.progress-dots {
  position: absolute;
  top: 50%;
  left: 0;
  right: 0;
  transform: translateY(-50%);
  display: flex;
  justify-content: space-between;
  padding: 0 4rpx;
}

.progress-dot {
  width: 8rpx;
  height: 8rpx;
  border-radius: 50%;
  background: #ddd;
  transition: all 0.3s ease;
  
  &.completed {
    background: #fff;
  }
  
  &.current {
    background: #667eea;
    transform: scale(1.5);
  }
}

.progress-stats {
  display: flex;
  justify-content: center;
  gap: 32rpx;
  margin-top: 20rpx;
  padding-top: 16rpx;
  border-top: 2rpx solid #f5f5f5;
}

.stat-item {
  display: flex;
  align-items: center;
  gap: 8rpx;
  font-size: 24rpx;
  
  &.correct {
    color: #4caf50;
    
    .stat-icon {
      width: 32rpx;
      height: 32rpx;
      background: #e8f5e9;
      border-radius: 50%;
      display: flex;
      align-items: center;
      justify-content: center;
      font-size: 20rpx;
    }
  }
  
  &.wrong {
    color: #f44336;
    
    .stat-icon {
      width: 32rpx;
      height: 32rpx;
      background: #ffebee;
      border-radius: 50%;
      display: flex;
      align-items: center;
      justify-content: center;
      font-size: 20rpx;
    }
  }
  
  &.accuracy {
    color: #667eea;
    
    .stat-label {
      color: #999;
    }
    
    .stat-value {
      font-weight: bold;
    }
  }
}
</style>
