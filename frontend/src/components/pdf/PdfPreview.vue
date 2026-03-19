<script setup lang="ts">
/**
 * PDF 预览组件
 * 显示生成进度和预览/下载功能
 */
import { ref, computed } from 'vue'
import type { PdfGenerateStatus } from '@/types/pdf'

interface Props {
  /** 生成状态 */
  status: PdfGenerateStatus
  /** 生成进度（0-100） */
  progress?: number
  /** 文件 URL */
  fileUrl?: string
  /** 文件 ID */
  fileId?: string
  /** 错误信息 */
  errorMessage?: string
}

const props = withDefaults(defineProps<Props>(), {
  status: 'idle',
  progress: 0
})

const emit = defineEmits<{
  (e: 'preview'): void
  (e: 'download'): void
  (e: 'retry'): void
  (e: 'close'): void
}>()

// 状态文案
const statusText = computed(() => {
  switch (props.status) {
    case 'generating':
      return props.progress < 30 ? '正在生成题目...' : 
             props.progress < 70 ? '正在排版...' : 
             '即将完成...'
    case 'success':
      return 'PDF 生成成功！'
    case 'error':
      return props.errorMessage || '生成失败，请重试'
    default:
      return ''
  }
})

// 状态图标
const statusIcon = computed(() => {
  switch (props.status) {
    case 'generating':
      return '⏳'
    case 'success':
      return '✅'
    case 'error':
      return '❌'
    default:
      return ''
  }
})

// 预览 PDF
const handlePreview = () => {
  emit('preview')
}

// 下载 PDF
const handleDownload = () => {
  emit('download')
}

// 重试
const handleRetry = () => {
  emit('retry')
}

// 关闭
const handleClose = () => {
  emit('close')
}
</script>

<template>
  <view v-if="status !== 'idle'" class="pdf-preview-overlay" @click="handleClose">
    <view class="pdf-preview-modal" @click.stop>
      <!-- 关闭按钮 -->
      <view class="close-btn" @click="handleClose">
        <text class="close-icon">×</text>
      </view>
      
      <!-- 生成中状态 -->
      <view v-if="status === 'generating'" class="status-section generating">
        <view class="progress-ring">
          <view class="progress-circle">
            <text class="progress-text">{{ progress }}%</text>
          </view>
          <view 
            class="progress-fill"
            :style="{ '--progress': progress + '%' }"
          ></view>
        </view>
        <text class="status-text">{{ statusText }}</text>
        <text class="status-hint">请稍候，正在为您生成 PDF...</text>
      </view>
      
      <!-- 成功状态 -->
      <view v-else-if="status === 'success'" class="status-section success">
        <view class="success-icon">
          <text class="icon">{{ statusIcon }}</text>
        </view>
        <text class="status-text">{{ statusText }}</text>
        
        <!-- PDF 预览图 -->
        <view class="pdf-thumbnail">
          <view class="thumbnail-content">
            <text class="pdf-icon">📄</text>
            <text class="pdf-name">口算练习题.pdf</text>
          </view>
        </view>
        
        <!-- 操作按钮 -->
        <view class="action-buttons">
          <button class="btn-preview" @click="handlePreview">
            <text class="btn-icon">👁️</text>
            <text class="btn-text">预览</text>
          </button>
          <button class="btn-download" @click="handleDownload">
            <text class="btn-icon">⬇️</text>
            <text class="btn-text">下载</text>
          </button>
        </view>
        
        <text class="download-hint">PDF 将保存到手机相册或文件管理器</text>
      </view>
      
      <!-- 错误状态 -->
      <view v-else-if="status === 'error'" class="status-section error">
        <view class="error-icon">
          <text class="icon">{{ statusIcon }}</text>
        </view>
        <text class="status-text">{{ statusText }}</text>
        
        <button class="btn-retry" @click="handleRetry">
          <text class="btn-icon">🔄</text>
          <text class="btn-text">重新生成</text>
        </button>
      </view>
    </view>
  </view>
