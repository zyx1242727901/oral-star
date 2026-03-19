<script setup lang="ts">
/**
 * 成就页
 * 展示12个勋章位的勋章墙，支持点击查看详情
 */
import { ref, onMounted, computed } from 'vue'
import { AchievementGrid, AchievementDetail } from '@/components/achievement'
import { getAchievements, getAchievementProgress, claimAchievementReward } from '@/api/achievement'
import type { Achievement, AchievementProgress } from '@/types/achievement'

// 页面状态
const loading = ref(true)
const error = ref('')

// 成就数据
const achievements = ref<Achievement[]>([])
const progressList = ref<AchievementProgress[]>([])

// 详情弹窗
const showDetail = ref(false)
const selectedAchievement = ref<Achievement | null>(null)
const selectedProgress = ref<AchievementProgress | null>(null)

// 当前孩子ID（实际应从store或路由获取）
const currentChildId = computed(() => {
  // 从本地存储或全局状态获取当前孩子ID
  const childId = uni.getStorageSync('currentChildId')
  return childId || 1
})

// 统计数据
const stats = computed(() => {
  const total = achievements.value.length
  const unlocked = progressList.value.filter(p => p.isCompleted).length
  const latestUnlock = progressList.value
    .filter(p => p.isCompleted && p.completedTime)
    .sort((a, b) => new Date(b.completedTime!).getTime() - new Date(a.completedTime!).getTime())[0]
  
  // 找到下一个即将解锁的成就
  const nextAchievement = achievements.value
    .map(a => {
      const progress = progressList.value.find(p => p.achievementId === a.id)
      if (progress?.isCompleted) return null
      return {
        achievement: a,
        progress: progress,
        percent: progress ? (progress.current / progress.target) * 100 : 0
      }
    })
    .filter(item => item !== null)
    .sort((a, b) => b!.percent - a!.percent)[0]
  
  return {
    total,
    unlocked,
    latestUnlock: latestUnlock ? achievements.value.find(a => a.id === latestUnlock.achievementId) : null,
    nextAchievement: nextAchievement?.achievement || null,
    nextProgress: nextAchievement?.progress || null
  }
})

// 获取成就数据
const fetchAchievements = async () => {
  try {
    loading.value = true
    error.value = ''
    
    // 并行获取成就列表和进度
    const [achievementList, progressData] = await Promise.all([
      getAchievements(currentChildId.value),
      getAchievementProgress(currentChildId.value)
    ])
    
    achievements.value = achievementList
    progressList.value = progressData
    
  } catch (err: any) {
    console.error('获取成就数据失败:', err)
    error.value = err.message || '获取成就数据失败'
  } finally {
    loading.value = false
  }
}

// 选择成就查看详情
const handleSelectAchievement = (achievement: Achievement, progress: AchievementProgress | null) => {
  selectedAchievement.value = achievement
  selectedProgress.value = progress
  showDetail.value = true
}

// 关闭详情弹窗
const handleCloseDetail = () => {
  showDetail.value = false
  selectedAchievement.value = null
  selectedProgress.value = null
}

// 领取奖励
const handleClaimReward = async (achievementId: number) => {
  try {
    await claimAchievementReward(achievementId)
    
    // 更新本地进度状态
    const progressIndex = progressList.value.findIndex(p => p.achievementId === achievementId)
    if (progressIndex !== -1) {
      progressList.value[progressIndex].isClaimed = true
    }
    
    // 更新选中的进度
    if (selectedProgress.value?.achievementId === achievementId) {
      selectedProgress.value = { ...selectedProgress.value, isClaimed: true }
    }
    
    uni.showToast({
      title: '领取成功',
      icon: 'success'
    })
    
  } catch (err: any) {
    console.error('领取奖励失败:', err)
    uni.showToast({
      title: err.message || '领取失败',
      icon: 'none'
    })
  }
}

// 返回上一页
const handleBack = () => {
  uni.navigateBack()
}

