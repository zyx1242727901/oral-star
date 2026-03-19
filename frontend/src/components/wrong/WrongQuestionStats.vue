/**
 * 错题统计组件
 * 展示错题总数和各题型占比
 */
<template>
  <view class="wrong-stats">
    <!-- 总数展示 -->
    <view class="stats-header">
      <view class="total-count">
        <text class="count-value">{{ stats.totalCount }}</text>
        <text class="count-label">总错题数</text>
      </view>
    </view>
    
    <!-- 题型分布 -->
    <view class="type-distribution">
      <view class="distribution-title">题型分布</view>
      <view class="distribution-chart">
        <view 
          v-for="item in typeDistribution" 
          :key="item.type"
          class="chart-item"
        >
          <view class="chart-bar-wrapper">
            <view 
              class="chart-bar" 
              :style="{ height: `${item.percentage}%`, backgroundColor: item.color }"
            ></view>
          </view>
          <text class="chart-label">{{ item.label }}</text>
          <text class="chart-count">{{ item.count }}</text>
        </view>
      </view>
    </view>
    
    <!-- 7天趋势 -->
    <view v-if="stats.weeklyTrend && stats.weeklyTrend.length > 0" class="weekly-trend">
      <view class="trend-title">最近7天错题趋势</view>
      <view class="trend-chart">
        <view 
          v-for="(day, index) in stats.weeklyTrend" 
          :key="index"
          class="trend-item"
        >
          <view class="trend-bar-wrapper">
            <view 
              class="trend-bar" 
              :style="{ height: `${getTrendBarHeight(day.count)}%` }"
            ></view>
          </view>
          <text class="trend-date">{{ formatDate(day.date) }}</text>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import type { WrongQuestionStats } from '@/types/wrong'

interface Props {
  stats: WrongQuestionStats
}

const props = defineProps<Props>()

// 题型颜色映射
const TYPE_COLORS = {
  add: '#52c41a',
  subtract: '#1890ff',
  multiply: '#faad14',
  divide: '#722ed1',
  mixed: '#eb2f96'
}

// 题型标签映射
const TYPE_LABELS = {
  add: '加法',
  subtract: '减法',
  multiply: '乘法',
  divide: '除法',
  mixed: '混合'
}

// 计算题型分布数据
const typeDistribution = computed(() => {
  const types = ['add', 'subtract', 'multiply', 'divide', 'mixed'] as const
  const maxCount = Math.max(
    props.stats.addCount,
    props.stats.subtractCount,
    props.stats.multiplyCount,
    props.stats.divideCount,
    props.stats.mixedCount,
    1 // 避免除以0
  )
  
  return types.map(type => {
    const countKey = `${type}Count` as keyof WrongQuestionStats
    const count = (props.stats[countKey] as number) || 0
    return {
      type,
      label: TYPE_LABELS[type],
      count,
      percentage: maxCount > 0 ? (count / maxCount) * 100 : 0,
      color: TYPE_COLORS[type]
    }
  })
})

// 计算趋势柱状图高度
const getTrendBarHeight = (count: number): number => {
  if (!props.stats.weeklyTrend || props.stats.weeklyTrend.length === 0) return 0
  const maxCount = Math.max(...props.stats.weeklyTrend.map(d => d.count), 1)
  return (count / maxCount) * 100
}

// 格式化日期
const formatDate = (dateStr: string): string => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  return `${date.getMonth() + 1}/${date.getDate()}`
}
</script>

<style lang="scss" scoped>
.wrong-stats {
  padding: 24rpx;
}

/* 总数展示 */
.stats-header {
  display: flex;
  justify-content: center;
  margin-bottom: 32rpx;
}

.total-count {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 24rpx 48rpx;
  background: linear-gradient(135deg, #ff6b6b 0%, #ee5a5a 100%);
  border-radius: 16rpx;
}

.count-value {
  font-size: 56rpx;
  font-weight: bold;
  color: #fff;
}

.count-label {
  font-size: 24rpx;
  color: rgba(255, 255, 255, 0.9);
  margin-top: 8rpx;
}

/* 题型分布 */
.type-distribution {
  margin-bottom: 32rpx;
}

.distribution-title,
.trend-title {
  font-size: 28rpx;
  font-weight: 500;
  color: #333;
  margin-bottom: 16rpx;
}

.distribution-chart {
  display: flex;
  justify-content: space-between;
  align-items: flex-end;
  height: 200rpx;
  padding: 16rpx;
  background: #f8f9fa;
  border-radius: 12rpx;
}

.chart-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  flex: 1;
}

.chart-bar-wrapper {
  width: 40rpx;
  height: 120rpx;
  background: #e8e8e8;
  border-radius: 8rpx;
  display: flex;
  align-items: flex-end;
  overflow: hidden;
}

.chart-bar {
  width: 100%;
  border-radius: 8rpx;
  transition: height 0.3s ease;
  min-height: 4rpx;
}

.chart-label {
  font-size: 22rpx;
  color: #666;
  margin-top: 8rpx;
}

.chart-count {
  font-size: 24rpx;
  font-weight: 500;
  color: #333;
  margin-top: 4rpx;
}

/* 7天趋势 */
.weekly-trend {
  margin-top: 24rpx;
}

.trend-chart {
  display: flex;
  justify-content: space-between;
  align-items: flex-end;
  height: 160rpx;
  padding: 16rpx;
  background: #f8f9fa;
  border-radius: 12rpx;
}

.trend-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  flex: 1;
}

.trend-bar-wrapper {
  width: 32rpx;
  height: 100rpx;
  background: #e8e8e8;
  border-radius: 6rpx;
  display: flex;
  align-items: flex-end;
  overflow: hidden;
}

.trend-bar {
  width: 100%;
  background: linear-gradient(180deg, #667eea 0%, #764ba2 100%);
  border-radius: 6rpx;
  transition: height 0.3s ease;
  min-height: 4rpx;
}

.trend-date {
  font-size: 20rpx;
  color: #999;
  margin-top: 8rpx;
}
</style>
