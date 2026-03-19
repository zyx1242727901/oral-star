<script setup lang="ts">
/**
 * 练习设置页
 * 配置题型、难度、每日目标等
 */
import { ref, reactive, onMounted, watch } from 'vue'
import { QuestionTypeSelector, DifficultySelector, DailyTargetSlider } from '@/components/settings'
import { updateChild } from '@/api/child'
import type { OperationType } from '@/types/settings'

// 用户信息
const isVip = ref(false)
const currentChildId = ref(1)
const currentGrade = ref(1)

// 设置状态
const settings = reactive({
  // 题型设置
  operations: ['add', 'sub'] as OperationType[],
  // 难度模式
  difficultyMode: 'auto' as 'auto' | 'manual',
  // 手动难度等级
  difficultyLevel: 'grade1',
  // 每日目标
  dailyTarget: 30,
  // 答题倒计时
  enableTimer: true,
  // 音效
  enableSound: true,
  // 震动反馈
  enableVibration: true
})

// 原始设置（用于回滚）
const originalSettings = ref<typeof settings | null>(null)

// 保存状态
const saving = ref(false)

// 从本地存储加载设置
const loadSettings = () => {
  try {
    const userInfo = uni.getStorageSync('userInfo')
    const childId = uni.getStorageSync('currentChildId')
    const childInfo = uni.getStorageSync('currentChildInfo')
    const savedSettings = uni.getStorageSync('practiceSettings')
    
    if (userInfo) {
      isVip.value = userInfo.isVip || false
    }
    
    if (childId) {
      currentChildId.value = childId
    }
    
    if (childInfo) {
      currentGrade.value = childInfo.grade || 1
    }
    
    if (savedSettings) {
      Object.assign(settings, savedSettings)
    }
    
    // 保存原始设置
    originalSettings.value = JSON.parse(JSON.stringify(settings))
  } catch (err) {
    console.error('加载设置失败:', err)
  }
}

// 保存设置
const saveSettings = async () => {
  // 验证至少选择一种题型
  if (settings.operations.length === 0) {
    uni.showToast({
      title: '请至少选择一种题型',
      icon: 'none'
    })
    return
  }
  
  saving.value = true
  
  try {
    // 保存到本地
    uni.setStorageSync('practiceSettings', settings)
    
    // 同步到服务器
    await updateChild(currentChildId.value, {
      // 这里可以添加需要同步的字段
    })
    
    // 更新原始设置
    originalSettings.value = JSON.parse(JSON.stringify(settings))
    
    uni.showToast({
      title: '保存成功',
      icon: 'success'
    })
  } catch (err: any) {
    console.error('保存设置失败:', err)
    
    // 回滚设置
    if (originalSettings.value) {
      Object.assign(settings, originalSettings.value)
    }
    
    uni.showToast({
      title: '保存失败',
      icon: 'none'
    })
  } finally {
    saving.value = false
  }
}

