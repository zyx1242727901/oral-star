<script setup lang="ts">
/**
 * 成就网格组件
 * 3x4网格展示12个勋章位
 */
import { computed } from 'vue'
import type { Achievement, AchievementProgress } from '@/types/achievement'

interface Props {
  /** 成就列表 */
  achievements: Achievement[]
  /** 成就进度列表 */
  progressList: AchievementProgress[]
  /** 是否加载中 */
  loading?: boolean
}

const props = withDefaults(defineProps<Props>(), {
  loading: false
})

const emit = defineEmits<{
  (e: 'select', achievement: Achievement, progress: AchievementProgress | null): void
}>()

// 合并成就和进度数据
const achievementItems = computed(() => {
  return props.achievements.map(achievement => {
    const progress = props.progressList.find(p => p.achievementId === achievement.id)
    return {
      achievement,
      progress: progress || null,
      isUnlocked: progress?.isCompleted || false,
      progressPercent: progress ? Math.min(100, Math.round((progress.current / progress.target) * 100)) : 0
    }
  })
})

// 统计数据
const stats = computed(() => {
  const total = props.achievements.length
  const unlocked = achievementItems.value.filter(item => item.isUnlocked).length
  return { total, unlocked }
})

// 获取成就图标
const getAchievementIcon = (achievement: Achievement, isUnlocked: boolean): string => {
  if (achievement.icon) {
    return achievement.icon
  }
  // 根据类型返回默认图标
  const iconMap: Record<string, string> = {
    'practice_count': '📚',
    'correct_count': '✅',
    'streak_days': '🔥',
    'accuracy': '🎯',
    'speed': '⚡',
    'master_difficulty': '🏆',
    'complete_all': '👑'
  }
  return iconMap[achievement.type] || '🏅'
}

// 格式化完成时间
const formatCompletedTime = (time?: string): string => {
  if (!time) return ''
  const date = new Date(time)
  return `${date.getMonth() + 1}月${date.getDate()}日`
}

// 点击成就
const handleSelect = (item: typeof achievementItems.value[0]) => {
  emit('select', item.achievement, item.progress)
}
</script>

<template>
  <view class="achievement-grid">
    <!-- 统计区域 -->
    <view class="stats-section">
      <view class="stats-card">
        <view class="stats-icon">🏅</view>
        <view class="stats-info">
          <text class="stats-value">{{ stats.unlocked }}/{{ stats.total }}</text>
          <text class="stats-label">已解锁勋章</text>
        </view>
      </view>
    </view>
    
    <!-- 加载状态 -->
    <view v-if="loading" class="loading-grid">
      <view v-for="i in 12" :key="i" class="loading-item">
        <view class="loading-icon"></view>
        <view class="loading-text"></view>
      </view>
    </view>
    
    <!-- 勋章网格 -->
    <view v-else class="grid-container">
      <view 
        v-for="item in achievementItems" 
        :key="item.achievement.id"
        class="achievement-item"
        :class="{ unlocked: item.isUnlocked, locked: !item.isUnlocked }"
        @click="handleSelect(item)"
      >
        <!-- 勋章图标 -->
        <view class="achievement-icon-wrapper">
          <text class="achievement-icon">
            {{ getAchievementIcon(item.achievement, item.isUnlocked) }}
          </text>
          <!-- 未解锁遮罩 -->
          <view v-if="!item.isUnlocked" class="lock-overlay">
            <text class="lock-icon">🔒</text>
          </view>
          <!-- 进度环 -->
          <view v-if="!item.isUnlocked && item.progressPercent > 0" class="progress-ring">
            <view 
              class="progress-fill" 
              :style="{ '--progress': item.progressPercent + '%' }"
            ></view>
          </view>
        </view>
        
        <!-- 勋章名称 -->
        <text class="achievement-name">{{ item.achievement.title }}</text>
        
        <!-- 解锁日期或进度 -->
        <text v-if="item.isUnlocked" class="achievement-date">
          {{ formatCompletedTime(item.progress?.completedTime) }}
        </text>
        <text v-else class="achievement-progress">
          {{ item.progress?.current || 0 }}/{{ item.achievement.target }}
        </text>
      </view>
      
      <!-- 空位填充（确保3x4网格） -->
      <view 
        v-for="i in Math.max(0, 12 - achievementItems.length)" 
        :key="'empty-' + i"
        class="achievement-item empty"
      >
        <view class="achievement-icon-wrapper">
          <text class="achievement-icon">❓</text>
        </view>
        <text class="achievement-name">敬请期待</text>
      </view>
    </view>
  </view>
