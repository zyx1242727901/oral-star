/**
 * 会员购买页
 * 展示会员权益和购买功能
 */
<template>
  <view class="vip-page">
    <!-- 导航栏 -->
    <view class="nav-bar">
      <view class="nav-back" @click="handleBack">
        <text class="back-icon">←</text>
      </view>
      <view class="nav-title">开通会员</view>
      <view class="nav-right"></view>
    </view>
    
    <!-- 页面内容 -->
    <scroll-view class="page-content" scroll-y>
      <!-- 已是会员提示 -->
      <view v-if="vipStatus.isVip" class="vip-status-card">
        <view class="vip-badge">
          <text class="badge-icon">👑</text>
          <text class="badge-text">永久会员</text>
        </view>
        <view class="vip-info">
          <text class="vip-title">您已是尊贵的永久会员</text>
          <text class="vip-desc">享受所有会员权益</text>
        </view>
      </view>
      
      <!-- 会员权益展示 -->
      <view class="benefits-section">
        <view class="section-header">
          <text class="section-title">会员专属权益</text>
        </view>
        <view class="benefits-grid">
          <view 
            v-for="benefit in benefits" 
            :key="benefit.title" 
            class="benefit-item"
          >
            <view class="benefit-icon">{{ benefit.icon }}</view>
            <view class="benefit-info">
              <text class="benefit-title">{{ benefit.title }}</text>
              <text class="benefit-desc">{{ benefit.description }}</text>
            </view>
          </view>
        </view>
      </view>
      
      <!-- 价格展示 -->
      <view v-if="!vipStatus.isVip" class="price-section">
        <view class="price-card">
          <view class="price-header">
            <text class="price-label">永久会员</text>
            <view class="price-tag">限时特惠</view>
          </view>
          <view class="price-content">
            <view class="price-main">
              <text class="price-symbol">¥</text>
              <text class="price-value">39.9</text>
            </view>
            <view class="price-original">
              <text class="original-label">原价</text>
              <text class="original-value">¥99</text>
            </view>
          </view>
          <view class="price-tips">
            <text class="tip-item">✓ 一次购买，永久使用</text>
            <text class="tip-item">✓ 无需续费，终身有效</text>
          </view>
        </view>
      </view>
      
      <!-- 用户评价 -->
      <view class="reviews-section">
        <view class="section-header">
          <text class="section-title">用户评价</text>
        </view>
        <view class="reviews-list">
          <view 
            v-for="(review, index) in reviews" 
            :key="index" 
            class="review-item"
          >
            <view class="review-header">
              <view class="review-avatar">{{ review.avatar }}</view>
              <view class="review-info">
                <text class="review-name">{{ review.name }}</text>
                <view class="review-stars">
                  <text v-for="i in 5" :key="i" class="star">⭐</text>
                </view>
              </view>
            </view>
            <text class="review-content">{{ review.content }}</text>
          </view>
        </view>
      </view>
      
      <!-- 底部占位 -->
      <view class="bottom-placeholder"></view>
    </scroll-view>
    
    <!-- 底部购买按钮 -->
    <view v-if="!vipStatus.isVip" class="bottom-bar">
      <view class="bottom-price">
        <text class="bottom-symbol">¥</text>
        <text class="bottom-value">39.9</text>
        <text class="bottom-original">¥99</text>
      </view>
      <button 
        class="buy-btn" 
        :class="{ loading: paying }"
        :disabled="paying"
        @click="handleBuy"
      >
        <text v-if="paying">支付中...</text>
        <text v-else>立即开通</text>
      </button>
    </view>
    
    <!-- 已是会员底部 -->
    <view v-else class="bottom-bar vip-bar">
      <view class="vip-bottom-info">
        <text class="vip-icon">👑</text>
        <text class="vip-text">已是会员，享受全部权益</text>
      </view>
    </view>
    
    <!-- 支付结果弹窗 -->
    <view v-if="payResult.show" class="modal-overlay">
      <view class="result-modal">
        <view class="result-icon">{{ payResult.success ? '🎉' : '😔' }}</view>
        <text class="result-title">{{ payResult.success ? '开通成功！' : '支付失败' }}</text>
        <text class="result-desc">{{ payResult.message }}</text>
        <button class="result-btn" @click="handleResultClose">
          {{ payResult.success ? '开始使用' : '重新支付' }}
        </button>
      </view>
    </view>
  </view>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { createPaymentOrder, getVipStatus, queryPaymentResult } from '@/api/payment'