// 切换开关
const toggleSwitch = (key: 'enableTimer' | 'enableSound' | 'enableVibration') => {
  settings[key] = !settings[key]
  saveSettings()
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

// 监听设置变化，自动保存
watch(
  () => [
    settings.operations,
    settings.difficultyMode,
    settings.difficultyLevel,
    settings.dailyTarget
  ],
  () => {
    // 延迟保存，避免频繁调用
    const timer = setTimeout(() => {
      saveSettings()
    }, 500)
    return () => clearTimeout(timer)
  },
  { deep: true }
)

onMounted(() => {
  loadSettings()
})
</script>

<template>
  <view class="settings-page">
    <!-- 导航栏 -->
    <view class="nav-bar">
      <view class="nav-back" @click="handleBack">
        <text class="back-icon">←</text>
      </view>
      <view class="nav-title">练习设置</view>
      <view class="nav-right">
        <text v-if="saving" class="saving-text">保存中...</text>
      </view>
    </view>
    
    <!-- 页面内容 -->
    <scroll-view class="page-content" scroll-y>
      <!-- 题型设置 -->
      <view class="section">
        <QuestionTypeSelector
          v-model="settings.operations"
          :grade="currentGrade"
          :is-vip="isVip"
          @upgrade="handleUpgrade"
        />
      </view>
      
      <!-- 难度设置 -->
      <view class="section">
        <DifficultySelector
          :mode="settings.difficultyMode"
          :level="settings.difficultyLevel"
          :grade="currentGrade"
          @update:mode="settings.difficultyMode = $event"
          @update:level="settings.difficultyLevel = $event"
        />
      </view>
      
      <!-- 每日目标 -->
      <view class="section">
        <DailyTargetSlider
          v-model="settings.dailyTarget"
          :min="10"
          :max="100"
          :step="5"
        />
      </view>
      
      <!-- 其他设置 -->
      <view class="section other-settings">
        <view class="section-header">
          <text class="section-title">其他设置</text>
        </view>
        
        <view class="setting-item" @click="toggleSwitch('enableTimer')">
          <view class="setting-info">
            <text class="setting-icon">⏱️</text>
            <view class="setting-text">
              <text class="setting-label">答题倒计时</text>
              <text class="setting-desc">开启后每题限时作答</text>
            </view>
          </view>
          <switch 
            :checked="settings.enableTimer" 
            color="#667eea"
            @change="toggleSwitch('enableTimer')"
          />
        </view>
        
        <view class="setting-item" @click="toggleSwitch('enableSound')">
          <view class="setting-info">
            <text class="setting-icon">🔊</text>
            <view class="setting-text">
              <text class="setting-label">音效</text>
              <text class="setting-desc">答题时播放音效反馈</text>
            </view>
          </view>
          <switch 
            :checked="settings.enableSound" 
            color="#667eea"
            @change="toggleSwitch('enableSound')"
          />
        </view>
        
        <view class="setting-item" @click="toggleSwitch('enableVibration')">
          <view class="setting-info">
            <text class="setting-icon">📳</text>
            <view class="setting-text">
              <text class="setting-label">震动反馈</text>
              <text class="setting-desc">答题时震动提示</text>
            </view>
          </view>
          <switch 
            :checked="settings.enableVibration" 
            color="#667eea"
            @change="toggleSwitch('enableVibration')"
          />
        </view>
        
        <view class="setting-item" @click="handleUpgrade">
          <view class="setting-info">
            <text class="setting-icon">🔐</text>
            <view class="setting-text">
              <text class="setting-label">孩子模式密码</text>
              <text class="setting-desc">设置密码保护设置页</text>
            </view>
          </view>
          <view class="setting-arrow">
            <text v-if="!isVip" class="vip-badge">VIP</text>
            <text class="arrow-icon">›</text>
          </view>
        </view>
      </view>
      
      <!-- 底部提示 -->
      <view class="footer-tips">
        <text class="tips-text">设置会自动保存</text>
      </view>
    </scroll-view>
  </view>
</template>

<style lang="scss" scoped>
.settings-page {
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
  width: 120rpx;
  height: 80rpx;
  display: flex;
  align-items: center;
}

.nav-right {
  justify-content: flex-end;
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

.saving-text {
  font-size: 24rpx;
  color: rgba(255, 255, 255, 0.8);
}

/* 页面内容 */
.page-content {
  height: calc(100vh - 88rpx - var(--status-bar-height, 44px));
  padding: 24rpx;
}

.section {
  margin-bottom: 24rpx;
}

/* 其他设置 */
.other-settings {
  background: #fff;
  border-radius: 20rpx;
  padding: 24rpx;
}

.section-header {
  margin-bottom: 20rpx;
}

.section-title {
  font-size: 30rpx;
  font-weight: 600;
  color: #333;
}

.setting-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 24rpx 0;
  border-bottom: 1rpx solid #f0f0f0;
  
  &:last-child {
    border-bottom: none;
  }
}

.setting-info {
  display: flex;
  align-items: center;
  flex: 1;
}

.setting-icon {
  font-size: 36rpx;
  margin-right: 20rpx;
}

.setting-text {
  display: flex;
  flex-direction: column;
}

.setting-label {
  font-size: 28rpx;
  color: #333;
  margin-bottom: 4rpx;
}

.setting-desc {
  font-size: 24rpx;
  color: #999;
}

.setting-arrow {
  display: flex;
  align-items: center;
}

.vip-badge {
  font-size: 20rpx;
  color: #f5a623;
  background: linear-gradient(135deg, #fff9e6 0%, #fff3cc 100%);
  padding: 4rpx 12rpx;
  border-radius: 8rpx;
  margin-right: 12rpx;
}

.arrow-icon {
  font-size: 32rpx;
  color: #ccc;
}

/* 底部提示 */
.footer-tips {
  text-align: center;
  padding: 40rpx 0;
}

.tips-text {
  font-size: 24rpx;
  color: #999;
}
</style>