// 刷新数据
const handleRefresh = () => {
  fetchAchievements()
}

onMounted(() => {
  fetchAchievements()
})
</script>

<template>
  <view class="achievement-page">
    <!-- 导航栏 -->
    <view class="nav-bar">
      <view class="nav-back" @click="handleBack">
        <text class="back-icon">←</text>
      </view>
      <view class="nav-title">我的成就</view>
      <view class="nav-right" @click="handleRefresh">
        <text class="refresh-icon">🔄</text>
      </view>
    </view>
    
    <!-- 页面内容 -->
    <scroll-view class="page-content" scroll-y>
      <!-- 错误状态 -->
      <view v-if="error" class="error-container">
        <text class="error-icon">😢</text>
        <text class="error-text">{{ error }}</text>
        <button class="btn-retry" @click="fetchAchievements">重试</button>
      </view>
      
      <!-- 正常内容 -->
      <view v-else>
        <!-- 头部统计卡片 -->
        <view class="header-card">
          <view class="header-bg"></view>
          <view class="header-content">
            <view class="trophy-icon">🏆</view>
            <view class="header-info">
              <text class="header-title">成就殿堂</text>
              <text class="header-subtitle">
                已解锁 {{ stats.unlocked }}/{{ stats.total }} 个成就
              </text>
            </view>
          </view>
          
          <!-- 最近解锁 -->
          <view v-if="stats.latestUnlock" class="latest-unlock">
            <text class="latest-label">最近解锁</text>
            <view class="latest-content">
              <text class="latest-icon">{{ stats.latestUnlock.icon || '🏅' }}</text>
              <text class="latest-name">{{ stats.latestUnlock.title }}</text>
            </view>
          </view>
          
          <!-- 下一个目标 -->
          <view v-if="stats.nextAchievement && !loading" class="next-target">
            <text class="next-label">下一个目标</text>
            <view class="next-content">
              <text class="next-icon">{{ stats.nextAchievement.icon || '🎯' }}</text>
              <view class="next-info">
                <text class="next-name">{{ stats.nextAchievement.title }}</text>
                <view class="next-progress-bar">
                  <view 
                    class="next-progress-fill"
                    :style="{ 
                      width: stats.nextProgress 
                        ? Math.min(100, (stats.nextProgress.current / stats.nextAchievement.target) * 100) + '%' 
                        : '0%' 
                    }"
                  ></view>
                </view>
                <text class="next-progress-text">
                  {{ stats.nextProgress?.current || 0 }}/{{ stats.nextAchievement.target }}
                </text>
              </view>
            </view>
          </view>
        </view>
        
        <!-- 勋章网格 -->
        <view class="grid-section">
          <view class="section-header">
            <text class="section-title">勋章墙</text>
            <text class="section-subtitle">点击查看详情</text>
          </view>
          
          <AchievementGrid
            :achievements="achievements"
            :progress-list="progressList"
            :loading="loading"
            @select="handleSelectAchievement"
          />
        </view>
      </view>
    </scroll-view>
    
    <!-- 成就详情弹窗 -->
    <AchievementDetail
      :visible="showDetail"
      :achievement="selectedAchievement"
      :progress="selectedProgress"
      @close="handleCloseDetail"
      @claim="handleClaimReward"
    />
  </view>
</template>

<style lang="scss" scoped>
.achievement-page {
  min-height: 100vh;
  background: #f5f6fa;
}

/* 导航栏 */
.nav-bar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 88rpx;
  padding: 0 24rpx;
  padding-top: var(--status-bar-height, 44px);
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.nav-back,
.nav-right {
  width: 80rpx;
  height: 80rpx;
  display: flex;
  align-items: center;
  justify-content: center;
}

.back-icon {
  font-size: 40rpx;
  color: #fff;
}

.refresh-icon {
  font-size: 36rpx;
}

