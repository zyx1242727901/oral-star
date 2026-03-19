/**
 * 邀请好友页
 * 展示邀请码和邀请统计
 */
<template>
  <view class="invite-page">
    <!-- 导航栏 -->
    <view class="nav-bar">
      <view class="nav-back" @click="handleBack">
        <text class="back-icon">←</text>
      </view>
      <view class="nav-title">邀请好友</view>
      <view class="nav-right"></view>
    </view>
    
    <!-- 页面内容 -->
    <scroll-view class="page-content" scroll-y>
      <!-- 邀请码展示 -->
      <view class="invite-code-section">
        <view class="code-header">
          <text class="code-title">您的专属邀请码</text>
          <text class="code-desc">分享给好友，双方都有奖励</text>
        </view>
        <view class="code-display">
          <text class="code-text">{{ inviteStats.inviteCode || '加载中...' }}</text>
        </view>
        <view class="code-actions">
          <button class="action-btn copy-btn" @click="handleCopyCode">
            <text class="btn-icon">📋</text>
            <text class="btn-text">复制邀请码</text>
          </button>
          <button class="action-btn share-btn" @click="handleShare">
            <text class="btn-icon">📤</text>
            <text class="btn-text">分享给好友</text>
          </button>
        </view>
        <view class="poster-action">
          <button class="poster-btn" @click="showPoster = true">
            <text class="btn-icon">🖼️</text>
            <text class="btn-text">生成邀请海报</text>
          </button>
        </view>
      </view>
      
      <!-- 邀请统计 -->
      <view class="stats-section">
        <view class="section-header">
          <text class="section-title">邀请统计</text>
        </view>
        <view class="stats-grid">
          <view class="stat-item">
            <text class="stat-value">{{ inviteStats.invitedCount }}</text>
            <text class="stat-label">已邀请人数</text>
          </view>
          <view class="stat-item">
            <text class="stat-value">{{ inviteStats.rewardDays }}</text>
            <text class="stat-label">获得VIP天数</text>
          </view>
        </view>
      </view>
      
      <!-- 邀请规则 -->
      <view class="rules-section">
        <view class="section-header">
          <text class="section-title">邀请规则</text>
        </view>
        <view class="rules-list">
          <view 
            v-for="(rule, index) in inviteRules" 
            :key="index" 
            class="rule-item"
          >
            <view class="rule-icon">{{ rule.icon }}</view>
            <view class="rule-content">
              <text class="rule-title">{{ rule.title }}</text>
              <text class="rule-desc">{{ rule.content }}</text>
            </view>
          </view>
        </view>
      </view>
      
      <!-- 邀请记录 -->
      <view class="records-section">
        <view class="section-header">
          <text class="section-title">邀请记录</text>
        </view>
        <view v-if="records.length === 0" class="empty-records">
          <text class="empty-icon">📭</text>
          <text class="empty-text">暂无邀请记录</text>
          <text class="empty-hint">快去邀请好友吧</text>
        </view>
        <view v-else class="records-list">
          <view 
            v-for="record in records" 
            :key="record.id" 
            class="record-item"
          >
            <view class="record-avatar">{{ record.inviteeAvatar || '👤' }}</view>
            <view class="record-info">
              <text class="record-name">{{ record.inviteeNickname }}</text>
              <text class="record-time">{{ formatTime(record.inviteTime) }}</text>
            </view>
            <view class="record-reward">
              <text class="reward-text">+{{ record.rewardDays }}天</text>
            </view>
          </view>
        </view>
      </view>
      
      <!-- 常见问题 -->
      <view class="faq-section">
        <view class="section-header">
          <text class="section-title">常见问题</text>
        </view>
        <view class="faq-list">
          <view 
            v-for="(faq, index) in inviteFaq" 
            :key="index" 
            class="faq-item"
            @click="toggleFaq(index)"
          >
            <view class="faq-question">
              <text class="question-text">{{ faq.question }}</text>
              <text class="question-arrow" :class="{ expanded: expandedFaq === index }">›</text>
            </view>
            <view v-if="expandedFaq === index" class="faq-answer">
              <text>{{ faq.answer }}</text>
            </view>
          </view>
        </view>
      </view>
    </scroll-view>
    
    <!-- 邀请海报弹窗 -->
    <InvitePoster 
      v-model:visible="showPoster"
      :invite-code="inviteStats.inviteCode"
    />
  </view>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { onShareAppMessage } from '@dcloudio/uni-app'
import { getInviteStats, getInviteRecords } from '@/api/invite'
import type { InviteStats, InviteRecord } from '@/types/invite'
import { INVITE_RULES, INVITE_FAQ } from '@/types/invite'
import InvitePoster from '@/components/invite/InvitePoster.vue'

