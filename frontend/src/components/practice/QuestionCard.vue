<script setup lang="ts">
/**
 * 题目卡片组件
 * 显示当前题目内容
 */

interface Question {
  id: number
  num1: number
  num2: number
  operator: '+' | '-' | '*' | '/'
  answer: number
  userAnswer?: string
  isCorrect?: boolean
}

interface Props {
  question: Question
  index: number
  total: number
  userAnswer?: string
  showResult?: boolean
}

const props = withDefaults(defineProps<Props>(), {
  userAnswer: '',
  showResult: false
})

// 获取运算符显示文本
const getOperatorDisplay = (operator: string): string => {
  switch (operator) {
    case '+':
      return '+'
    case '-':
      return '−'
    case '*':
      return '×'
    case '/':
      return '÷'
    default:
      return operator
  }
}

// 获取结果状态类名
const getResultClass = (): string => {
  if (!props.showResult) return ''
  return props.question.isCorrect ? 'correct' : 'wrong'
}
</script>

<template>
  <div class="question-card" :class="getResultClass()">
    <!-- 题目序号 -->
    <div class="question-header">
      <span class="question-number">第 {{ index + 1 }} 题</span>
      <span class="question-total">共 {{ total }} 题</span>
    </div>
    
    <!-- 题目内容 -->
    <div class="question-content">
      <div class="question-expression">
        <span class="number">{{ question.num1 }}</span>
        <span class="operator">{{ getOperatorDisplay(question.operator) }}</span>
        <span class="number">{{ question.num2 }}</span>
        <span class="equals">=</span>
        <span class="answer-box" :class="{ filled: userAnswer, result: showResult }">
          {{ userAnswer || '?' }}
        </span>
      </div>
    </div>
    
    <!-- 结果显示（答题后） -->
    <div v-if="showResult" class="question-result">
      <div v-if="question.isCorrect" class="result-correct">
        <span class="result-icon">✓</span>
        <span class="result-text">回答正确</span>
      </div>
      <div v-else class="result-wrong">
        <span class="result-icon">✗</span>
        <span class="result-text">正确答案：{{ question.answer }}</span>
      </div>
    </div>
  </div>
</template>

<style scoped lang="scss">
.question-card {
  background: #fff;
  border-radius: 24rpx;
  padding: 32rpx;
  box-shadow: 0 4rpx 16rpx rgba(0, 0, 0, 0.08);
  transition: all 0.3s ease;
  
  &.correct {
    border: 4rpx solid #4caf50;
    background: linear-gradient(135deg, #f1f8e9 0%, #fff 100%);
  }
  
  &.wrong {
    border: 4rpx solid #f44336;
    background: linear-gradient(135deg, #ffebee 0%, #fff 100%);
  }
}

.question-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 32rpx;
  padding-bottom: 16rpx;
  border-bottom: 2rpx solid #f0f0f0;
}

.question-number {
  font-size: 28rpx;
  font-weight: bold;
  color: #667eea;
}

.question-total {
  font-size: 24rpx;
  color: #999;
}

.question-content {
  padding: 32rpx 0;
}

.question-expression {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 24rpx;
  flex-wrap: wrap;
}

.number {
  font-size: 72rpx;
  font-weight: bold;
  color: #333;
  min-width: 80rpx;
  text-align: center;
}

.operator {
  font-size: 64rpx;
  font-weight: bold;
  color: #667eea;
  min-width: 60rpx;
  text-align: center;
}

.equals {
  font-size: 64rpx;
  font-weight: bold;
  color: #333;
  margin: 0 8rpx;
}

.answer-box {
  min-width: 120rpx;
  height: 100rpx;
  background: #f5f5f5;
  border: 4rpx dashed #ccc;
  border-radius: 16rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 64rpx;
  font-weight: bold;
  color: #999;
  transition: all 0.3s ease;
  
  &.filled {
    background: #e8eaf6;
    border: 4rpx solid #667eea;
    color: #667eea;
  }
  
  &.result {
    border-style: solid;
  }
}

.question-result {
  margin-top: 24rpx;
  padding-top: 24rpx;
  border-top: 2rpx solid #f0f0f0;
  text-align: center;
}

.result-correct,
.result-wrong {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12rpx;
  font-size: 28rpx;
  font-weight: bold;
}

.result-correct {
  color: #4caf50;
  
  .result-icon {
    width: 40rpx;
    height: 40rpx;
    background: #4caf50;
    color: #fff;
    border-radius: 50%;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 24rpx;
  }
}

.result-wrong {
  color: #f44336;
  
  .result-icon {
    width: 40rpx;
    height: 40rpx;
    background: #f44336;
    color: #fff;
    border-radius: 50%;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 24rpx;
  }
}
</style>
