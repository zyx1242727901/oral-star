<script setup lang="ts">
/**
 * 纸质练习录入页
 * 录入纸质练习的成绩
 */
import { ref, reactive, computed, onMounted } from 'vue'
import { submitPaper, getTodayPaperStatus } from '@/api/paper'
import type { PaperSubmitRequest } from '@/types/paper'

// 用户信息
const currentChildId = ref(1)

// 页面状态
const loading = ref(false)
const hasSubmittedToday = ref(false)
const submittedRecord = ref<any>(null)

// 表单数据
const form = reactive({
  totalCount: '',
  correctCount: '',
  operations: ['add', 'sub'] as string[]
})

// 表单错误
const errors = reactive({
  totalCount: '',
  correctCount: '',
  operations: ''
})

// 提交结果
const submitResult = ref<{
  show: boolean
  success: boolean
  expGained: number
  accuracy: number
} | null>(null)

// 确认弹窗
const confirmModal = ref<{
  show: boolean
  title: string
  content: string
  onConfirm: () => void
} | null>(null)

// 题型选项
const operationOptions = [
  { value: 'add', label: '加法', icon: '➕' },
  { value: 'sub', label: '减法', icon: '➖' },
  { value: 'mul', label: '乘法', icon: '✖️' },
  { value: 'div', label: '除法', icon: '➗' }
]

// 正确率
const accuracy = computed(() => {
  const total = parseInt(form.totalCount) || 0
  const correct = parseInt(form.correctCount) || 0
  if (total === 0) return 0
  return Math.round((correct / total) * 100)
})

// 加载今日状态
const loadTodayStatus = async () => {
  try {
    const childId = uni.getStorageSync('currentChildId')
    if (childId) {
      currentChildId.value = childId
    }
    
    const status = await getTodayPaperStatus(currentChildId.value)
    hasSubmittedToday.value = status.hasSubmitted
    if (status.record) {
      submittedRecord.value = status.record
    }
  } catch (err) {
    console.error('加载今日状态失败:', err)
  }
}

// 切换题型选择
const toggleOperation = (value: string) => {
  const index = form.operations.indexOf(value)
  if (index === -1) {
    form.operations.push(value)
  } else if (form.operations.length > 1) {
    form.operations.splice(index, 1)
  } else {
    uni.showToast({
      title: '至少选择一种题型',
      icon: 'none'
    })
  }
  errors.operations = ''
}

// 验证表单
const validateForm = (): boolean => {
  let valid = true
  
  // 验证总题数
  const total = parseInt(form.totalCount)
  if (!form.totalCount || isNaN(total) || total <= 0) {
    errors.totalCount = '请输入有效的总题数'
    valid = false
  } else if (total > 500) {
    errors.totalCount = '总题数不能超过500'
    valid = false
  } else {
    errors.totalCount = ''
  }
  
  // 验证正确题数
  const correct = parseInt(form.correctCount)
  if (!form.correctCount || isNaN(correct) || correct < 0) {
    errors.correctCount = '请输入有效的正确题数'
    valid = false
  } else if (correct > total) {
    errors.correctCount = '正确题数不能大于总题数'
    valid = false
  } else {
    errors.correctCount = ''
  }
  
  // 验证题型
  if (form.operations.length === 0) {
    errors.operations = '请至少选择一种题型'
    valid = false
  } else {
    errors.operations = ''
  }
  
  return valid
}

// 处理提交
const handleSubmit = async () => {
  if (!validateForm()) {
    return
  }
  
  const total = parseInt(form.totalCount)
  const correct = parseInt(form.correctCount)
  
  // 总题数超过150题弹窗确认
  if (total > 150) {
    confirmModal.value = {
      show: true,
      title: '确认提交',
      content: `您录入的总题数为 ${total} 题，确定要提交吗？`,
      onConfirm: () => {
        confirmModal.value = null
        checkAccuracyAndSubmit(total, correct)
      }
    }
    return
  }
  
  checkAccuracyAndSubmit(total, correct)
}

// 检查正确率并提交
const checkAccuracyAndSubmit = (total: number, correct: number) => {
  // 正确率100%弹窗确认
  if (correct === total && total > 0) {
    confirmModal.value = {
      show: true,
      title: '确认提交',
      content: '您的正确率为 100%，太棒了！确定要提交吗？',
      onConfirm: () => {
        confirmModal.value = null
        doSubmit()
      }
    }
    return
  }
  
  doSubmit()
}

