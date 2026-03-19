<script setup lang="ts">
/**
 * 每日目标滑块组件
 */
import { computed } from 'vue'

interface Props {
  /** 当前值 */
  modelValue: number
  /** 最小值 */
  min?: number
  /** 最大值 */
  max?: number
  /** 步进 */
  step?: number
}

const props = withDefaults(defineProps<Props>(), {
  modelValue: 30,
  min: 10,
  max: 100,
  step: 5
})

const emit = defineEmits<{
  (e: 'update:modelValue', value: number): void
}>()

// 预计用时（假设每题30秒）
const estimatedTime = computed(() => {
  const minutes = Math.round(props.modelValue * 0.5)
  if (minutes < 60) {
    return `约 ${minutes} 分钟`
  }
  const hours = Math.floor(minutes / 60)
  const remainMinutes = minutes % 60
  return `约 ${hours} 小时 ${remainMinutes} 分钟`
})

// 快捷选项
const quickOptions = [
  { value: 20, label: '20题' },
  { value: 30, label: '30题' },
  { value: 50, label: '50题' },
  { value: 100, label: '100题' }
]

// 处理滑块变化
const handleSliderChange = (e: any) => {
  const value = Math.round(e.detail.value / props.step) * props.step
  emit('update:modelValue', value)
}

// 快捷选择
const selectQuickOption = (value: number) => {
  emit('update:modelValue', value)
}

// 增加
const increase = () => {
  const newValue = Math.min(props.max, props.modelValue + props.step)
  emit('update:modelValue', newValue)
}

// 减少
const decrease = () => {
  const newValue = Math.max(props.min, props.modelValue - props.step)
  emit('update:modelValue', newValue)
}
</script>

<template>
  <view class="daily-target-slider">
    <view class="slider-header">
      <text class="slider-title">每日目标</text>
      <text class="slider-value">{{ modelValue }} 题</text>
    </view>
    
    <!-- 滑块 -->
    <view class="slider-container">
      <view class="slider-btn" @click="decrease">
        <text class="btn-icon">−</text>
      </view>
      
      <view class="slider-wrapper">
        <slider
          :value="modelValue"
          :min="min"
          :max="max"
          :step="step"
          activeColor="#667eea"
          backgroundColor="#e0e0e0"
          block-size="24"
          @change="handleSliderChange"
        />
        <view class="slider-labels">
          <text class="label">{{ min }}题</text>
          <text class="label">{{ max }}题</text>
        </view>
      </view>
      
      <view class="slider-btn" @click="increase">
        <text class="btn-icon">+</text>
      </view>
    </view>
    
    <!-- 快捷选项 -->
    <view class="quick-options">
      <view 
        v-for="option in quickOptions"
        :key="option.value"
        class="quick-item"
        :class="{ active: modelValue === option.value }"
        @click="selectQuickOption(option.value)"
      >
        <text class="quick-label">{{ option.label }}</text>
      </view>
    </view>
    
    <!-- 预计用时 -->
    <view class="estimated-time">
      <text class="time-icon">⏱️</text>
      <text class="time-text">预计用时：{{ estimatedTime }}</text>
    </view>
  </view>
</template>

<style scoped lang="scss">
.daily-target-slider {
  padding: 24rpx;
  background: #fff;
  border-radius: 20rpx;
  margin-bottom: 24rpx;
}

.slider-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 24rpx;
}

.slider-title {
  font-size: 30rpx;
  font-weight: 600;
  color: #333;
}

.slider-value {
  font-size: 36rpx;
  font-weight: bold;
  color: #667eea;
}

.slider-container {
  display: flex;
  align-items: center;
  gap: 16rpx;
  margin-bottom: 20rpx;
}

.slider-btn {
  width: 56rpx;
  height: 56rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f5f6fa;
  border-radius: 50%;
  
  &:active {
    background: #e0e0e0;
  }
}

.btn-icon {
  font-size: 32rpx;
  color: #333;
  font-weight: bold;
}

.slider-wrapper {
  flex: 1;
}

.slider-labels {
  display: flex;
  justify-content: space-between;
  margin-top: 8rpx;
}

.label {
  font-size: 22rpx;
  color: #999;
}

.quick-options {
  display: flex;
  gap: 16rpx;
  margin-bottom: 20rpx;
}

.quick-item {
  flex: 1;
  padding: 16rpx;
  background: #f5f6fa;
  border-radius: 12rpx;
  text-align: center;
  border: 2rpx solid transparent;
  transition: all 0.3s ease;
  
  &.active {
    background: linear-gradient(135deg, #e8f0fe 0%, #f0e8fe 100%);
    border-color: #667eea;
  }
  
  &:active {
    transform: scale(0.95);
  }
}

.quick-label {
  font-size: 26rpx;
  color: #333;
}

.estimated-time {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 16rpx;
  background: #f8f9fa;
  border-radius: 12rpx;
}

.time-icon {
  font-size: 28rpx;
  margin-right: 8rpx;
}

.time-text {
  font-size: 26rpx;
  color: #666;
}
</style>
