/**
 * 本周报告弹窗
 * 展示周报数据和正确率趋势
 */
<template>
  <view v-if="visible" class="modal-overlay" @click="handleClose">
    <view class="modal-container" @click.stop>
      <!-- 弹窗头部 -->
      <view class="modal-header">
        <text class="modal-title">本周报告</text>
        <view class="close-btn" @click="handleClose">
          <text class="close-icon">×</text>
        </view>
      </view>
      
      <!-- 内容区域 -->
      <scroll-view class="modal-content" scroll-y>
        <!-- 加载状态 -->
        <view v-if="loading" class="loading-state">
          <text class="loading-text">加载中...</text>
        </view>
        
        <!-- 加载失败 -->
        <view v-else-if="loadError" class="error-state">
          <text class="error-icon">😢</text>
          <text class="error-text">加载失败</text>
          <view class="retry-btn" @click="loadData">
            <text>重试</text>
          </view>
        </view>
        
        <!-- 无数据状态 -->
        <view v-else-if="!report" class="empty-state">
          <text class="empty-icon">📊</text>
          <text class="empty-text">本周暂无练习记录</text>
          <text class="empty-hint">快去练习吧</text>
        </view>
        
        <!-- 周报内容 -->
        <view v-else class="report-content">
          <!-- 日期范围 -->
          <view class="date-range">
            <text>{{ formatDateRange(report.weekStart, report.weekEnd) }}</text>
          </view>
          
          <!-- 核心数据 -->
          <view class="stats-grid">
            <view class="stat-card">
              <text class="stat-value">{{ report.practiceDays }}</text>
              <text class="stat-label">练习天数</text>
            </view>
            <view class="stat-card">
              <text class="stat-value">{{ report.totalQuestions }}</text>
              <text class="stat-label">完成题数</text>
            </view>
            <view class="stat-card highlight">
              <text class="stat-value">{{ report.accuracy }}%</text>
              <text class="stat-label">平均正确率</text>
            </view>
          </view>
          
          <!-- 与上周对比（付费功能） -->
          <view v-if="report.weekComparison && isVip" class="comparison-section">
            <view class="section-header">
              <text class="section-title">与上周对比</text>
            </view>
            <view class="comparison-grid">
              <view class="comparison-item">
                <text class="comparison-label">练习天数</text>
                <text 
                  class="comparison-value"
                  :class="getChangeClass(report.weekComparison.practiceDaysChange)"
                >
                  {{ formatChange(report.weekComparison.practiceDaysChange) }}天
                </text>
              </view>
              <view class="comparison-item">
                <text class="comparison-label">完成题数</text>
                <text 
                  class="comparison-value"
                  :class="getChangeClass(report.weekComparison.questionsChange)"
                >
                  {{ formatChange(report.weekComparison.questionsChange) }}题
                </text>
              </view>
              <view class="comparison-item">
                <text class="comparison-label">正确率</text>
                <text 
                  class="comparison-value"
                  :class="getChangeClass(report.weekComparison.accuracyChange)"
                >
                  {{ formatChange(report.weekComparison.accuracyChange) }}%
                </text>
              </view>
            </view>
          </view>
          
          <!-- 正确率趋势图 -->
          <view class="chart-section">
            <AccuracyChart :trend-data="report.accuracyTrend || []" />
          </view>
          
          <!-- 薄弱点分析 -->
          <view class="weak-point-section">
            <WeakPointAnalysis 
              :weak-points="report.weakPoints || []"
              :is-vip="isVip"
              @unlock="handleUnlockVip"
              @practice="handleWeakPointPractice"
            />
          </view>
        </view>
      </scroll-view>
      
      <!-- 底部操作栏 -->
      <view class="modal-footer">
        <button class="share-btn" @click="handleShare">
          <text class="btn-icon">📤</text>
          <text class="btn-text">分享报告</text>
        </button>
      </view>
    </view>
  </view>
</template>

<script setup lang="ts">
import { ref, watch } from 'vue'
import { getWeeklyReport } from '@/api/report'
import type { WeeklyReport } from '@/types/report'
import AccuracyChart from './AccuracyChart.vue'
import WeakPointAnalysis from './WeakPointAnalysis.vue'

interface Props {
  visible: boolean
  childId: number
  isVip?: boolean
}

const props = withDefaults(defineProps<Props>(), {
  visible: false,
  childId: 0,
  isVip: false
})

const emit = defineEmits<{
  (e: 'update:visible', value: boolean): void
  (e: 'unlockVip'): void
  (e: 'practice', type: string): void
}>()

// 状态
const loading = ref(false)
const loadError = ref(false)
const report = ref<WeeklyReport | null>(null)

// 监听弹窗显示
watch(() => props.visible, (newVal) => {
  if (newVal && props.childId) {
    loadData()
  }
})

// 加载数据
const loadData = async () => {
  if (!props.childId) return
  
  loading.value = true
  loadError.value = false
  
  try {
    report.value = await getWeeklyReport(props.childId)
  } catch (err) {
    console.error('加载周报数据失败:', err)
    loadError.value = true
  } finally {
    loading.value = false
  }
}

