<script setup lang="ts">
/**
 * PDF 下载页
 * 配置并生成口算练习 PDF
 */
import { ref, computed, onMounted } from 'vue'
import { PdfSettings, PdfPreview } from '@/components/pdf'
import { generatePdf, downloadPdf, previewPdf } from '@/api/pdf'
import type { PdfSettings as PdfSettingsType, PdfGenerateStatus } from '@/types/pdf'

// 页面状态
const loading = ref(false)
const error = ref('')

// 用户信息
const isVip = ref(false)
const remainingCount = ref(3)
const currentDifficulty = ref('grade1')
const currentChildId = ref(1)

// PDF 设置
const pdfSettings = ref<PdfSettingsType>({
  questionCount: 20,
  operations: ['add'],
  difficultyMode: 'follow',
  difficulty: 'grade1',
  includeAnswer: true,
  paperOrientation: 'portrait'
})

// 生成状态
const generateStatus = ref<PdfGenerateStatus>('idle')
const generateProgress = ref(0)
const generatedFileUrl = ref('')
const generatedFileId = ref('')
const errorMessage = ref('')

// 从本地存储获取用户信息
const loadUserInfo = () => {
  try {
    const userInfo = uni.getStorageSync('userInfo')
    const childId = uni.getStorageSync('currentChildId')
    const childInfo = uni.getStorageSync('currentChildInfo')
    
    if (userInfo) {
      isVip.value = userInfo.isVip || false
    }
    
    if (childId) {
      currentChildId.value = childId
    }
    
    if (childInfo) {
      currentDifficulty.value = childInfo.difficulty || 'grade1'
    }
    
    // 获取今日剩余次数
    const today = new Date().toDateString()
    const pdfCountKey = `pdfCount_${today}`
    const todayCount = uni.getStorageSync(pdfCountKey) || 0
    remainingCount.value = Math.max(0, 3 - todayCount)
  } catch (err) {
    console.error('加载用户信息失败:', err)
  }
}

// 更新设置
const handleSettingsChange = (settings: PdfSettingsType) => {
  pdfSettings.value = settings
}

// 生成 PDF
const handleGenerate = async () => {
  // 检查次数限制
  if (!isVip.value && remainingCount.value <= 0) {
    uni.showToast({
      title: '今日次数已用完',
      icon: 'none'
    })
    return
  }
  
  try {
    generateStatus.value = 'generating'
    generateProgress.value = 0
    errorMessage.value = ''
    
    // 模拟进度
    const progressInterval = setInterval(() => {
      if (generateProgress.value < 90) {
        generateProgress.value += Math.random() * 15
      }
    }, 500)
    
    // 调用生成接口
    const response = await generatePdf({
      childId: currentChildId.value,
      questionCount: pdfSettings.value.questionCount,
      operations: pdfSettings.value.operations,
      difficulty: pdfSettings.value.difficultyMode === 'manual' 
        ? pdfSettings.value.difficulty 
        : currentDifficulty.value,
      includeAnswer: pdfSettings.value.includeAnswer,
      paperOrientation: pdfSettings.value.paperOrientation
    })
    
    clearInterval(progressInterval)
    
    if (response.success && response.fileId) {
      generateProgress.value = 100
      generatedFileId.value = response.fileId
      generatedFileUrl.value = response.fileUrl || ''
      generateStatus.value = 'success'
      
      // 更新今日使用次数
      if (!isVip.value) {
        const today = new Date().toDateString()
        const pdfCountKey = `pdfCount_${today}`
        const todayCount = uni.getStorageSync(pdfCountKey) || 0
        uni.setStorageSync(pdfCountKey, todayCount + 1)
        remainingCount.value = Math.max(0, 2 - todayCount)
      }
    } else {
      throw new Error(response.message || '生成失败')
    }
    
  } catch (err: any) {
    console.error('生成 PDF 失败:', err)
    generateStatus.value = 'error'
    errorMessage.value = err.message || '生成失败，请重试'
  }
}

// 预览 PDF
const handlePreview = async () => {
  if (!generatedFileId.value) return
  
  try {
    uni.showLoading({ title: '加载中...' })
    
    const response = await previewPdf(generatedFileId.value)
    
    uni.hideLoading()
    
    if (response.previewUrl) {
      // 使用 web-view 或系统浏览器打开预览
      uni.navigateTo({
        url: `/pages/print/index?url=${encodeURIComponent(response.previewUrl)}`
      })
    } else {
      uni.showToast({
        title: '预览加载失败',
        icon: 'none'
      })
    }
  } catch (err: any) {
    uni.hideLoading()
    uni.showToast({
      title: err.message || '预览失败',
      icon: 'none'
    })
  }
}

