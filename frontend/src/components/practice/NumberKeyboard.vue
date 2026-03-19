<script setup lang="ts">
/**
 * 数字键盘组件
 * 用于答题页面的数字输入
 */

interface Props {
  modelValue: string
  disabled?: boolean
  maxLength?: number
}

const props = withDefaults(defineProps<Props>(), {
  disabled: false,
  maxLength: 10
})

const emit = defineEmits<{
  (e: 'update:modelValue', value: string): void
  (e: 'submit'): void
}>()

// 键盘按键配置
const keys = [
  ['1', '2', '3'],
  ['4', '5', '6'],
  ['7', '8', '9'],
  ['clear', '0', 'delete']
]

// 处理按键点击
const handleKeyPress = (key: string) => {
  if (props.disabled) return
  
  if (key === 'clear') {
    // 清空输入
    emit('update:modelValue', '')
  } else if (key === 'delete') {
    // 删除最后一个字符
    emit('update:modelValue', props.modelValue.slice(0, -1))
  } else {
    // 添加数字
    if (props.modelValue.length < props.maxLength) {
      emit('update:modelValue', props.modelValue + key)
    }
  }
}

// 处理提交
const handleSubmit = () => {
  if (props.disabled || !props.modelValue) return
  emit('submit')
}

// 获取按键显示文本
const getKeyLabel = (key: string): string => {
  switch (key) {
    case 'clear':
      return '清空'
    case 'delete':
      return '⌫'
    default:
      return key
  }
}

// 获取按键类名
const getKeyClass = (key: string): string => {
  if (key === 'clear') return 'key-clear'
  if (key === 'delete') return 'key-delete'
  return 'key-number'
}
</script>

<template>
  <div class="number-keyboard" :class="{ disabled }">
    <!-- 输入显示区域 -->
    <div class="input-display">
      <div class="input-value">{{ modelValue || '请输入答案' }}</div>
    </div>
    
    <!-- 键盘区域 -->
    <div class="keyboard-container">
      <div v-for="(row, rowIndex) in keys" :key="rowIndex" class="keyboard-row">
        <button
          v-for="key in row"
          :key="key"
          class="keyboard-key"
          :class="getKeyClass(key)"
          :disabled="disabled"
          @click="handleKeyPress(key)"
        >
          {{ getKeyLabel(key) }}
        </button>
      </div>
      
      <!-- 确认按钮 -->
      <div class="keyboard-row">
        <button
          class="keyboard-key key-submit"
          :disabled="disabled || !modelValue"
          @click="handleSubmit"
        >
          确认
        </button>
      </div>
    </div>
  </div>
</template>

<style scoped lang="scss">
.number-keyboard {
  width: 100%;
  background: #fff;
  border-radius: 24rpx 24rpx 0 0;
  padding: 24rpx;
  box-sizing: border-box;
  
  &.disabled {
    opacity: 0.6;
    pointer-events: none;
  }
}

.input-display {
  background: #f5f5f5;
  border-radius: 16rpx;
  padding: 24rpx;
  margin-bottom: 24rpx;
  min-height: 80rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  
  .input-value {
    font-size: 48rpx;
    font-weight: bold;
    color: #333;
    text-align: center;
    letter-spacing: 8rpx;
    
    &:empty::before {
      content: '请输入答案';
      color: #999;
      font-weight: normal;
      font-size: 32rpx;
    }
  }
}

.keyboard-container {
  display: flex;
  flex-direction: column;
  gap: 16rpx;
}

.keyboard-row {
  display: flex;
  justify-content: center;
  gap: 16rpx;
}

.keyboard-key {
  flex: 1;
  height: 100rpx;
  border: none;
  border-radius: 16rpx;
  font-size: 36rpx;
  font-weight: bold;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.15s ease;
  
  &:active {
    transform: scale(0.95);
  }
  
  &:disabled {
    opacity: 0.5;
    cursor: not-allowed;
  }
}

.key-number {
  background: #f0f0f0;
  color: #333;
  
  &:active {
    background: #e0e0e0;
  }
}

.key-clear {
  background: #ffebee;
  color: #f44336;
  font-size: 28rpx;
  
  &:active {
    background: #ffcdd2;
  }
}

.key-delete {
  background: #fff3e0;
  color: #ff9800;
  
  &:active {
    background: #ffe0b2;
  }
}

.key-submit {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
  font-size: 32rpx;
  
  &:active {
    background: linear-gradient(135deg, #5a6fd6 0%, #6a4190 100%);
  }
  
  &:disabled {
    background: #ccc;
  }
}
</style>