// 格式化日期范围
const formatDateRange = (start: string, end: string): string => {
  if (!start || !end) return ''
  const startDate = new Date(start)
  const endDate = new Date(end)
  const startStr = `${startDate.getMonth() + 1}月${startDate.getDate()}日`
  const endStr = `${endDate.getMonth() + 1}月${endDate.getDate()}日`
  return `${startStr} - ${endStr}`
}

// 格式化变化值
const formatChange = (value: number): string => {
  if (value > 0) return `+${value}`
  return String(value)
}

// 获取变化值样式类
const getChangeClass = (value: number): string => {
  if (value > 0) return 'positive'
  if (value < 0) return 'negative'
  return 'neutral'
}

// 解锁VIP
const handleUnlockVip = () => {
  emit('unlockVip')
}

// 薄弱点专项练习
const handleWeakPointPractice = (type: string) => {
  emit('practice', type)
  emit('update:visible', false)
}

// 分享报告
const handleShare = () => {
  // #ifdef MP-WEIXIN
  uni.showToast({
    title: '请点击右上角分享',
    icon: 'none'
  })
  // #endif
  
  // #ifndef MP-WEIXIN
  uni.showToast({
    title: '分享功能开发中',
    icon: 'none'
  })
  // #endif
}

// 关闭弹窗
const handleClose = () => {
  emit('update:visible', false)
}
</script>

<style lang="scss" scoped>
.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: flex-end;
  z-index: 1000;
}

.modal-container {
  width: 100%;
  max-height: 85vh;
  background: #f5f6fa;
  border-radius: 32rpx 32rpx 0 0;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

/* 弹窗头部 */
.modal-header {
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  padding: 32rpx;
  background: #fff;
  border-bottom: 1rpx solid #f0f0f0;
}

.modal-title {
  font-size: 34rpx;
  font-weight: bold;
  color: #333;
}

.close-btn {
  position: absolute;
  right: 24rpx;
  top: 50%;
  transform: translateY(-50%);
  width: 56rpx;
  height: 56rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f5f5f5;
  border-radius: 50%;
}

.close-icon {
  font-size: 36rpx;
  color: #999;
}

/* 内容区域 */
.modal-content {
  flex: 1;
  overflow-y: auto;
  padding: 24rpx;
}

/* 加载状态 */
.loading-state,
.error-state,
.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 80rpx 0;
}

.loading-text {
  font-size: 28rpx;
  color: #999;
}

.error-icon,
.empty-icon {
  font-size: 64rpx;
  margin-bottom: 16rpx;
}

.error-text,
.empty-text {
  font-size: 28rpx;
  color: #666;
  margin-bottom: 8rpx;
}

.empty-hint {
  font-size: 24rpx;
  color: #999;
}

.retry-btn {
  margin-top: 16rpx;
  padding: 16rpx 48rpx;
  background: #667eea;
  border-radius: 32rpx;
  
  text {
    font-size: 28rpx;
    color: #fff;
  }
}

/* 周报内容 */
.report-content {
  display: flex;
  flex-direction: column;
  gap: 24rpx;
}

/* 日期范围 */
.date-range {
  text-align: center;
  
  text {
    font-size: 26rpx;
    color: #666;
  }
}

/* 核心数据 */
.stats-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 16rpx;
}

.stat-card {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 24rpx 16rpx;
  background: #fff;
  border-radius: 16rpx;
  
  &.highlight {
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    
    .stat-value,
    .stat-label {
      color: #fff;
    }
  }
}

.stat-value {
  font-size: 40rpx;
  font-weight: bold;
  color: #333;
  margin-bottom: 8rpx;
}

.stat-label {
  font-size: 22rpx;
  color: #666;
}

/* 与上周对比 */
.comparison-section {
  background: #fff;
  border-radius: 16rpx;
  padding: 24rpx;
}

.section-header {
  margin-bottom: 16rpx;
}

.section-title {
  font-size: 28rpx;
  font-weight: 500;
  color: #333;
}

.comparison-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 16rpx;
}

.comparison-item {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.comparison-label {
  font-size: 22rpx;
  color: #999;
  margin-bottom: 8rpx;
}

.comparison-value {
  font-size: 28rpx;
  font-weight: 500;
  
  &.positive {
    color: #52c41a;
  }
  
  &.negative {
    color: #ff4d4f;
  }
  
  &.neutral {
    color: #666;
  }
}

/* 图表区域 */
.chart-section {
  margin-top: 8rpx;
}

/* 薄弱点区域 */
.weak-point-section {
  margin-top: 8rpx;
}

/* 底部操作栏 */
.modal-footer {
  padding: 24rpx;
  background: #fff;
  border-top: 1rpx solid #f0f0f0;
}

.share-btn {
  width: 100%;
  height: 88rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 44rpx;
  border: none;
}

.btn-icon {
  font-size: 32rpx;
  margin-right: 8rpx;
}

.btn-text {
  font-size: 30rpx;
  color: #fff;
}
</style>
