/**
 * 错题列表组件
 * 展示错题列表，支持查看详情
 */
<template>
  <view class="wrong-question-list">
    <!-- 空状态 -->
    <view v-if="questions.length === 0" class="empty-state">
      <text class="empty-icon">🎉</text>
      <text class="empty-title">暂无错题</text>
      <text class="empty-desc">太棒了！继续保持</text>
    </view>
    
    <!-- 错题列表 -->
    <view v-else class="question-list">
      <view 
        v-for="question in questions" 
        :key="question.id"
        class="question-item"
        @click="handleItemClick(question)"
      >
        <!-- 题目内容 -->
        <view class="question-content">
          <view class="question-expression">
            <text class="operand">{{ question.num1 }}</text>
            <text class="operator">{{ question.operator }}</text>
            <text class="operand">{{ question.num2 }}</text>
            <text class="equals">=</text>
            <text class="answer correct">{{ question.correctAnswer }}</text>
          </view>
          <view class="question-meta">
            <text class="meta-item type-tag" :class="getTypeClass(question.operator)">
              {{ getOperatorLabel(question.operator) }}
            </text>
            <text class="meta-item wrong-count">
              错{{ question.wrongCount }}次
            </text>
          </view>
        </view>
        
        <!-- 用户错误答案 -->
        <view class="user-answer">
          <text class="answer-label">你的答案</text>
          <text class="answer-value wrong">{{ question.userAnswer }}</text>
        </view>
        
        <!-- 箭头 -->
        <view class="arrow-icon">›</view>
      </view>
    </view>
    
    <!-- 加载更多 -->
    <view v-if="hasMore" class="load-more" @click="$emit('loadMore')">
      <text v-if="loading" class="loading-text">加载中...</text>
      <text v-else class="load-more-text">加载更多</text>
    </view>
  </view>
</template>

<script setup lang="ts">
import type { WrongQuestion } from '@/types/wrong'
import { OPERATOR_MAP } from '@/types/wrong'

interface Props {
  questions: WrongQuestion[]
  loading?: boolean
  hasMore?: boolean
}

withDefaults(defineProps<Props>(), {
  loading: false,
  hasMore: false
})

const emit = defineEmits<{
  (e: 'itemClick', question: WrongQuestion): void
  (e: 'loadMore'): void
}>()

// 获取运算符标签
const getOperatorLabel = (operator: string): string => {
  return OPERATOR_MAP[operator] || '未知'
}

// 获取题型样式类
const getTypeClass = (operator: string): string => {
  const typeMap: Record<string, string> = {
    '+': 'type-add',
    '-': 'type-subtract',
    '×': 'type-multiply',
    '÷': 'type-divide'
  }
  return typeMap[operator] || ''
}

// 点击错题项
const handleItemClick = (question: WrongQuestion) => {
  emit('itemClick', question)
}
</script>

<style lang="scss" scoped>
.wrong-question-list {
  padding: 0 24rpx;
}

/* 空状态 */
.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 80rpx 0;
}

.empty-icon {
  font-size: 80rpx;
  margin-bottom: 24rpx;
}

.empty-title {
  font-size: 32rpx;
  font-weight: 500;
  color: #333;
  margin-bottom: 12rpx;
}

.empty-desc {
  font-size: 26rpx;
  color: #999;
}

/* 错题列表 */
.question-list {
  display: flex;
  flex-direction: column;
  gap: 16rpx;
}

.question-item {
  display: flex;
  align-items: center;
  padding: 24rpx;
  background: #fff;
  border-radius: 16rpx;
  box-shadow: 0 2rpx 12rpx rgba(0, 0, 0, 0.05);
}

.question-content {
  flex: 1;
}

.question-expression {
  display: flex;
  align-items: center;
  gap: 12rpx;
  margin-bottom: 12rpx;
}

.operand {
  font-size: 36rpx;
  font-weight: 500;
  color: #333;
}

.operator {
  font-size: 32rpx;
  color: #666;
}

.equals {
  font-size: 32rpx;
  color: #666;
}

.answer {
  font-size: 36rpx;
  font-weight: bold;
  
  &.correct {
    color: #52c41a;
  }
  
  &.wrong {
    color: #ff4d4f;
    text-decoration: line-through;
  }
}

.question-meta {
  display: flex;
  align-items: center;
  gap: 16rpx;
}

.meta-item {
  font-size: 22rpx;
}

.type-tag {
  padding: 4rpx 12rpx;
  border-radius: 8rpx;
  color: #fff;
  
  &.type-add {
    background: #52c41a;
  }
  
  &.type-subtract {
    background: #1890ff;
  }
  
  &.type-multiply {
    background: #faad14;
  }
  
  &.type-divide {
    background: #722ed1;
  }
}

.wrong-count {
  color: #ff4d4f;
}

/* 用户答案 */
.user-answer {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 0 24rpx;
  border-left: 1rpx solid #f0f0f0;
  margin-left: 16rpx;
}

.answer-label {
  font-size: 20rpx;
  color: #999;
  margin-bottom: 4rpx;
}

.answer-value {
  font-size: 32rpx;
  font-weight: bold;
  
  &.wrong {
    color: #ff4d4f;
  }
}

/* 箭头 */
.arrow-icon {
  font-size: 32rpx;
  color: #ccc;
  margin-left: 16rpx;
}

/* 加载更多 */
.load-more {
  display: flex;
  justify-content: center;
  padding: 24rpx;
}

.load-more-text,
.loading-text {
  font-size: 26rpx;
  color: #666;
}
</style>