// 下载 PDF
const handleDownload = async () => {
  if (!generatedFileId.value) return
  
  try {
    uni.showLoading({ title: '下载中...' })
    
    const response = await downloadPdf(generatedFileId.value)
    
    if (response.downloadUrl) {
      // 下载文件
      const downloadResult = await uni.downloadFile({
        url: response.downloadUrl
      })
      
      if (downloadResult.statusCode === 200) {
        // 保存到本地
        // #ifdef MP-WEIXIN
        uni.openDocument({
          filePath: downloadResult.tempFilePath,
          fileType: 'pdf',
          success: () => {
            uni.hideLoading()
            uni.showToast({
              title: '下载成功',
              icon: 'success'
            })
          },
          fail: () => {
            uni.hideLoading()
            uni.showToast({
              title: '打开文件失败',
              icon: 'none'
            })
          }
        })
        // #endif
        
        // #ifndef MP-WEIXIN
        uni.hideLoading()
        uni.showToast({
          title: '下载成功',
          icon: 'success'
        })
        // #endif
      } else {
        throw new Error('下载失败')
      }
    } else {
      throw new Error('获取下载链接失败')
    }
  } catch (err: any) {
    uni.hideLoading()
    uni.showToast({
      title: err.message || '下载失败',
      icon: 'none'
    })
  }
}

// 重试生成
const handleRetry = () => {
  generateStatus.value = 'idle'
  generateProgress.value = 0
  errorMessage.value = ''
  handleGenerate()
}

// 关闭预览弹窗
const handleClosePreview = () => {
  generateStatus.value = 'idle'
  generateProgress.value = 0
}

// 跳转到会员页
const handleUpgrade = () => {
  uni.navigateTo({
    url: '/pages/vip/index'
  })
}

// 返回上一页
const handleBack = () => {
  uni.navigateBack()
}

onMounted(() => {
  loadUserInfo()
})
</script>

<template>
  <view class="pdf-page">
    <!-- 导航栏 -->
    <view class="nav-bar">
      <view class="nav-back" @click="handleBack">
        <text class="back-icon">←</text>
      </view>
      <view class="nav-title">生成练习题</view>
      <view class="nav-right"></view>
    </view>
    
    <!-- 页面内容 -->
    <scroll-view class="page-content" scroll-y>
      <!-- 头部说明 -->
      <view class="header-section">
        <view class="header-icon">📄</view>
        <view class="header-info">
          <text class="header-title">PDF 练习题生成</text>
          <text class="header-desc">自定义设置，生成可打印的练习题</text>
        </view>
      </view>
      
      <!-- 设置组件 -->
      <PdfSettings
        :is-vip="isVip"
        :remaining-count="remainingCount"
        :current-difficulty="currentDifficulty"
        @change="handleSettingsChange"
        @generate="handleGenerate"
        @upgrade="handleUpgrade"
      />
      
      <!-- 使用说明 -->
      <view class="tips-section">
        <view class="tips-header">
          <text class="tips-icon">💡</text>
          <text class="tips-title">使用说明</text>
        </view>
        <view class="tips-list">
          <view class="tip-item">
            <text class="tip-dot">•</text>
            <text class="tip-text">生成的 PDF 可直接打印使用</text>
          </view>
          <view class="tip-item">
            <text class="tip-dot">•</text>
            <text class="tip-text">建议使用 A4 纸张打印</text>
          </view>
          <view class="tip-item">
            <text class="tip-dot">•</text>
            <text class="tip-text">答案页可选择是否包含</text>
          </view>
          <view class="tip-item" v-if="!isVip">
            <text class="tip-dot">•</text>
            <text class="tip-text">免费用户每天可生成 3 次</text>
          </view>
        </view>
      </view>
    </scroll-view>
    
    <!-- 生成进度/结果弹窗 -->
    <PdfPreview
      :status="generateStatus"
      :progress="generateProgress"
      :file-url="generatedFileUrl"
      :file-id="generatedFileId"
      :error-message="errorMessage"
      @preview="handlePreview"
      @download="handleDownload"
      @retry="handleRetry"
      @close="handleClosePreview"
    />
  </view>
</template>

<style lang="scss" scoped>
.pdf-page {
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
}

/* 头部说明 */
.header-section {
  display: flex;
  align-items: center;
  padding: 32rpx 24rpx;
  margin: 24rpx;
  background: #fff;
  border-radius: 20rpx;
  box-shadow: 0 4rpx 16rpx rgba(0, 0, 0, 0.04);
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

/* 使用说明 */
.tips-section {
  margin: 24rpx;
  padding: 24rpx;
  background: #fff;
  border-radius: 20rpx;
  box-shadow: 0 4rpx 16rpx rgba(0, 0, 0, 0.04);
}

.tips-header {
  display: flex;
  align-items: center;
  margin-bottom: 16rpx;
}

.tips-icon {
  font-size: 32rpx;
  margin-right: 12rpx;
}

.tips-title {
  font-size: 28rpx;
  font-weight: 600;
  color: #333;
}

.tips-list {
  display: flex;
  flex-direction: column;
  gap: 12rpx;
}

.tip-item {
  display: flex;
  align-items: flex-start;
}

.tip-dot {
  font-size: 24rpx;
  color: #667eea;
  margin-right: 12rpx;
  line-height: 1.6;
}

.tip-text {
  font-size: 26rpx;
  color: #666;
  line-height: 1.6;
}
</style>
