<script setup lang="ts">
import { ref } from 'vue'
import type { ChildInfoForHome } from '@/api/home'

interface Props {
  childInfo: ChildInfoForHome | null
  onManageChildren?: () => void
}

const props = defineProps<Props>()

const emit = defineEmits<{
  (e: 'manageChildren'): void
  (e: 'openSettings'): void
}>()

// 头像列表
const avatarList = [
  '🐱', '🐶', '🐰', '🦊', '🐻', '🐼',
  '🐨', '🐯', '🦁', '🐮', '🐷', '🐸'
]

// 获取头像
const getAvatar = (avatarId: number) => {
  return avatarList[(avatarId - 1) % avatarList.length] || '🐱'
}

// 获取年级文本
const getGradeText = (grade: number) => {
  const gradeMap: Record<number, string> = {
    1: '一年级',
    2: '二年级',
    3: '三年级',
    4: '四年级',
    5: '五年级',
    6: '六年级'
  }
  return gradeMap[grade] || `${grade}年级`
}

// 计算经验进度
const expProgress = computed(() => {
  if (!props.childInfo || props.childInfo.expToNextLevel === 0) return 0
  return Math.round((props.childInfo.exp / props.childInfo.expToNextLevel) * 100)
})

// 点击头像
const handleAvatarClick = () => {
  emit('manageChildren')
}

// 打开设置
const handleOpenSettings = () => {
  emit('openSettings')
}
</script>

<template>
  <view class="child-switcher">
    <!-- 左侧：头像和信息 -->
    <view class="child-info" @click="handleAvatarClick">
      <view class="avatar-wrapper">
        <text class="avatar">{{ getAvatar(childInfo?.avatarId || 1) }}</text>
        <view class="switch-indicator">
          <text class="switch-icon">▼</text>
        </view>
      </view>
      <view class="info-content">
        <view class="name-row">
          <text class="child-name">{{ childInfo?.name || '未设置' }}</text>
          <view class="grade-tag">
            <text class="grade-text">{{ getGradeText(childInfo?.grade || 1) }}</text>
          </view>
        </view>
        <view class="level-row">
          <text class="level-text">Lv.{{ childInfo?.level || 1 }}</text>
          <view class="exp-bar">
            <view class="exp-fill" :style="{ width: `${expProgress}%` }"></view>
          </view>
        </view>
      </view>
    </view>
    
    <!-- 右侧：设置按钮 -->
    <view class="settings-btn" @click="handleOpenSettings">
      <text class="settings-icon">⚙️</text>
    </view>
  </view>
</template>

<script lang="ts">
import { computed } from 'vue'
export default {
  name: 'ChildSwitcher'
}
</script>

<style scoped lang="scss">
@import '@/uni.scss';

.child-switcher {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: $spacing-md $spacing-lg;
  background: #FFFFFF;
  border-radius: $border-radius-lg;
  box-shadow: $shadow-sm;
}

.child-info {
  display: flex;
  align-items: center;
  flex: 1;
}

.avatar-wrapper {
  position: relative;
  width: 100rpx;
  height: 100rpx;
  background: linear-gradient(135deg, #E8F4FD, #D4E8F9);
  border-radius: $border-radius-circle;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: $spacing-md;
  
  .avatar {
    font-size: 56rpx;
  }
  
  .switch-indicator {
    position: absolute;
    bottom: 0;
    right: 0;
    width: 32rpx;
    height: 32rpx;
    background: $primary-color;
    border-radius: $border-radius-circle;
    display: flex;
    align-items: center;
    justify-content: center;
    
    .switch-icon {
      font-size: 16rpx;
      color: #FFFFFF;
    }
  }
}

.info-content {
  flex: 1;
}

.name-row {
  display: flex;
  align-items: center;
  margin-bottom: $spacing-xs;
  
  .child-name {
    font-size: $font-size-lg;
    font-weight: $font-weight-bold;
    color: $text-color-primary;
    margin-right: $spacing-sm;
  }
  
  .grade-tag {
    padding: 4rpx 12rpx;
    background: rgba($primary-color, 0.1);
    border-radius: $border-radius-sm;
    
    .grade-text {
      font-size: $font-size-xs;
      color: $primary-color;
    }
  }
}

.level-row {
  display: flex;
  align-items: center;
  
  .level-text {
    font-size: $font-size-sm;
    color: $warning-color;
    font-weight: $font-weight-medium;
    margin-right: $spacing-sm;
  }
  
  .exp-bar {
    flex: 1;
    max-width: 200rpx;
    height: 8rpx;
    background: $border-color-lighter;
    border-radius: 4rpx;
    overflow: hidden;
    
    .exp-fill {
      height: 100%;
      background: linear-gradient(90deg, $warning-color, #FFD700);
      border-radius: 4rpx;
      transition: width $animation-duration-base;
    }
  }
}

.settings-btn {
  width: 80rpx;
  height: 80rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  
  .settings-icon {
    font-size: 48rpx;
  }
}
</style>