// 邀请统计
const inviteStats = reactive<InviteStats>({
  inviteCode: '',
  invitedCount: 0,
  rewardDays: 0,
  totalRewards: 0
})

// 邀请记录
const records = ref<InviteRecord[]>([])

// 邀请规则
const inviteRules = INVITE_RULES

// 常见问题
const inviteFaq = INVITE_FAQ

// 展开的FAQ索引
const expandedFaq = ref<number | null>(null)

// 海报弹窗状态
const showPoster = ref(false)

// 加载邀请统计
const loadInviteStats = async () => {
  try {
    const stats = await getInviteStats()
    inviteStats.inviteCode = stats.inviteCode
    inviteStats.invitedCount = stats.invitedCount
    inviteStats.rewardDays = stats.rewardDays
    inviteStats.totalRewards = stats.totalRewards
  } catch (err) {
    console.error('加载邀请统计失败:', err)
  }
}

// 加载邀请记录
const loadInviteRecords = async () => {
  try {
    const res = await getInviteRecords({ page: 1, pageSize: 10 })
    records.value = res.list
  } catch (err) {
    console.error('加载邀请记录失败:', err)
  }
}

// 复制邀请码
const handleCopyCode = () => {
  if (!inviteStats.inviteCode) {
    uni.showToast({
      title: '邀请码加载中',
      icon: 'none'
    })
    return
  }
  
  uni.setClipboardData({
    data: inviteStats.inviteCode,
    success: () => {
      uni.showToast({
        title: '复制成功',
        icon: 'success'
      })
    },
    fail: () => {
      uni.showToast({
        title: '复制失败',
        icon: 'none'
      })
    }
  })
}

// 分享给好友
const handleShare = () => {
  // #ifdef MP-WEIXIN
  // 微信小程序使用 button open-type="share" 触发分享
  // 这里只是提示
  uni.showToast({
    title: '请点击右上角分享',
    icon: 'none'
  })
  // #endif
  
  // #ifndef MP-WEIXIN
  // 其他平台复制邀请文案
  const shareText = `我在用口算星球帮孩子练口算，效果很好！使用我的邀请码 ${inviteStats.inviteCode} 注册，双方都能获得VIP奖励！`
  
  uni.setClipboardData({
    data: shareText,
    success: () => {
      uni.showToast({
        title: '邀请文案已复制',
        icon: 'success'
      })
    }
  })
  // #endif
}

// 格式化时间
const formatTime = (timeStr: string): string => {
  if (!timeStr) return ''
  const date = new Date(timeStr)
  const month = date.getMonth() + 1
  const day = date.getDate()
  return `${month}月${day}日`
}

// 切换FAQ展开状态
const toggleFaq = (index: number) => {
  if (expandedFaq.value === index) {
    expandedFaq.value = null
  } else {
    expandedFaq.value = index
  }
}

// 返回上一页
const handleBack = () => {
  uni.navigateBack()
}

onMounted(() => {
  loadInviteStats()
  loadInviteRecords()
})

// 配置分享
// #ifdef MP-WEIXIN
onShareAppMessage(() => {
  return {
    title: '口算星球 - 让孩子爱上口算',
    path: `/pages/index/index?inviteCode=${inviteStats.inviteCode}`,
    imageUrl: '/static/share-poster.png'
  }
})
// #endif
</script>

