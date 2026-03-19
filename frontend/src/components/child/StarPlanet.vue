<template>
  <view class="star-planet">
    <!-- 星空背景 -->
    <view class="star-background" :class="`level-${levelTier}`">
      <view class="stars">
        <view v-for="i in 50" :key="i" class="star" :style="getStarStyle(i)"></view>
      </view>
    </view>
    
    <!-- 中央星球区域 -->
    <view class="planet-center">
      <!-- 等级光环 -->
      <view class="level-halo" :class="`level-${levelTier}`">
        <view class="halo-ring ring-1"></view>
        <view class="halo-ring ring-2"></view>
        <view class="halo-ring ring-3"></view>
      </view>
      
      <!-- 孩子头像 -->
      <view class="avatar-container">
        <image 
          class="avatar" 
          :src="avatarUrl" 
          mode="aspectFill"
        />
        <view class="level-badge">Lv.{{ level }}</view>
      </view>
      
      <!-- 勋章环绕 -->
      <view class="medals-orbit" v-if="medals.length > 0">
        <view 
          v-for="(medal, index) in displayMedals" 
          :key="medal.code"
          class="medal-item"
          :style="getMedalPosition(index)"
        >
          <image class="medal-icon" :src="medal.icon" mode="aspectFit" />
        </view>
      </view>
    </view>
    
    <!-- 孩子名字 -->
    <view class="child-name">{{ name }}</view>
  </view>
</template>

<script setup lang="ts">
import { computed } from 'vue'

interface Medal {
  code: string
  name: string
  icon: string
  unlockedAt: string
}

interface Props {
  name: string
  avatarId: number
  level: number
  medals: Medal[]
}

const props = withDefaults(defineProps<Props>(), {
  name: '',
  avatarId: 1,
  level: 1,
  medals: () => []
})

// 头像URL
const avatarUrl = computed(() => {
  return `/static/avatars/avatar_${props.avatarId}.png`
})

// 等级档次（用于不同的视觉效果）
const levelTier = computed(() => {
  if (props.level >= 50) return 5
  if (props.level >= 30) return 4
  if (props.level >= 20) return 3
  if (props.level >= 10) return 2
  return 1
})

// 最多显示6个勋章
const displayMedals = computed(() => {
  return props.medals.slice(0, 6)
})

// 获取星星样式
function getStarStyle(index: number) {
  const random = (seed: number) => {
    const x = Math.sin(seed) * 10000
    return x - Math.floor(x)
  }
  
  return {
    left: `${random(index * 1.1) * 100}%`,
    top: `${random(index * 2.3) * 100}%`,
    animationDelay: `${random(index * 3.7) * 3}s`,
    transform: `scale(${0.5 + random(index * 4.9) * 0.5})`
  }
}

// 获取勋章位置（环绕排列）
function getMedalPosition(index: number) {
  const total = displayMedals.value.length
  const angle = (index / total) * 360 - 90 // 从顶部开始
  const radius = 140 // 环绕半径
  const radian = (angle * Math.PI) / 180
  
  return {
    left: `calc(50% + ${Math.cos(radian) * radius}rpx - 40rpx)`,
    top: `calc(50% + ${Math.sin(radian) * radius}rpx - 40rpx)`
  }
}
</script>

<style lang="scss" scoped>
.star-planet {
  position: relative;
  width: 100%;
  height: 500rpx;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  overflow: hidden;
}

// 星空背景
.star-background {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  
  // 不同等级的背景渐变
  &.level-1 {
    background: linear-gradient(180deg, #1a1a2e 0%, #16213e 50%, #0f3460 100%);
  }
  &.level-2 {
    background: linear-gradient(180deg, #1a1a2e 0%, #1e3a5f 50%, #3d5a80 100%);
  }
  &.level-3 {
    background: linear-gradient(180deg, #2d1b4e 0%, #4a2c7a 50%, #6b4c9a 100%);
  }
  &.level-4 {
    background: linear-gradient(180deg, #1a3a1a 0%, #2d5a2d 50%, #4a8a4a 100%);
  }
  &.level-5 {
    background: linear-gradient(180deg, #4a1a1a 0%, #8a3a3a 50%, #c45a5a 100%);
  }
}

.stars {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
}

.star {
  position: absolute;
  width: 4rpx;
  height: 4rpx;
  background: #fff;
  border-radius: 50%;
  animation: twinkle 3s ease-in-out infinite;
}

@keyframes twinkle {
  0%, 100% { opacity: 0.3; }
  50% { opacity: 1; }
}

// 中央星球区域
.planet-center {
  position: relative;
  width: 300rpx;
  height: 300rpx;
  display: flex;
  align-items: center;
  justify-content: center;
}

// 等级光环
.level-halo {
  position: absolute;
  width: 100%;
  height: 100%;
  
  .halo-ring {
    position: absolute;
    top: 50%;
    left: 50%;
    transform: translate(-50%, -50%);
    border-radius: 50%;
    border: 2rpx solid rgba(255, 255, 255, 0.3);
    animation: pulse 2s ease-in-out infinite;
  }
  
  .ring-1 {
    width: 200rpx;
    height: 200rpx;
    animation-delay: 0s;
  }
  .ring-2 {
    width: 240rpx;
    height: 240rpx;
    animation-delay: 0.5s;
  }
  .ring-3 {
    width: 280rpx;
    height: 280rpx;
    animation-delay: 1s;
  }
  
  // 不同等级的光环颜色
  &.level-1 .halo-ring { border-color: rgba(100, 149, 237, 0.4); }
  &.level-2 .halo-ring { border-color: rgba(50, 205, 50, 0.4); }
  &.level-3 .halo-ring { border-color: rgba(147, 112, 219, 0.4); }
  &.level-4 .halo-ring { border-color: rgba(255, 215, 0, 0.4); }
  &.level-5 .halo-ring { border-color: rgba(255, 99, 71, 0.4); }
}

@keyframes pulse {
  0%, 100% { 
    opacity: 0.3;
    transform: translate(-50%, -50%) scale(1);
  }
  50% { 
    opacity: 0.6;
    transform: translate(-50%, -50%) scale(1.05);
  }
}

// 头像容器
.avatar-container {
  position: relative;
  width: 160rpx;
  height: 160rpx;
  z-index: 10;
}

.avatar {
  width: 100%;
  height: 100%;
  border-radius: 50%;
  border: 4rpx solid #fff;
  box-shadow: 0 0 20rpx rgba(255, 255, 255, 0.5);
}

.level-badge {
  position: absolute;
  bottom: -10rpx;
  left: 50%;
  transform: translateX(-50%);
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
  font-size: 22rpx;
  font-weight: bold;
  padding: 4rpx 16rpx;
  border-radius: 20rpx;
  white-space: nowrap;
}

// 勋章环绕
.medals-orbit {
  position: absolute;
  width: 100%;
  height: 100%;
  top: 0;
  left: 0;
}

.medal-item {
  position: absolute;
  width: 80rpx;
  height: 80rpx;
  animation: float 3s ease-in-out infinite;
}

.medal-icon {
  width: 100%;
  height: 100%;
  filter: drop-shadow(0 0 10rpx rgba(255, 215, 0, 0.5));
}

@keyframes float {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-10rpx); }
}

// 孩子名字
.child-name {
  margin-top: 20rpx;
  font-size: 36rpx;
  font-weight: bold;
  color: #fff;
  text-shadow: 0 2rpx 10rpx rgba(0, 0, 0, 0.3);
  z-index: 10;
}
</style>
