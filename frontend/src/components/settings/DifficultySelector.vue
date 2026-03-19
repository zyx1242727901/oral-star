<script setup lang="ts">
/**
 * 难度选择器组件
 */
import { computed } from 'vue'

interface DifficultyConfig {
  level: string
  label: string
  description: string
  grade: number
}

interface Props {
  /** 难度模式 */
  mode: 'auto' | 'manual'
  /** 手动选择的难度 */
  level?: string
  /** 当前年级 */
  grade?: number
}

const props = withDefaults(defineProps<Props>(), {
  mode: 'auto',
  level: 'grade1',
  grade: 1
})

const emit = defineEmits<{
  (e: 'update:mode', value: 'auto' | 'manual'): void
  (e: 'update:level', value: string): void
}>()

// 难度配置
const difficultyConfigs: DifficultyConfig[] = [
  { level: 'grade1', label: '一年级', description: '10以内加减法', grade: 1 },
  { level: 'grade2', label: '二年级', description: '100以内加减法', grade: 2 },
  { level: 'grade3', label: '三年级', description: '万以内加减法、乘法表', grade: 3 },
  { level: 'grade4', label: '四年级', description: '多位数乘除法', grade: 4 },
  { level: 'grade5', label: '五年级', description: '小数、分数运算', grade: 5 },
  { level: 'grade6', label: '六年级', description: '综合运算', grade: 6 }
]

// 当前年级对应的难度
const currentGradeDifficulty = computed(() => {
  return difficultyConfigs.find(d => d.grade === props.grade) || difficultyConfigs[0]
})

// 切换模式
const setMode = (mode: 'auto' | 'manual') => {
  emit('update:mode', mode)
}

// 选择难度
const selectLevel = (level: string) => {
  emit('update:level', level)
}
</script>

<template>
  <view class="difficulty-selector">
    <view class="selector-header">
      <text class="selector-title">难度设置</text>
    </view>
    
    <!-- 模式选择 -->
    <view class="mode-section">
      <view 
        class="mode-item"
        :class="{ active: mode === 'auto' }"
        @click="setMode('auto')"
      >
        <view class="radio-circle">
          <view v-if="mode === 'auto'" class="radio-dot"></view>
        </view>
        <view class="mode-content">
          <text class="mode-label">跟随年级自动调整</text>
          <text class="mode-desc">当前：{{ currentGradeDifficulty.label }}（{{ currentGradeDifficulty.description }}）</text>
        </view>
      </view>
      
      <view 
        class="mode-item"
        :class="{ active: mode === 'manual' }"
        @click="setMode('manual')"
      >
        <view class="radio-circle">
          <view v-if="mode === 'manual'" class="radio-dot"></view>
        </view>
        <view class="mode-content">
          <text class="mode-label">手动选择难度</text>
        </view>
      </view>
    </view>
    
    <!-- 手动选择难度列表 -->
    <view v-if="mode === 'manual'" class="level-section">
      <view 
        v-for="config in difficultyConfigs"
        :key="config.level"
        class="level-item"
        :class="{ selected: level === config.level }"
        @click="selectLevel(config.level)"
      >
        <view class="level-info">
          <text class="level-label">{{ config.label }}</text>
          <text class="level-desc">{{ config.description }}</text>
        </view>
        <view v-if="level === config.level" class="check-icon">✓</view>
      </view>
    </view>
  </view>
</template>

<style scoped lang="scss">
.difficulty-selector {
  padding: 24rpx;
  background: #fff;
  border-radius: 20rpx;
  margin-bottom: 24rpx;
}

.selector-header {
  margin-bottom: 20rpx;
}

.selector-title {
  font-size: 30rpx;
  font-weight: 600;
  color: #333;
}

.mode-section {
  display: flex;
  flex-direction: column;
  gap: 16rpx;
}

.mode-item {
  display: flex;
  align-items: flex-start;
  padding: 20rpx;
  background: #f5f6fa;
  border-radius: 16rpx;
  border: 2rpx solid transparent;
  transition: all 0.3s ease;
  
  &.active {
    background: linear-gradient(135deg, #e8f0fe 0%, #f0e8fe 100%);
    border-color: #667eea;
  }
}

.radio-circle {
  width: 36rpx;
  height: 36rpx;
  border: 2rpx solid #ddd;
  border-radius: 50%;
  margin-right: 16rpx;
  margin-top: 4rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.radio-dot {
  width: 20rpx;
  height: 20rpx;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 50%;
}

.mode-content {
  flex: 1;
}

.mode-label {
  font-size: 28rpx;
  color: #333;
  display: block;
  margin-bottom: 4rpx;
}

.mode-desc {
  font-size: 24rpx;
  color: #999;
}

.level-section {
  margin-top: 20rpx;
  padding-top: 20rpx;
  border-top: 1rpx solid #f0f0f0;
}

.level-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 20rpx;
  background: #f5f6fa;
  border-radius: 12rpx;
  margin-bottom: 12rpx;
  border: 2rpx solid transparent;
  transition: all 0.3s ease;
  
  &:last-child {
    margin-bottom: 0;
  }
  
  &.selected {
    background: linear-gradient(135deg, #e8f0fe 0%, #f0e8fe 100%);
    border-color: #667eea;
  }
}

.level-info {
  display: flex;
  flex-direction: column;
}

.level-label {
  font-size: 28rpx;
  color: #333;
  margin-bottom: 4rpx;
}

.level-desc {
  font-size: 24rpx;
  color: #999;
}

.check-icon {
  font-size: 32rpx;
  color: #667eea;
  font-weight: bold;
}
</style>