// 执行提交
const doSubmit = async () => {
  loading.value = true
  
  try {
    const data: PaperSubmitRequest = {
      childId: currentChildId.value,
      totalCount: parseInt(form.totalCount),
      correctCount: parseInt(form.correctCount),
      operations: form.operations
    }
    
    const response = await submitPaper(data)
    
    if (response.success) {
      submitResult.value = {
        show: true,
        success: true,
        expGained: response.expGained || 0,
        accuracy: response.accuracy || accuracy.value
      }
      hasSubmittedToday.value = true
    } else {
      uni.showToast({
        title: response.message || '录入失败，请重试',
        icon: 'none'
      })
    }
  } catch (err: any) {
    console.error('提交失败:', err)
    uni.showToast({
      title: err.message || '录入失败，请重试',
      icon: 'none'
    })
  } finally {
    loading.value = false
  }
}

// 关闭结果弹窗并返回首页
const handleResultClose = () => {
  submitResult.value = null
  uni.switchTab({
    url: '/pages/index/index'
  })
}

// 关闭确认弹窗
const handleConfirmCancel = () => {
  confirmModal.value = null
}

// 返回上一页
const handleBack = () => {
  uni.navigateBack()
}

onMounted(() => {
  loadTodayStatus()
})
</script>

<template>
  <view class="paper-page">
    <!-- 导航栏 -->
    <view class="nav-bar">
      <view class="nav-back" @click="handleBack">
        <text class="back-icon">←</text>
      </view>
      <view class="nav-title">纸质练习录入</view>
      <view class="nav-right"></view>
    </view>
    
    <!-- 页面内容 -->
    <scroll-view class="page-content" scroll-y>
      <!-- 今日已录入提示 -->
      <view v-if="hasSubmittedToday" class="submitted-notice">
        <view class="notice-icon">✅</view>
        <view class="notice-content">
          <text class="notice-title">今日已录入</text>
          <text class="notice-desc">每天只能录入一次纸质练习</text>
          <view v-if="submittedRecord" class="notice-record">
            <text>总题数：{{ submittedRecord.totalCount }} 题</text>
            <text>正确：{{ submittedRecord.correctCount }} 题</text>
            <text>正确率：{{ Math.round(submittedRecord.correctCount / submittedRecord.totalCount * 100) }}%</text>
          </view>
        </view>
      </view>
      
      <!-- 录入表单 -->
      <view v-else class="form-section">
        <!-- 头部说明 -->
        <view class="form-header">
          <view class="header-icon">📝</view>
          <view class="header-info">
            <text class="header-title">录入纸质练习成绩</text>
            <text class="header-desc">每天只能录入一次，录入后不可修改</text>
          </view>
        </view>
        
        <!-- 总题数 -->
        <view class="form-item">
          <view class="form-label">
            <text class="label-text">总题数</text>
            <text class="label-required">*</text>
          </view>
          <view class="form-input-wrapper" :class="{ error: errors.totalCount }">
            <input
              v-model="form.totalCount"
              type="number"
              class="form-input"
              placeholder="请输入总题数"
              @input="errors.totalCount = ''"
            />
            <text class="input-suffix">题</text>
          </view>
          <text v-if="errors.totalCount" class="form-error">{{ errors.totalCount }}</text>
        </view>
        
        <!-- 正确题数 -->
        <view class="form-item">
          <view class="form-label">
            <text class="label-text">正确题数</text>
            <text class="label-required">*</text>
          </view>
          <view class="form-input-wrapper" :class="{ error: errors.correctCount }">
            <input
              v-model="form.correctCount"
              type="number"
              class="form-input"
              placeholder="请输入正确题数"
              @input="errors.correctCount = ''"
            />
            <text class="input-suffix">题</text>
          </view>
          <text v-if="errors.correctCount" class="form-error">{{ errors.correctCount }}</text>
        </view>
        
        <!-- 正确率预览 -->
        <view v-if="form.totalCount && form.correctCount" class="accuracy-preview">
          <text class="accuracy-label">正确率：</text>
          <text class="accuracy-value" :class="{ perfect: accuracy === 100 }">{{ accuracy }}%</text>
        </view>
        
        <!-- 题型选择 -->
        <view class="form-item">
          <view class="form-label">
            <text class="label-text">题型</text>
            <text class="label-required">*</text>
          </view>
          <view class="operation-grid">
            <view
              v-for="op in operationOptions"
              :key="op.value"
              class="operation-item"
              :class="{ selected: form.operations.includes(op.value) }"
              @click="toggleOperation(op.value)"
            >
              <text class="op-icon">{{ op.icon }}</text>
              <text class="op-label">{{ op.label }}</text>
            </view>
          </view>
          <text v-if="errors.operations" class="form-error">{{ errors.operations }}</text>
        </view>
        
        <!-- 提交按钮 -->
        <view class="submit-section">
          <button
            class="submit-btn"
            :class="{ loading: loading }"
            :disabled="loading"
            @click="handleSubmit"
          >
            <text v-if="loading">提交中...</text>
            <text v-else>提交录入</text>
          </button>
        </view>
        
        <!-- 提示信息 -->
        <view class="tips-section">
          <view class="tip-item">
            <text class="tip-icon">💡</text>
            <text class="tip-text">录入成功后将获得经验值奖励</text>
          </view>
          <view class="tip-item">
            <text class="tip-icon">📅</text>
            <text class="tip-text">录入成功后将完成今日打卡</text>
          </view>
        </view>
      </view>
    </scroll-view>
    
    <!-- 确认弹窗 -->
    <view v-if="confirmModal?.show" class="modal-overlay" @click="handleConfirmCancel">
      <view class="modal-content" @click.stop>
        <view class="modal-header">
          <text class="modal-title">{{ confirmModal.title }}</text>
        </view>
        <view class="modal-body">
          <text class="modal-text">{{ confirmModal.content }}</text>
        </view>
        <view class="modal-footer">
          <button class="modal-btn cancel" @click="handleConfirmCancel">取消</button>
          <button class="modal-btn confirm" @click="confirmModal.onConfirm">确定</button>
        </view>
      </view>
    </view>
    
    <!-- 结果弹窗 -->
    <view v-if="submitResult?.show" class="modal-overlay">
      <view class="result-modal">
        <view class="result-icon">🎉</view>
        <text class="result-title">录入成功！</text>
        <view class="result-stats">
          <view class="stat-item">
            <text class="stat-value">+{{ submitResult.expGained }}</text>
            <text class="stat-label">经验值</text>
          </view>
          <view class="stat-item">
            <text class="stat-value">{{ submitResult.accuracy }}%</text>
            <text class="stat-label">正确率</text>
          </view>
        </view>
        <view class="result-badge">
          <text class="badge-icon">✅</text>
          <text class="badge-text">今日打卡完成</text>
        </view>
        <button class="result-btn" @click="handleResultClose">返回首页</button>
      </view>
    </view>
  </view>
