<script setup lang="ts">
/**
 * 答案反馈组件
 * 显示答题结果反馈（正确/错误）
 */
import { ref, watch, onMounted } from 'vue'

interface Props {
  visible: boolean
  isCorrect: boolean
  userAnswer: string
  correctAnswer: number
  autoClose?: boolean
  autoCloseDelay?: number
}

const props = withDefaults(defineProps<Props>(), {
  autoClose: true,
  autoCloseDelay: 1500
})

const emit = defineEmits<{
  (e: 'close'): void
  (e: 'next'): void
}>()

// 动画状态
const showAnimation = ref(false)

// 监听显示状态
watch(() => props.visible, (newVal) => {
  if (newVal) {
    showAnimation.value = true
    
    // 自动关闭
    if (props.autoClose) {
      setTimeout(() => {
        handleNext()
      }, props.autoCloseDelay)
    }
  } else {
    showAnimation.value = false
  }
})

// 处理关闭
const handleClose = () => {
  emit('close')
}

// 处理下一题
const handleNext = () => {
  emit('next')
}

// 获取反馈图标
const getFeedbackIcon = (): string => {
  return props.isCorrect ? '✓' : '✗'
}

// 获取反馈文字
const getFeedbackText = (): string => {
  return props.isCorrect ? '回答正确！' : '回答错误'
}

// 获取鼓励语
const getEncouragementText = (): string => {
  if (props.isCorrect) {
    const encouragements = [
      '太棒了！继续加油！',
      '你真聪明！',
      '非常好！',
      '完美！',
      '厉害！'
    ]
    return encouragements[Math.floor(Math.random() * encouragements.length)]
  } else {
    return `正确答案是 ${props.correctAnswer}`
  }
}
</script>

<template>
  <div v-if="visible" class="answer-feedback" :class="{ show: showAnimation }">
    <div class="feedback-overlay" @click="handleClose"></div>
    
    <div class="feedback-content" :class="{ correct: isCorrect, wrong: !isCorrect }">
      <!-- 反馈图标 -->
      <div class="feedback-icon">
        {{ getFeedbackIcon() }}
      </div>
      
      <!-- 反馈文字 -->
      <div class="feedback-text">
        {{ getFeedbackText() }}
      </div>
      
      <!-- 鼓励语/正确答案 -->
      <div class="feedback-detail">
        {{ getEncouragementText() }}
      </div>
      
      <!-- 用户答案（错误时显示） -->
      <div v-if="!isCorrect" class="user-answer">
        你的答案：{{ userAnswer }}
      </div>
      
      <!-- 操作按钮 -->
      <div class="feedback-actions">
        <button class="btn-next" @click="handleNext">
          {{ isCorrect ? '下一题' : '继续' }}
        </button>
      </div>
    </div>
  </div>
</template>

<style scoped lang="scss">
.answer-feedback {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  z-index: 1000;
  display: flex;
  align-items: center;
  justify-content: center;
  opacity: 0;
  transition: opacity 0.3s ease;
  
  &.show {
    opacity: 1;
  }
}

.feedback-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
}

.feedback-content {
  position: relative;
  width: 80%;
  max-width: 600rpx;
  background: #fff;
  border-radius: 32rpx;
  padding: 48rpx;
  text-align: center;
  transform: scale(0.8);
  transition: transform 0.3s ease;
  
  .show & {
    transform: scale(1);
  }
  
  &.correct {
    .feedback-icon {
      background: linear-gradient(135deg, #4caf50 0%, #8bc34a 100%);
    }
    
    .feedback-text {
      color: #4caf50;
    }
  }
  
  &.wrong {
    .feedback-icon {
      background: linear-gradient(135deg, #f44336 0%, #ff5722 100%);
    }
    
    .feedback-text {
      color: #f44336;
    }
  }
}

.feedback-icon {
  width: 120rpx;
  height: 120rpx;
  border-radius: 50%;
  margin: 0 auto 24rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 64rpx;
  color: #fff;
  animation: bounceIn 0.5s ease;
}

@keyframes bounceIn {
  0% {
    transform: scale(0);
  }
  50% {
    transform: scale(1.2);
  }
  100% {
    transform: scale(1);
  }
}

.feedback-text {
  font-size: 40rpx;
  font-weight: bold;
  margin-bottom: 16rpx;
}

.feedback-detail {
  font-size: 28rpx;
  color: #666;
  margin-bottom: 16rpx;
}

.user-answer {
  font-size: 24rpx;
  color: #999;
  margin-bottom: 24rpx;
  padding: 16rpx;
  background: #f5f5f5;
  border-radius: 12rpx;
}

.feedback-actions {
  margin-top: 24rpx;
}

.btn-next {
  width: 100%;
  height: 88rpx;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
  border: none;
  border-radius: 44rpx;
  font-size: 32rpx;
  font-weight: bold;
  
  &:active {
    opacity: 0.9;
    transform: scale(0.98);
  }
}
</style>
