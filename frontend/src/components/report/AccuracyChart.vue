/**
 * 正确率趋势图组件
 * 展示7天正确率折线图
 */
<template>
  <view class="accuracy-chart">
    <view class="chart-header">
      <text class="chart-title">正确率趋势</text>
      <text class="chart-subtitle">最近7天</text>
    </view>
    
    <!-- 图表区域 -->
    <view class="chart-container">
      <!-- Y轴刻度 -->
      <view class="y-axis">
        <text class="y-label">100%</text>
        <text class="y-label">75%</text>
        <text class="y-label">50%</text>
        <text class="y-label">25%</text>
        <text class="y-label">0%</text>
      </view>
      
      <!-- 图表主体 -->
      <view class="chart-body">
        <!-- 网格线 -->
        <view class="grid-lines">
          <view class="grid-line" v-for="i in 5" :key="i"></view>
        </view>
        
        <!-- 折线图 -->
        <view class="line-chart">
          <!-- 数据点和连线 -->
          <view class="data-points">
            <view 
              v-for="(item, index) in trendData" 
              :key="index"
              class="point-wrapper"
              :style="{ left: `${getPointX(index)}%` }"
            >
              <!-- 连接线 -->
              <view 
                v-if="index < trendData.length - 1"
                class="line-segment"
                :style="getLineStyle(index)"
              ></view>
              
              <!-- 数据点 -->
              <view 
                class="data-point"
                :style="{ bottom: `${item.accuracy}%` }"
                @click="handlePointClick(item)"
              >
                <view class="point-dot"></view>
                <view class="point-tooltip" v-if="selectedIndex === index">
                  <text>{{ item.accuracy }}%</text>
                  <text class="tooltip-count">{{ item.questionCount }}题</text>
                </view>
              </view>
            </view>
          </view>
          
          <!-- 填充区域 -->
          <view class="area-fill" :style="getAreaStyle()"></view>
        </view>
        
        <!-- X轴日期 -->
        <view class="x-axis">
          <text 
            v-for="(item, index) in trendData" 
            :key="index"
            class="x-label"
          >
            {{ formatDate(item.date) }}
          </text>
        </view>
      </view>
    </view>
    
    <!-- 空状态 -->
    <view v-if="trendData.length === 0" class="empty-state">
      <text class="empty-text">暂无数据</text>
    </view>
  </view>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import type { DailyAccuracy } from '@/types/report'

interface Props {
  trendData: DailyAccuracy[]
}

const props = withDefaults(defineProps<Props>(), {
  trendData: () => []
})

// 选中的数据点索引
const selectedIndex = ref<number | null>(null)

// 计算数据点X坐标百分比
const getPointX = (index: number): number => {
  const total = props.trendData.length
  if (total <= 1) return 50
  return (index / (total - 1)) * 100
}

// 计算连接线样式
const getLineStyle = (index: number) => {
  if (index >= props.trendData.length - 1) return {}
  
  const current = props.trendData[index]
  const next = props.trendData[index + 1]
  
  const x1 = 0
  const y1 = 100 - current.accuracy
  const x2 = 100 / (props.trendData.length - 1)
  const y2 = 100 - next.accuracy
  
  const length = Math.sqrt(Math.pow(x2 - x1, 2) + Math.pow(y2 - y1, 2))
  const angle = Math.atan2(y2 - y1, x2 - x1) * (180 / Math.PI)
  
  return {
    width: `${length}%`,
    transform: `rotate(${angle}deg)`,
    bottom: `${current.accuracy}%`
  }
}

// 计算填充区域样式
const getAreaStyle = () => {
  if (props.trendData.length === 0) return {}
  
  const points = props.trendData.map((item, index) => {
    const x = getPointX(index)
    const y = 100 - item.accuracy
    return `${x}% ${y}%`
  })
  
  // 添加底部点闭合区域
  const bottomPoints = [
    `100% 100%`,
    `0% 100%`
  ]
  
  return {
    clipPath: `polygon(${points.join(', ')}, ${bottomPoints.join(', ')})`
  }
}

// 格式化日期
const formatDate = (dateStr: string): string => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  return `${date.getMonth() + 1}/${date.getDate()}`
}

// 点击数据点
const handlePointClick = (item: DailyAccuracy) => {
  const index = props.trendData.indexOf(item)
  if (selectedIndex.value === index) {
    selectedIndex.value = null
  } else {
    selectedIndex.value = index
  }
}
</script>

<style lang="scss" scoped>
.accuracy-chart {
  background: #fff;
  border-radius: 16rpx;
  padding: 24rpx;
}

.chart-header {
  display: flex;
  align-items: baseline;
  gap: 12rpx;
  margin-bottom: 24rpx;
}

.chart-title {
  font-size: 28rpx;
  font-weight: 500;
  color: #333;
}

.chart-subtitle {
  font-size: 22rpx;
  color: #999;
}

.chart-container {
  display: flex;
  height: 300rpx;
}

/* Y轴 */
.y-axis {
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  padding-right: 16rpx;
  width: 60rpx;
}

.y-label {
  font-size: 20rpx;
  color: #999;
  text-align: right;
}

/* 图表主体 */
.chart-body {
  flex: 1;
  position: relative;
  display: flex;
  flex-direction: column;
}

/* 网格线 */
.grid-lines {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 40rpx;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
}

.grid-line {
  height: 1rpx;
  background: #f0f0f0;
}

/* 折线图 */
.line-chart {
  flex: 1;
  position: relative;
  margin-bottom: 40rpx;
}

.data-points {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
}

.point-wrapper {
  position: absolute;
  height: 100%;
}

.data-point {
  position: absolute;
  transform: translateX(-50%);
  z-index: 2;
}

.point-dot {
  width: 16rpx;
  height: 16rpx;
  background: #667eea;
  border: 4rpx solid #fff;
  border-radius: 50%;
  box-shadow: 0 2rpx 8rpx rgba(102, 126, 234, 0.3);
}

.point-tooltip {
  position: absolute;
  bottom: 100%;
  left: 50%;
  transform: translateX(-50%);
  background: #333;
  color: #fff;
  padding: 8rpx 16rpx;
  border-radius: 8rpx;
  white-space: nowrap;
  margin-bottom: 8rpx;
  display: flex;
  flex-direction: column;
  align-items: center;
  
  text {
    font-size: 22rpx;
  }
  
  .tooltip-count {
    font-size: 18rpx;
    color: rgba(255, 255, 255, 0.7);
  }
  
  &::after {
    content: '';
    position: absolute;
    top: 100%;
    left: 50%;
    transform: translateX(-50%);
    border: 8rpx solid transparent;
    border-top-color: #333;
  }
}

.line-segment {
  position: absolute;
  height: 4rpx;
  background: linear-gradient(90deg, #667eea 0%, #764ba2 100%);
  transform-origin: left center;
  z-index: 1;
}

.area-fill {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: linear-gradient(180deg, rgba(102, 126, 234, 0.2) 0%, rgba(102, 126, 234, 0) 100%);
}

/* X轴 */
.x-axis {
  display: flex;
  justify-content: space-between;
  height: 40rpx;
  align-items: center;
}

.x-label {
  font-size: 20rpx;
  color: #999;
}

/* 空状态 */
.empty-state {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 200rpx;
}

.empty-text {
  font-size: 26rpx;
  color: #999;
}
</style>
