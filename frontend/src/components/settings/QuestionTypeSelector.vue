<script setup lang="ts">
/**
 * 题型选择器组件
 */
import { computed } from 'vue'
import type { OperationType, OperationConfig } from '@/types/settings'

interface Props {
  /** 已选择的题型 */
  modelValue: OperationType[]
  /** 当前年级 */
  grade?: number
  /** 是否为VIP */
  isVip?: boolean
}

const props = withDefaults(defineProps<Props>(), {
  grade: 1,
  isVip: false
})

const emit = defineEmits<{
  (e: 'update:modelValue', value: OperationType[]): void
  (e: 'upgrade'): void
}>()

// 题型配置
const operationConfigs: OperationConfig[] = [
  { type: 'add', label: '加法', icon: '➕', description: '基础加法运算' },
  { type: 'sub', label: '减法', icon: '➖', description: '基础减法运算' },
  { type: 'mul', label: '乘法', icon: '✖️', description: '乘法运算' },
  { type: 'div', label: '除法', icon: '➗', description: '除法运算' },
  { type: 'mixed', label: '混合运算', icon: '🔀', description: '四则混合运算', minGrade: 4 },
  { type: 'decimal', label: '小数', icon: '🔢', description: '小数运算', minGrade: 4, isPremium: true },
  { type: 'fraction', label: '分数', icon: '½', description: '分数运算', minGrade: 5, isPremium: true }
]

// 可用的题型
const availableOperations = computed(() => {
  return operationConfigs.filter(op => {
    if (op.minGrade && props.grade < op.minGrade) {
      return false
    }
    return true
  })
})

// 检查是否选中
const isSelected = (type: OperationType) => {
  return props.modelValue.includes(type)
}

// 检查是否锁定（付费功能且非VIP）
const isLocked = (op: OperationConfig) => {
  return op.isPremium && !props.isVip
}

// 切换选择
const toggleOperation = (op: OperationConfig) => {
  if (isLocked(op)) {
    emit('upgrade')
    return
  }
  
  const newValue = [...props.modelValue]
  const index = newValue.indexOf(op.type)
  
  if (index === -1) {
    newValue.push(op.type)
  } else if (newValue.length > 1) {
    // 至少保留一个
    newValue.splice(index, 1)
  } else {
    uni.showToast({
      title: '至少选择一种题型',
      icon: 'none'
    })
    return
  }
  
  emit('update:modelValue', newValue)
}
</script>

<template>
  <view class="question-type-selector">
    <view class="selector-header">
      <text class="selector-title">题型设置</text>
      <text class="selector-hint">至少选择一种</text>
    </view>
    
    <view class="type-grid">
      <view 
        v-for="op in availableOperations"
        :key="op.type"
        class="type-item"
        :class="{ 
          selected: isSelected(op.type),
          locked: isLocked(op)
        }"
        @click="toggleOperation(op)"
      >
        <view class="type-icon">
          <text class="icon">{{ op.icon }}</text>
          <view v-if="isLocked(op)" class="lock-badge">
            <text class="lock-icon">🔒</text>
          </view>
        </view>
        <text class="type-label">{{ op.label }}</text>
        <text v-if="op.isPremium && !isLocked(op)" class="vip-badge">VIP</text>
      </view>
    </view>
  </view>
</template>

<style scoped lang="scss">
.question-type-selector {
  padding: 24rpx;
  background: #fff;
  border-radius: 20rpx;
  margin-bottom: 24rpx;
}

.selector-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 20rpx;
}

.selector-title {
  font-size: 30rpx;
  font-weight: 600;
  color: #333;
}

.selector-hint {
  font-size: 24rpx;
  color: #999;
}

.type-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16rpx;
}

.type-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 20rpx 12rpx;
  background: #f5f6fa;
  border-radius: 16rpx;
  border: 2rpx solid transparent;
  transition: all 0.3s ease;
  position: relative;
  
  &.selected {
    background: linear-gradient(135deg, #e8f0fe 0%, #f0e8fe 100%);
    border-color: #667eea;
  }
  
  &.locked {
    opacity: 0.7;
    
    .type-icon {
      filter: grayscale(50%);
    }
  }
  
  &:active {
    transform: scale(0.95);
  }
}

.type-icon {
  position: relative;
  width: 64rpx;
  height: 64rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 8rpx;
}

.icon {
  font-size: 36rpx;
}

.lock-badge {
  position: absolute;
  top: -8rpx;
  right: -8rpx;
  width: 32rpx;
  height: 32rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #fff;
  border-radius: 50%;
  box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.1);
}

.lock-icon {
  font-size: 18rpx;
}

.type-label {
  font-size: 24rpx;
  color: #333;
}

.vip-badge {
  position: absolute;
  top: 8rpx;
  right: 8rpx;
  font-size: 18rpx;
  color: #f5a623;
  background: linear-gradient(135deg, #fff9e6 0%, #fff3cc 100%);
  padding: 2rpx 8rpx;
  border-radius: 8rpx;
}
</style>