</template>

<style lang="scss" scoped>
.paper-page {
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

/* 已录入提示 */
.submitted-notice {
  display: flex;
  align-items: flex-start;
  padding: 32rpx;
  background: linear-gradient(135deg, #e8f5e9 0%, #c8e6c9 100%);
  border-radius: 20rpx;
  margin-bottom: 24rpx;
}

.notice-icon {
  font-size: 48rpx;
  margin-right: 20rpx;
}

.notice-content {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.notice-title {
  font-size: 32rpx;
  font-weight: bold;
  color: #2e7d32;
  margin-bottom: 8rpx;
}

.notice-desc {
  font-size: 26rpx;
  color: #388e3c;
  margin-bottom: 16rpx;
}

.notice-record {
  display: flex;
  flex-direction: column;
  gap: 8rpx;
  padding: 16rpx;
  background: rgba(255, 255, 255, 0.6);
  border-radius: 12rpx;
  
  text {
    font-size: 24rpx;
    color: #333;
  }
}

/* 表单区域 */
.form-section {
  background: #fff;
  border-radius: 20rpx;
  padding: 24rpx;
}

.form-header {
  display: flex;
  align-items: center;
  padding-bottom: 24rpx;
  border-bottom: 1rpx solid #f0f0f0;
  margin-bottom: 24rpx;
}

.header-icon {
  width: 80rpx;
  height: 80rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 20rpx;
  font-size: 40rpx;
  margin-right: 20rpx;
}

.header-info {
  display: flex;
  flex-direction: column;
}

.header-title {
  font-size: 32rpx;
  font-weight: bold;
  color: #333;
  margin-bottom: 8rpx;
}

.header-desc {
  font-size: 26rpx;
  color: #999;
}

/* 表单项 */
.form-item {
  margin-bottom: 24rpx;
}

.form-label {
  display: flex;
  align-items: center;
  margin-bottom: 12rpx;
}

.label-text {
  font-size: 28rpx;
  color: #333;
  font-weight: 500;
}

.label-required {
  color: #f56c6c;
  margin-left: 4rpx;
}

.form-input-wrapper {
  display: flex;
  align-items: center;
  padding: 20rpx 24rpx;
  background: #f5f6fa;
  border-radius: 16rpx;
  border: 2rpx solid transparent;
  transition: all 0.3s ease;
  
  &.error {
    border-color: #f56c6c;
    background: #fef0f0;
  }
  
  &:focus-within {
    border-color: #667eea;
    background: #fff;
  }
}

.form-input {
  flex: 1;
  font-size: 32rpx;
  color: #333;
}

.input-suffix {
  font-size: 28rpx;
  color: #999;
  margin-left: 12rpx;
}

.form-error {
  font-size: 24rpx;
  color: #f56c6c;
  margin-top: 8rpx;
}

/* 正确率预览 */
.accuracy-preview {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 20rpx;
  background: #f5f6fa;
  border-radius: 12rpx;
  margin-bottom: 24rpx;
}

.accuracy-label {
  font-size: 28rpx;
  color: #666;
}

.accuracy-value {
  font-size: 36rpx;
  font-weight: bold;
  color: #667eea;
  
  &.perfect {
    color: #52c41a;
  }
}

/* 题型选择 */
.operation-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16rpx;
}

.operation-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 20rpx 12rpx;
  background: #f5f6fa;
  border-radius: 16rpx;
  border: 2rpx solid transparent;
  transition: all 0.3s ease;
  
  &.selected {
    background: linear-gradient(135deg, #e8f0fe 0%, #f0e8fe 100%);
    border-color: #667eea;
  }
  
  &:active {
    transform: scale(0.95);
  }
}

.op-icon {
  font-size: 36rpx;
  margin-bottom: 8rpx;
}

.op-label {
  font-size: 24rpx;
  color: #333;
}

/* 提交按钮 */
.submit-section {
  margin-top: 32rpx;
}

.submit-btn {
  width: 100%;
  height: 96rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 48rpx;
  border: none;
  
  text {
    font-size: 32rpx;
    font-weight: bold;
    color: #fff;
  }
  
  &.loading {
    opacity: 0.7;
  }
  
  &:active {
    transform: scale(0.98);
  }
}

/* 提示信息 */
.tips-section {
  margin-top: 24rpx;
  padding: 20rpx;
  background: #f8f9fa;
  border-radius: 12rpx;
}

.tip-item {
  display: flex;
  align-items: center;
  margin-bottom: 12rpx;
  
  &:last-child {
    margin-bottom: 0;
  }
}

.tip-icon {
  font-size: 24rpx;
  margin-right: 12rpx;
}

.tip-text {
  font-size: 24rpx;
  color: #666;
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

.modal-content {
  width: 560rpx;
  background: #fff;
  border-radius: 24rpx;
  overflow: hidden;
}

.modal-header {
  padding: 32rpx;
  text-align: center;
  border-bottom: 1rpx solid #f0f0f0;
}

.modal-title {
  font-size: 32rpx;
  font-weight: bold;
  color: #333;
}

.modal-body {
  padding: 40rpx 32rpx;
  text-align: center;
}

.modal-text {
  font-size: 28rpx;
  color: #666;
  line-height: 1.6;
}

.modal-footer {
  display: flex;
  border-top: 1rpx solid #f0f0f0;
}

.modal-btn {
  flex: 1;
  height: 96rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 30rpx;
  border: none;
  border-radius: 0;
  background: #fff;
  
  &.cancel {
    color: #999;
    border-right: 1rpx solid #f0f0f0;
  }
  
  &.confirm {
    color: #667eea;
    font-weight: bold;
  }
}

/* 结果弹窗 */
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
  margin-bottom: 32rpx;
}

.result-stats {
  display: flex;
  gap: 48rpx;
  margin-bottom: 32rpx;
}

.stat-item {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.stat-value {
  font-size: 40rpx;
  font-weight: bold;
  color: #667eea;
  margin-bottom: 8rpx;
}

.stat-label {
  font-size: 24rpx;
  color: #999;
}

.result-badge {
  display: flex;
  align-items: center;
  padding: 16rpx 32rpx;
  background: linear-gradient(135deg, #e8f5e9 0%, #c8e6c9 100%);
  border-radius: 32rpx;
  margin-bottom: 32rpx;
}

.badge-icon {
  font-size: 28rpx;
  margin-right: 12rpx;
}

.badge-text {
  font-size: 26rpx;
  color: #2e7d32;
  font-weight: 500;
}

.result-btn {
  width: 100%;
  height: 88rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 44rpx;
  border: none;
  font-size: 30rpx;
  font-weight: bold;
  color: #fff;
}
</style>