.nav-title {
  font-size: 36rpx;
  font-weight: bold;
  color: #fff;
}

/* 页面内容 */
.page-content {
  height: calc(100vh - 88rpx - var(--status-bar-height, 44px));
}

/* 错误状态 */
.error-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 120rpx 48rpx;
}

.error-icon {
  font-size: 80rpx;
  margin-bottom: 24rpx;
}

.error-text {
  font-size: 28rpx;
  color: #666;
  text-align: center;
  margin-bottom: 32rpx;
}

.btn-retry {
  width: 240rpx;
  height: 80rpx;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
  border: none;
  border-radius: 40rpx;
  font-size: 28rpx;
}

/* 头部卡片 */
.header-card {
  position: relative;
  margin: 24rpx;
  padding: 32rpx;
  background: #fff;
  border-radius: 24rpx;
  overflow: hidden;
  box-shadow: 0 8rpx 32rpx rgba(102, 126, 234, 0.15);
}

.header-bg {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 120rpx;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.header-content {
  position: relative;
  display: flex;
  align-items: center;
  margin-bottom: 24rpx;
  z-index: 1;
}

.trophy-icon {
  width: 100rpx;
  height: 100rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #ffd700 0%, #ffb700 100%);
  border-radius: 50%;
  font-size: 48rpx;
  box-shadow: 0 8rpx 24rpx rgba(255, 215, 0, 0.4);
  margin-right: 24rpx;
}

.header-info {
  display: flex;
  flex-direction: column;
}

.header-title {
  font-size: 36rpx;
  font-weight: bold;
  color: #fff;
  margin-bottom: 8rpx;
}

.header-subtitle {
  font-size: 26rpx;
  color: rgba(255, 255, 255, 0.9);
}

/* 最近解锁 */
.latest-unlock {
  padding: 20rpx 24rpx;
  background: linear-gradient(135deg, #fff9e6 0%, #fff3cc 100%);
  border-radius: 16rpx;
  margin-bottom: 16rpx;
}

.latest-label {
  font-size: 22rpx;
  color: #999;
  margin-bottom: 8rpx;
}

.latest-content {
  display: flex;
  align-items: center;
}

.latest-icon {
  font-size: 32rpx;
  margin-right: 12rpx;
}

.latest-name {
  font-size: 28rpx;
  color: #333;
  font-weight: 500;
}

/* 下一个目标 */
.next-target {
  padding: 20rpx 24rpx;
  background: #f8f9fa;
  border-radius: 16rpx;
}

.next-label {
  font-size: 22rpx;
  color: #999;
  margin-bottom: 8rpx;
}

.next-content {
  display: flex;
  align-items: center;
}

.next-icon {
  font-size: 32rpx;
  margin-right: 12rpx;
  filter: grayscale(50%);
}

.next-info {
  flex: 1;
}

.next-name {
  font-size: 26rpx;
  color: #333;
  margin-bottom: 8rpx;
}

.next-progress-bar {
  height: 12rpx;
  background: #e0e0e0;
  border-radius: 6rpx;
  overflow: hidden;
  margin-bottom: 4rpx;
}

.next-progress-fill {
  height: 100%;
  background: linear-gradient(90deg, #667eea 0%, #764ba2 100%);
  border-radius: 6rpx;
  transition: width 0.5s ease;
}

.next-progress-text {
  font-size: 20rpx;
  color: #999;
}

/* 勋章网格区域 */
.grid-section {
  margin: 0 24rpx 24rpx;
  padding: 24rpx;
  background: #fff;
  border-radius: 24rpx;
  box-shadow: 0 4rpx 16rpx rgba(0, 0, 0, 0.04);
}

.section-header {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  margin-bottom: 16rpx;
  padding: 0 8rpx;
}

.section-title {
  font-size: 32rpx;
  font-weight: bold;
  color: #333;
}

.section-subtitle {
  font-size: 24rpx;
  color: #999;
}
</style>