</template>

<style scoped lang="scss">
.achievement-grid {
  padding: 24rpx;
}

/* 统计区域 */
.stats-section {
  margin-bottom: 32rpx;
}

.stats-card {
  display: flex;
  align-items: center;
  padding: 24rpx 32rpx;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 24rpx;
  box-shadow: 0 8rpx 24rpx rgba(102, 126, 234, 0.3);
}

.stats-icon {
  font-size: 56rpx;
  margin-right: 24rpx;
}

.stats-info {
  display: flex;
  flex-direction: column;
}

.stats-value {
  font-size: 40rpx;
  font-weight: bold;
  color: #fff;
}

.stats-label {
  font-size: 24rpx;
  color: rgba(255, 255, 255, 0.8);
  margin-top: 4rpx;
}

/* 加载状态 */
.loading-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 24rpx;
}

.loading-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 24rpx 16rpx;
  background: #f5f5f5;
  border-radius: 16rpx;
  animation: pulse 1.5s ease-in-out infinite;
}

.loading-icon {
  width: 80rpx;
  height: 80rpx;
  background: #e0e0e0;
  border-radius: 50%;
  margin-bottom: 12rpx;
}

.loading-text {
  width: 60%;
  height: 24rpx;
  background: #e0e0e0;
  border-radius: 12rpx;
}

@keyframes pulse {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.5; }
}

/* 勋章网格 */
.grid-container {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 24rpx;
}

.achievement-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 24rpx 16rpx;
  background: #fff;
  border-radius: 20rpx;
  box-shadow: 0 4rpx 16rpx rgba(0, 0, 0, 0.06);
  transition: all 0.3s ease;
  
  &:active {
    transform: scale(0.95);
  }
  
  &.unlocked {
    background: linear-gradient(135deg, #fff9e6 0%, #fff3cc 100%);
    box-shadow: 0 4rpx 20rpx rgba(255, 193, 7, 0.2);
    
    .achievement-icon-wrapper {
      background: linear-gradient(135deg, #ffd700 0%, #ffb700 100%);
    }
  }
  
  &.locked {
    .achievement-icon-wrapper {
      background: #f0f0f0;
    }
    
    .achievement-icon {
      filter: grayscale(100%);
      opacity: 0.5;
    }
  }
  
  &.empty {
    background: #fafafa;
    opacity: 0.6;
    
    .achievement-icon-wrapper {
      background: #f0f0f0;
    }
  }
}

.achievement-icon-wrapper {
  position: relative;
  width: 100rpx;
  height: 100rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 50%;
  margin-bottom: 12rpx;
}

.achievement-icon {
  font-size: 48rpx;
}

.lock-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(0, 0, 0, 0.3);
  border-radius: 50%;
}

.lock-icon {
  font-size: 28rpx;
}

/* 进度环 */
.progress-ring {
  position: absolute;
  top: -4rpx;
  left: -4rpx;
  right: -4rpx;
  bottom: -4rpx;
  border-radius: 50%;
  background: conic-gradient(
    #667eea var(--progress, 0%),
    #e0e0e0 var(--progress, 0%)
  );
  mask: radial-gradient(
    farthest-side,
    transparent calc(100% - 6rpx),
    #fff calc(100% - 6rpx)
  );
  -webkit-mask: radial-gradient(
    farthest-side,
    transparent calc(100% - 6rpx),
    #fff calc(100% - 6rpx)
  );
}

.achievement-name {
  font-size: 24rpx;
  color: #333;
  text-align: center;
  line-height: 1.3;
  max-width: 100%;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.achievement-date {
  font-size: 20rpx;
  color: #f5a623;
  margin-top: 4rpx;
}

.achievement-progress {
  font-size: 20rpx;
  color: #999;
  margin-top: 4rpx;
}
</style>