import type { VipStatus, VipBenefit } from '@/types/payment'

// VIP 状态
const vipStatus = reactive<VipStatus>({
  isVip: false,
  type: undefined,
  expireTime: undefined
})

// 支付状态
const paying = ref(false)

// 支付结果弹窗
const payResult = reactive({
  show: false,
  success: false,
  message: ''
})

// 会员权益列表
const benefits: VipBenefit[] = [
  {
    icon: '👨‍👩‍👧‍👦',
    title: '多孩档案不限制',
    description: '支持添加多个孩子档案'
  },
  {
    icon: '📄',
    title: 'PDF无限生成',
    description: '不限次数生成练习题PDF'
  },
  {
    icon: '📊',
    title: '薄弱点分析',
    description: '智能分析孩子的薄弱知识点'
  },
  {
    icon: '📈',
    title: '详细周报',
    description: '每周生成详细的学习报告'
  },
  {
    icon: '🎓',
    title: '高年级题型',
    description: '解锁更多高年级数学题型'
  },
  {
    icon: '🎫',
    title: '补签卡每月发放',
    description: '每月赠送补签卡，不怕漏打卡'
  }
]

// 用户评价
const reviews = [
  {
    avatar: '👩',
    name: '小明妈妈',
    content: '孩子用了一个月，口算能力明显提升，每天练习10分钟，效果很好！'
  },
  {
    avatar: '👨',
    name: '小红爸爸',
    content: '薄弱点分析功能很实用，能精准定位孩子的问题，针对性练习效果更好。'
  },
  {
    avatar: '👩',
    name: '小华妈妈',
    content: '周报功能让我随时了解孩子的学习进度，非常贴心的设计！'
  }
]

// 加载 VIP 状态
const loadVipStatus = async () => {
  try {
    const status = await getVipStatus()
    vipStatus.isVip = status.isVip
    vipStatus.type = status.type
    vipStatus.expireTime = status.expireTime
  } catch (err) {
    console.error('获取VIP状态失败:', err)
  }
}

// 处理购买
const handleBuy = async () => {
  if (paying.value) return
  
  paying.value = true
  
  try {
    // 创建订单
    const orderRes = await createPaymentOrder({
      productId: 1 // 永久会员商品ID
    })
    
    if (!orderRes.success || !orderRes.paymentParams) {
      throw new Error(orderRes.message || '创建订单失败')
    }
    
    // 调起微信支付
    const payParams = orderRes.paymentParams
    
    // #ifdef MP-WEIXIN
    uni.requestPayment({
      provider: 'wxpay',
      timeStamp: payParams.timeStamp,
      nonceStr: payParams.nonceStr,
      package: payParams.package,
      signType: payParams.signType as 'MD5' | 'HMAC-SHA256' | 'RSA',
      paySign: payParams.paySign,
      success: async () => {
        // 支付成功，查询结果
        await handlePaySuccess(orderRes.orderId)
      },
      fail: (err: any) => {
        if (err.errMsg?.includes('cancel')) {
          // 用户取消支付
          uni.showToast({
            title: '已取消支付',
            icon: 'none'
          })
        } else {
          // 支付失败
          payResult.show = true
          payResult.success = false
          payResult.message = '支付失败，请重试'
        }
      },
      complete: () => {
        paying.value = false
      }
    })
    // #endif
    
    // #ifndef MP-WEIXIN
    // 非微信小程序环境，模拟支付成功
    await handlePaySuccess(orderRes.orderId)
    paying.value = false
    // #endif
    
  } catch (err: any) {
    console.error('购买失败:', err)
    paying.value = false
    uni.showToast({
      title: err.message || '购买失败，请重试',
      icon: 'none'
    })
  }
}