</template>

<style scoped lang="scss">
.pdf-preview-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.6);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
  animation: fadeIn 0.3s ease;
}

@keyframes fadeIn {
  from { opacity: 0; }
  to { opacity: 1; }
}

.pdf-preview-modal {
  position: relative;
  width: 600rpx;
  background: #fff;
  border-radius: 32rpx;
  padding: 48rpx 40rpx;
  animation: slideUp 0.3s ease;
}

@keyframes slideUp {
  from {
    opacity: 0;
    transform: translateY(40rpx);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

/* 关闭按钮 */
.close-btn {
  position: absolute;
  top: 24rpx;
  right: 24rpx;
  width: 56rpx;
  height: 56rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f5f5f5;
  border-radius: 50%;
}

.close-icon {
  font-size: 40rpx;
  color: #999;
  line-height: 1;
}

/* 状态区域 */
.status-section {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 20rpx 0;
}

.status-text {
  font-size: 32rpx;
  font-weight: bold;
  color: #333;
  margin-bottom: 12rpx;
}

.status-hint {
  font-size: 26rpx;
  color: #999;
}

/* 生成中 - 进度环 */
.progress-ring {
  position: relative;
  width: 160rpx;
  height: 160rpx;
  margin-bottom: 32rpx;
}

.progress-circle {
  position: absolute;
  top: 10rpx;
  left: 10rpx;
  right: 10rpx;
  bottom: 10rpx;
  background: #fff;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1;
}

.progress-text {
  font-size: 36rpx;
  font-weight: bold;
  color: #667eea;
}

.progress-fill {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  border-radius: 50%;
  background: conic-gradient(
    #667eea var(--progress, 0%),
    #e0e0e0 var(--progress, 0%)
  );
  animation: rotate 2s linear infinite;
}

@keyframes rotate {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}

/* 成功状态 */
.success-icon {
  width: 120rpx;
  height: 120rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #52c41a 0%, #73d13d 100%);
  border-radius: 50%;
  margin-bottom: 24rpx;
  
  .icon {
    font-size: 56rpx;
  }
}

/* PDF 缩略图 */
.pdf-thumbnail {
  width: 100%;
  padding: 24rpx;
  background: #f8f9fa;
  border-radius: 16rpx;
  margin: 24rpx 0;
}

.thumbnail-content {
  display: flex;
  align-items: center;
}

.pdf-icon {
  font-size: 48rpx;
  margin-right: 16rpx;
}

.pdf-name {
  font-size: 28rpx;
  color: #333;
}

/* 操作按钮 */
.action-buttons {
  display: flex;
  gap: 24rpx;
  width: 100%;
  margin-top: 16rpx;
}

.btn-preview,
.btn-download {
  flex: 1;
  height: 88rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 44rpx;
  border: none;
  
  &:active {
    transform: scale(0.98);
  }
}

.btn-preview {
  background: #f5f6fa;
  
  .btn-text {
    color: #333;
  }
}

.btn-download {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  
  .btn-text {
    color: #fff;
  }
}

.btn-icon {
  font-size: 32rpx;
  margin-right: 8rpx;
}

.btn-text {
  font-size: 28rpx;
  font-weight: 500;
}

.download-hint {
  font-size: 24rpx;
  color: #999;
  margin-top: 20rpx;
}

/* 错误状态 */
.error-icon {
  width: 120rpx;
  height: 120rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #ff4d4f 0%, #ff7875 100%);
  border-radius: 50%;
  margin-bottom: 24rpx;
  
  .icon {
    font-size: 56rpx;
  }
}

.btn-retry {
  width: 100%;
  height: 88rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 44rpx;
  border: none;
  margin-top: 32rpx;
  
  .btn-text {
    color: #fff;
  }
  
  &:active {
    transform: scale(0.98);
  }
}
</style>
