<template>
  <view class="child-home">
    <!-- 加载状态 -->
    <view class="loading-container" v-if="isLoading">
      <view class="loading-spinner"></view>
      <text class="loading-text">加载中...</text>
    </view>
    
    <!-- 错误状态 -->
    <view class="error-container" v-else-if="hasError">
      <text class="error-icon">😢</text>
      <text class="error-text">加载失败</text>
      <view class="retry-btn" @tap="loadHomeData">
        <text>重试</text>
      </view>
    </view>
    
    <!-- 主内容 -->
    <view class="main-content" v-else>
      <!-- 星球主视觉 -->
      <StarPlanet
        :name="childInfo?.name || '小朋友'"
        :avatarId="childInfo?.avatarId || 1"
        :level="stats.level"
        :medals="achievementsPreview"
      />
      
      <!-- 今日任务卡片 -->
      <TodayTask
        :completed="todayProgress.completed"
        :target="todayProgress.target"
        :isTargetReached="todayProgress.isTargetReached"
        @start="handleStartPractice"
      />
      
      <!-- 数据统计卡片 -->
      <StatsCard
        :streakDays="stats.streakDays"
        :totalCorrect="stats.totalCorrect"
        :level="stats.level"
        :exp="stats.exp"
        :expToNextLevel="stats.expToNextLevel"
      />
    </view>
    
    <!-- 底部导航 -->
    <view class="bottom-nav">
      <view class="nav-item active">
        <text class="nav-icon">🌍</text>
        <text class="nav-label">星球</text>
      </view>
      <view class="nav-item" @tap="goToAchievement">
        <text class="nav-icon">🏆</text>
        <text class="nav-label">成就</text>
      </view>
      <view class="nav-item" @tap="showPasswordModal">
        <text class="nav-icon">👨‍👩‍👧</text>
        <text class="nav-label">家长</text>
      </view>
    </view>
    
    <!-- 密码验证弹窗 -->
    <PasswordModal
      v-model:visible="passwordModalVisible"
      title="请输入家长密码"
      @confirm="handlePasswordConfirm"
      @cancel="handlePasswordCancel"
    />
  </view>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { getChildHomeData, type ChildHomeResponse } from '@/api/home'
import { verifyPassword } from '@/api/user'
import { StarPlanet, TodayTask, StatsCard } from '@/components/child'
import { PasswordModal } from '@/components/password'

// 加载状态
const isLoading = ref(true)
const hasError = ref(false)

// 孩子信息
const childInfo = ref<ChildHomeResponse['childInfo']>(null)

// 今日进度
const todayProgress = reactive({
  completed: 0,
  target: 10,
  isTargetReached: false
})

// 成就预览
const achievementsPreview = ref<ChildHomeResponse['achievementsPreview']>([])

// 统计数据
const stats = reactive({
  streakDays: 0,
  totalCorrect: 0,
  level: 1,
  exp: 0,
  expToNextLevel: 100
})

// 密码弹窗
const passwordModalVisible = ref(false)

// 加载首页数据
async function loadHomeData() {
  try {
    isLoading.value = true
    hasError.value = false
    
    const data = await getChildHomeData()
    
    // 更新孩子信息
    childInfo.value = data.childInfo
    
    // 更新今日进度
    todayProgress.completed = data.todayProgress.completed
    todayProgress.target = data.todayProgress.target
    todayProgress.isTargetReached = data.todayProgress.isTargetReached
    
    // 更新成就预览
    achievementsPreview.value = data.achievementsPreview
    
    // 更新统计数据
    stats.streakDays = data.stats.streakDays
    stats.totalCorrect = data.stats.totalCorrect
    stats.level = data.stats.level
    stats.exp = data.stats.exp
    stats.expToNextLevel = data.stats.expToNextLevel
    
  } catch (error) {
    console.error('加载首页数据失败:', error)
    hasError.value = true
  } finally {
    isLoading.value = false
  }
}

// 开始练习
function handleStartPractice() {
  uni.navigateTo({
    url: '/pages/answer/index'
  })
}

// 跳转成就页
function goToAchievement() {
  uni.navigateTo({
    url: '/pages/achievement/index'
  })
}

// 显示密码弹窗
function showPasswordModal() {
  passwordModalVisible.value = true
}

// 密码验证中状态
const isVerifying = ref(false)

// 密码确认
async function handlePasswordConfirm(password: string) {
  if (isVerifying.value) return
  
  try {
    isVerifying.value = true
    
    const result = await verifyPassword(password)
    
    if (result.success && result.verified) {
      passwordModalVisible.value = false
      // 返回家长模式
      uni.switchTab({
        url: '/pages/index/index'
      })
    } else {
      uni.showToast({
        title: '密码错误',
        icon: 'none'
      })
    }
  } catch (error) {
    console.error('密码验证失败:', error)
    uni.showToast({
      title: '验证失败，请重试',
      icon: 'none'
    })
  } finally {
    isVerifying.value = false
  }
}

// 密码取消
function handlePasswordCancel() {
  passwordModalVisible.value = false
}

onMounted(() => {
  loadHomeData()
})
</script>

<style lang="scss" scoped>
.child-home {
  min-height: 100vh;
  background: linear-gradient(180deg, #1a1a2e 0%, #16213e 100%);
  padding-bottom: calc(120rpx + env(safe-area-inset-bottom));
}

// 加载状态
.loading-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 100vh;
}

.loading-spinner {
  width: 60rpx;
  height: 60rpx;
  border: 4rpx solid rgba(255, 255, 255, 0.3);
  border-top-color: #fff;
  border-radius: 50%;
  animation: spin 1s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.loading-text {
  margin-top: 20rpx;
  font-size: 28rpx;
  color: rgba(255, 255, 255, 0.7);
}

// 错误状态
.error-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 100vh;
}

.error-icon {
  font-size: 80rpx;
}

.error-text {
  margin-top: 20rpx;
  font-size: 32rpx;
  color: rgba(255, 255, 255, 0.7);
}

.retry-btn {
  margin-top: 32rpx;
  padding: 16rpx 48rpx;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 32rpx;
  
  text {
    font-size: 28rpx;
    color: #fff;
  }
}

// 主内容
.main-content {
  padding-top: 20rpx;
}

// 底部导航
.bottom-nav {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  display: flex;
  justify-content: space-around;
  align-items: center;
  height: 120rpx;
  padding-bottom: env(safe-area-inset-bottom);
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(10px);
  border-top: 1rpx solid rgba(0, 0, 0, 0.05);
}

.nav-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8rpx;
  padding: 16rpx 32rpx;
  
  &.active {
    .nav-icon {
      transform: scale(1.1);
    }
    .nav-label {
      color: #667eea;
      font-weight: 500;
    }
  }
}

.nav-icon {
  font-size: 40rpx;
  transition: transform 0.2s;
}

.nav-label {
  font-size: 22rpx;
  color: #999;
}
</style>