// 处理支付成功
const handlePaySuccess = async (orderId: string) => {
  try {
    // 查询支付结果
    const result = await queryPaymentResult(orderId)
    
    if (result.success && result.status === 'success') {
      // 支付成功
      payResult.show = true
      payResult.success = true
      payResult.message = '恭喜您成为永久会员，现在可以享受所有会员权益了！'
      
      // 刷新 VIP 状态
      await loadVipStatus()
    } else {
      // 支付失败
      payResult.show = true
      payResult.success = false
      payResult.message = result.message || '支付失败，请重试'
    }
  } catch (err) {
    console.error('查询支付结果失败:', err)
    payResult.show = true
    payResult.success = false
    payResult.message = '支付结果查询失败，请稍后查看会员状态'
  }
}

// 关闭结果弹窗
const handleResultClose = () => {
  payResult.show = false
  
  if (payResult.success) {
    // 支付成功，返回首页
    uni.switchTab({
      url: '/pages/index/index'
    })
  }
}

// 返回上一页
const handleBack = () => {
  uni.navigateBack()
}

onMounted(() => {
  loadVipStatus()
})
</script>

<style lang="scss" scoped>
.vip-page {
  min-height: 100vh;
  background: linear-gradient(180deg, #fff8e1 0%, #fff 30%);
}

/* 导航栏 */
.nav-bar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 88rpx;
  padding: 0 24rpx;
  padding-top: var(--status-bar-height, 44px);
  background: linear-gradient(135deg, #ffd54f 0%, #ffb300 100%);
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
  color: #333;
}

.nav-title {
  font-size: 36rpx;
  font-weight: bold;
  color: #333;
}

/* 页面内容 */
.page-content {
  height: calc(100vh - 88rpx - var(--status-bar-height, 44px) - 120rpx);
  padding: 24rpx;
}

/* VIP 状态卡片 */
.vip-status-card {
  display: flex;
  align-items: center;
  padding: 32rpx;
  background: linear-gradient(135deg, #ffd54f 0%, #ffb300 100%);
  border-radius: 24rpx;
  margin-bottom: 24rpx;
  box-shadow: 0 8rpx 24rpx rgba(255, 179, 0, 0.3);
}

.vip-badge {
  width: 100rpx;
  height: 100rpx;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  background: rgba(255, 255, 255, 0.3);
  border-radius: 50%;
  margin-right: 24rpx;
}

.badge-icon {
  font-size: 40rpx;
}

.badge-text {
  font-size: 20rpx;
  color: #333;
  margin-top: 4rpx;
}

.vip-info {
  display: flex;
  flex-direction: column;
}

.vip-title {
  font-size: 32rpx;
  font-weight: bold;
  color: #333;
  margin-bottom: 8rpx;
}

.vip-desc {
  font-size: 26rpx;
  color: #666;
}

/* 权益区域 */
.benefits-section {
  background: #fff;
  border-radius: 24rpx;
  padding: 24rpx;
  margin-bottom: 24rpx;
  box-shadow: 0 4rpx 16rpx rgba(0, 0, 0, 0.05);
}

.section-header {
  margin-bottom: 20rpx;
}

.section-title {
  font-size: 32rpx;
  font-weight: bold;
  color: #333;
}

.benefits-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 20rpx;
}

.benefit-item {
  display: flex;
  align-items: flex-start;
  padding: 20rpx;
  background: #fffbeb;
  border-radius: 16rpx;
}

.benefit-icon {
  width: 60rpx;
  height: 60rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 32rpx;
  margin-right: 12rpx;
}

.benefit-info {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.benefit-title {
  font-size: 26rpx;
  font-weight: 500;
  color: #333;
  margin-bottom: 4rpx;
}

.benefit-desc {
  font-size: 22rpx;
  color: #999;
}

/* 价格区域 */
.price-section {
  margin-bottom: 24rpx;
}

.price-card {
  background: linear-gradient(135deg, #fff8e1 0%, #ffe082 100%);
  border-radius: 24rpx;
  padding: 32rpx;
  border: 2rpx solid #ffd54f;
}

.price-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 20rpx;
}

.price-label {
  font-size: 32rpx;
  font-weight: bold;
  color: #333;
}

.price-tag {
  padding: 8rpx 16rpx;
  background: #ff5722;
  border-radius: 20rpx;
  font-size: 22rpx;
  color: #fff;
}

.price-content {
  display: flex;
  align-items: baseline;
  margin-bottom: 20rpx;
}

.price-main {
  display: flex;
  align-items: baseline;
  margin-right: 20rpx;
}

.price-symbol {
  font-size: 32rpx;
  font-weight: bold;
  color: #ff5722;
}

.price-value {
  font-size: 64rpx;
  font-weight: bold;
  color: #ff5722;
}

.price-original {
  display: flex;
  align-items: center;
}

.original-label {
  font-size: 24rpx;
  color: #999;
  margin-right: 8rpx;
}

.original-value {
  font-size: 28rpx;
  color: #999;
  text-decoration: line-through;
}

.price-tips {
  display: flex;
  flex-direction: column;
  gap: 8rpx;
}

.tip-item {
  font-size: 24rpx;
  color: #666;
}

/* 评价区域 */
.reviews-section {
  background: #fff;
  border-radius: 24rpx;
  padding: 24rpx;
  margin-bottom: 24rpx;
  box-shadow: 0 4rpx 16rpx rgba(0, 0, 0, 0.05);
}

.reviews-list {
  display: flex;
  flex-direction: column;
  gap: 20rpx;
}

.review-item {
  padding: 20rpx;
  background: #f8f9fa;
  border-radius: 16rpx;
}

.review-header {
  display: flex;
  align-items: center;
  margin-bottom: 12rpx;
}

.review-avatar {
  width: 60rpx;
  height: 60rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #e8f5e9;
  border-radius: 50%;
  font-size: 28rpx;
  margin-right: 12rpx;
}

.review-info {
  display: flex;
  flex-direction: column;
}

.review-name {
  font-size: 26rpx;
  font-weight: 500;
  color: #333;
}

.review-stars {
  display: flex;
  gap: 2rpx;
}

.star {
  font-size: 20rpx;
}

.review-content {
  font-size: 26rpx;
  color: #666;
  line-height: 1.6;
}

/* 底部占位 */
.bottom-placeholder {
  height: 40rpx;
}

/* 底部栏 */
.bottom-bar {
  position: fixed;
  left: 0;
  right: 0;
  bottom: 0;
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 120rpx;
  padding: 0 24rpx;
  padding-bottom: env(safe-area-inset-bottom);
  background: #fff;
  box-shadow: 0 -4rpx 16rpx rgba(0, 0, 0, 0.1);
}

.bottom-price {
  display: flex;
  align-items: baseline;
}

.bottom-symbol {
  font-size: 28rpx;
  font-weight: bold;
  color: #ff5722;
}

.bottom-value {
  font-size: 48rpx;
  font-weight: bold;
  color: #ff5722;
}

.bottom-original {
  font-size: 26rpx;
  color: #999;
  text-decoration: line-through;
  margin-left: 12rpx;
}

.buy-btn {
  min-width: 280rpx;
  height: 88rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #ffd54f 0%, #ffb300 100%);
  border-radius: 44rpx;
  border: none;
  
  text {
    font-size: 32rpx;
    font-weight: bold;
    color: #333;
  }
  
  &.loading {
    opacity: 0.7;
  }
  
  &:active {
    transform: scale(0.98);
  }
}

/* VIP 底部栏 */
.vip-bar {
  justify-content: center;
  background: linear-gradient(135deg, #ffd54f 0%, #ffb300 100%);
}

.vip-bottom-info {
  display: flex;
  align-items: center;
}

.vip-icon {
  font-size: 36rpx;
  margin-right: 12rpx;
}

.vip-text {
  font-size: 30rpx;
  font-weight: 500;
  color: #333;
}

/* 弹窗 */
.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
}

.result-modal {
  width: 560rpx;
  background: #fff;
  border-radius: 24rpx;
  padding: 48rpx 32rpx;
  display: flex;
  flex-direction: column;
  align-items: center;
}

.result-icon {
  font-size: 80rpx;
  margin-bottom: 24rpx;
}

.result-title {
  font-size: 36rpx;
  font-weight: bold;
  color: #333;
  margin-bottom: 16rpx;
}

.result-desc {
  font-size: 28rpx;
  color: #666;
  text-align: center;
  line-height: 1.6;
  margin-bottom: 32rpx;
}

.result-btn {
  width: 100%;
  height: 88rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #ffd54f 0%, #ffb300 100%);
  border-radius: 44rpx;
  border: none;
  font-size: 30rpx;
  font-weight: bold;
  color: #333;
}
</style>
