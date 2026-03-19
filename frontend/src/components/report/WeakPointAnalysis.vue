/**
 * 薄弱点分析组件
 * 展示薄弱题型和建议（付费功能）
 */
<template>
  <view class="weak-point-analysis">
    <view class="section-header">
      <text class="section-title">薄弱点分析</text>
      <view v-if="!isVip" class="vip-badge">
        <text class="vip-icon">👑</text>
        <text class="vip-text">VIP</text>
      </view>
    </view>
    
    <!-- VIP锁定状态 -->
    <view v-if="!isVip" class="locked-state">
      <view class="locked-content">
        <view class="lock-icon">🔒</view>
        <text class="lock-title">升级VIP解锁</text>
        <text class="lock-desc">查看详细薄弱点分析和个性化建议</text>
        <button class="unlock-btn" @click="handleUnlock">
          <text>立即解锁</text>
        </button>
      </view>
    </view>
    
    <!-- 薄弱点列表 -->
    <view v-else class="weak-points-list">
      <!-- 空状态 -->
      <view v-if="weakPoints.length === 0" class="empty-state">
        <text class="empty-icon">🎉</text>
        <text class="empty-text">太棒了！暂无明显薄弱点</text>
      </view>
      
      <!-- 薄弱点卡片 -->
      <view 
        v-for="(point, index) in weakPoints" 
        :key="index"
        class="weak-point-card"
      >
        <view class="card-header">
          <view class="type-badge" :style="{ backgroundColor: getTypeColor(point.type) }">
            <text>{{ point.typeName }}</text>
          </view>
          <view class="accuracy-info">
            <text class="accuracy-value" :class="getAccuracyClass(point.accuracy)">
              {{ point.accuracy }}%
            </text>
            <text class="accuracy-label">正确率</text>
          </view>
        </view>
        
        <view class="card-body">
          <view class="wrong-info">
            <text class="wrong-icon">❌</text>
            <text class="wrong-text">累计错题 {{ point.wrongCount }} 道</text>
          </view>
          
          <view class="suggestion-box">
            <text class="suggestion-icon">💡</text>
            <text class="suggestion-text">{{ point.suggestion }}</text>
          </view>
        </view>
        
        <view class="card-footer">
          <button class="practice-btn" @click="handlePractice(point.type)">
            <text class="btn-icon">📝</text>
            <text class="btn-text">专项练习</text>
          </button>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup lang="ts">
import type { WeakPoint } from '@/types/report'
import { TYPE_COLOR_MAP } from '@/types/report'

interface Props {
  weakPoints: WeakPoint[]
  isVip: boolean
}

const props = withDefaults(defineProps<Props>(), {
  weakPoints: () => [],
  isVip: false
})

const emit = defineEmits<{
  (e: 'unlock'): void
  (e: 'practice', type: string): void
}>()

// 获取题型颜色
const getTypeColor = (type: string): string => {
  return TYPE_COLOR_MAP[type] || '#666'
}

// 获取正确率样式类
const getAccuracyClass = (accuracy: number): string => {
  if (accuracy >= 80) return 'good'
  if (accuracy >= 60) return 'medium'
  return 'poor'
}

// 解锁VIP
const handleUnlock = () => {
  emit('unlock')
}

// 专项练习
const handlePractice = (type: string) => {
  emit('practice', type)
}
</script>

<style lang="scss" scoped>
.weak-point-analysis {
  background: #fff;
  border-radius: 16rpx;
  padding: 24rpx;
}

.section-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 24rpx;
}

.section-title {
  font-size: 28rpx;
  font-weight: 500;
  color: #333;
}

.vip-badge {
  display: flex;
  align-items: center;
  gap: 4rpx;
  padding: 4rpx 12rpx;
  background: linear-gradient(135deg, #ffd700 0%, #ffb800 100%);
  border-radius: 16rpx;
}

.vip-icon {
  font-size: 20rpx;
}

.vip-text {
  font-size: 20rpx;
  font-weight: 500;
  color: #8b4513;
}

/* 锁定状态 */
.locked-state {
  padding: 48rpx 24rpx;
}

.locked-content {
  display: flex;
  flex-direction: column;
  align-items: center;
  text-align: center;
}

.lock-icon {
  font-size: 64rpx;
  margin-bottom: 16rpx;
}

.lock-title {
  font-size: 32rpx;
  font-weight: 500;
  color: #333;
  margin-bottom: 8rpx;
}

.lock-desc {
  font-size: 26rpx;
  color: #999;
  margin-bottom: 24rpx;
}

.unlock-btn {
  padding: 16rpx 48rpx;
  background: linear-gradient(135deg, #ffd700 0%, #ffb800 100%);
  border-radius: 32rpx;
  border: none;
  
  text {
    font-size: 28rpx;
    font-weight: 500;
    color: #8b4513;
  }
}

/* 空状态 */
.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 48rpx 0;
}

.empty-icon {
  font-size: 64rpx;
  margin-bottom: 16rpx;
}

.empty-text {
  font-size: 28rpx;
  color: #666;
}

/* 薄弱点列表 */
.weak-points-list {
  display: flex;
  flex-direction: column;
  gap: 16rpx;
}

.weak-point-card {
  background: #f8f9fa;
  border-radius: 12rpx;
  padding: 20rpx;
}

.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 16rpx;
}

.type-badge {
  padding: 6rpx 16rpx;
  border-radius: 12rpx;
  
  text {
    font-size: 24rpx;
    font-weight: 500;
    color: #fff;
  }
}

.accuracy-info {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
}

.accuracy-value {
  font-size: 32rpx;
  font-weight: bold;
  
  &.good {
    color: #52c41a;
  }
  
  &.medium {
    color: #faad14;
  }
  
  &.poor {
    color: #ff4d4f;
  }
}

.accuracy-label {
  font-size: 20rpx;
  color: #999;
}

.card-body {
  margin-bottom: 16rpx;
}

.wrong-info {
  display: flex;
  align-items: center;
  gap: 8rpx;
  margin-bottom: 12rpx;
}

.wrong-icon {
  font-size: 24rpx;
}

.wrong-text {
  font-size: 24rpx;
  color: #666;
}

.suggestion-box {
  display: flex;
  align-items: flex-start;
  gap: 8rpx;
  padding: 12rpx;
  background: #fff;
  border-radius: 8rpx;
}

.suggestion-icon {
  font-size: 24rpx;
  flex-shrink: 0;
}

.suggestion-text {
  font-size: 24rpx;
  color: #666;
  line-height: 1.5;
}

.card-footer {
  display: flex;
  justify-content: flex-end;
}

.practice-btn {
  display: flex;
  align-items: center;
  gap: 8rpx;
  padding: 12rpx 24rpx;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 24rpx;
  border: none;
}

.btn-icon {
  font-size: 24rpx;
}

.btn-text {
  font-size: 24rpx;
  color: #fff;
}
</style>