<style lang="scss" scoped>
.invite-page {
  min-height: 100vh;
  background: linear-gradient(180deg, #667eea 0%, #764ba2 30%, #f5f6fa 30%);
}

/* 导航栏 */
.nav-bar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 88rpx;
  padding: 0 24rpx;
  padding-top: var(--status-bar-height, 44px);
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

.nav-title {
  font-size: 36rpx;
  font-weight: bold;
  color: #fff;
}

/* 页面内容 */
.page-content {
  height: calc(100vh - 88rpx - var(--status-bar-height, 44px));
  padding: 24rpx;
}

/* 邀请码展示 */
.invite-code-section {
  background: #fff;
  border-radius: 24rpx;
  padding: 32rpx;
  margin-bottom: 24rpx;
  box-shadow: 0 8rpx 32rpx rgba(102, 126, 234, 0.2);
}

.code-header {
  text-align: center;
  margin-bottom: 24rpx;
}

.code-title {
  display: block;
  font-size: 32rpx;
  font-weight: bold;
  color: #333;
  margin-bottom: 8rpx;
}

.code-desc {
  font-size: 26rpx;
  color: #999;
}

.code-display {
  padding: 32rpx;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 16rpx;
  text-align: center;
  margin-bottom: 24rpx;
}

.code-text {
  font-size: 48rpx;
  font-weight: bold;
  color: #fff;
  letter-spacing: 8rpx;
}

.code-actions {
  display: flex;
  gap: 20rpx;
}

.action-btn {
  flex: 1;
  height: 80rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 40rpx;
  border: none;
  
  &.copy-btn {
    background: #f5f6fa;
    
    .btn-text {
      color: #666;
    }
  }
  
  &.share-btn {
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    
    .btn-text {
      color: #fff;
    }
  }
}

.btn-icon {
  font-size: 28rpx;
  margin-right: 8rpx;
}

.btn-text {
  font-size: 28rpx;
}

/* 海报按钮 */
.poster-action {
  margin-top: 20rpx;
}

.poster-btn {
  width: 100%;
  height: 80rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #ff6b6b 0%, #ee5a24 100%);
  border-radius: 40rpx;
  border: none;
  
  .btn-icon {
    font-size: 28rpx;
    margin-right: 8rpx;
  }
  
  .btn-text {
    font-size: 28rpx;
    color: #fff;
  }
}

/* 统计区域 */
.stats-section {
  background: #fff;
  border-radius: 24rpx;
  padding: 24rpx;
  margin-bottom: 24rpx;
}

.section-header {
  margin-bottom: 20rpx;
}

.section-title {
  font-size: 32rpx;
  font-weight: bold;
  color: #333;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 20rpx;
}

.stat-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 24rpx;
  background: linear-gradient(135deg, #f8f9ff 0%, #f0e8fe 100%);
  border-radius: 16rpx;
}

.stat-value {
  font-size: 48rpx;
  font-weight: bold;
  color: #667eea;
  margin-bottom: 8rpx;
}

.stat-label {
  font-size: 26rpx;
  color: #666;
}

/* 规则区域 */
.rules-section {
  background: #fff;
  border-radius: 24rpx;
  padding: 24rpx;
  margin-bottom: 24rpx;
}

.rules-list {
  display: flex;
  flex-direction: column;
  gap: 20rpx;
}

.rule-item {
  display: flex;
  align-items: flex-start;
  padding: 16rpx;
  background: #f8f9fa;
  border-radius: 12rpx;
}

.rule-icon {
  width: 48rpx;
  height: 48rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 28rpx;
  margin-right: 16rpx;
}

.rule-content {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.rule-title {
  font-size: 28rpx;
  font-weight: 500;
  color: #333;
  margin-bottom: 4rpx;
}

.rule-desc {
  font-size: 24rpx;
  color: #666;
  line-height: 1.5;
}

/* 记录区域 */
.records-section {
  background: #fff;
  border-radius: 24rpx;
  padding: 24rpx;
  margin-bottom: 24rpx;
}

.empty-records {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 48rpx;
}

.empty-icon {
  font-size: 64rpx;
  margin-bottom: 16rpx;
}

.empty-text {
  font-size: 28rpx;
  color: #666;
  margin-bottom: 8rpx;
}

.empty-hint {
  font-size: 24rpx;
  color: #999;
}

.records-list {
  display: flex;
  flex-direction: column;
  gap: 16rpx;
}

.record-item {
  display: flex;
  align-items: center;
  padding: 16rpx;
  background: #f8f9fa;
  border-radius: 12rpx;
}

.record-avatar {
  width: 64rpx;
  height: 64rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #e8f0fe;
  border-radius: 50%;
  font-size: 28rpx;
  margin-right: 16rpx;
}

.record-info {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.record-name {
  font-size: 28rpx;
  font-weight: 500;
  color: #333;
  margin-bottom: 4rpx;
}

.record-time {
  font-size: 24rpx;
  color: #999;
}

.record-reward {
  padding: 8rpx 16rpx;
  background: linear-gradient(135deg, #52c41a 0%, #73d13d 100%);
  border-radius: 16rpx;
}

.reward-text {
  font-size: 24rpx;
  font-weight: 500;
  color: #fff;
}

/* FAQ区域 */
.faq-section {
  background: #fff;
  border-radius: 24rpx;
  padding: 24rpx;
  margin-bottom: 24rpx;
}

.faq-list {
  display: flex;
  flex-direction: column;
}

.faq-item {
  border-bottom: 1rpx solid #f0f0f0;
  
  &:last-child {
    border-bottom: none;
  }
}

.faq-question {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 20rpx 0;
}

.question-text {
  flex: 1;
  font-size: 28rpx;
  color: #333;
}

.question-arrow {
  font-size: 32rpx;
  color: #999;
  transition: transform 0.3s ease;
  
  &.expanded {
    transform: rotate(90deg);
  }
}

.faq-answer {
  padding: 0 0 20rpx;
  
  text {
    font-size: 26rpx;
    color: #666;
    line-height: 1.6;
  }
}
</style>
