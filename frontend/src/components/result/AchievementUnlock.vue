<script setup lang="ts">
/**
 * 勋章解锁组件
 * 显示新勋章解锁动画
 */
import { ref, watch, onMounted } from 'vue'

interface Achievement {
  code: string
  name: string
  icon: string
  description: string
}

interface Props {
  visible: boolean
  achievement: Achievement | null
}

const props = withDefaults(defineProps<Props>(), {
  visible: false,
  achievement: null
})

const emit = defineEmits<{
  (e: 'close'): void
}>()

// 动画状态
const showContent = ref(false)
const showBadge = ref(false)
const showInfo = ref(false)

// 开始动画
const startAnimation = () => {
  // 显示内容
  setTimeout(() => {
    showContent.value = true
  }, 300)
  
  // 显示勋章
  setTimeout(() => {
    showBadge.value = true
  }, 800)
  
  // 显示信息
  setTimeout(() => {
    showInfo.value = true
  }, 1200)
}

// 关闭弹窗
const handleClose = () => {
  emit('close')
}

// 监听显示状态
watch(() => props.visible, (newVal) => {
  if (newVal) {
    showContent.value = false
    showBadge.value = false
    showInfo.value = false
    startAnimation()
  }
})

onMounted(() => {
  if (props.visible) {
    startAnimation()
  }
})
</script>

<template>
  <div v-if="visible && achievement" class="achievement-unlock">
    <div class="unlock-overlay" @click="handleClose"></div>
    
    <div class="unlock-content" :class="{ show: showContent }">
      <!-- 光效背景 -->
      <div class="glow-effect"></div>
      
      <!-- 解锁文字 -->
      <div class="unlock-title">
        <span class="title-text">🏆 新勋章解锁！</span>
      </div>
      
      <!-- 勋章展示 -->
      <div class="badge-container" :class="{ show: showBadge }">
        <div class="badge-glow"></div>
        <div class="badge-icon">{{ achievement.icon }}</div>
      </div>
      
      <!-- 勋章信息 -->
      <div class="badge-info" :class="{ show: showInfo }">
        <div class="badge-name">{{ achievement.name }}</div>
        <div class="badge-description">{{ achievement.description }}</div>
      </div>
      
      <!-- 关闭按钮 -->
      <button class="btn-close" @click="handleClose">太棒了！</button>
      
      <!-- 星星装饰 -->
      <div class="stars-decoration">
        <div v-for="i in 20" :key="i" class="star-particle" :style="{ '--index': i }">✨</div>
      </div>
    </div>
  </div>
</template>

<style scoped lang="scss">
.achievement-unlock {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  z-index: 2000;
  display: flex;
  align-items: center;
  justify-content: center;
}

.unlock-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.85);
}

.unlock-content {
  position: relative;
  width: 90%;
  max-width: 600rpx;
  background: linear-gradient(135deg, #2d1b4e 0%, #1a1a2e 100%);
  border-radius: 32rpx;
  padding: 48rpx;
  text-align: center;
  transform: scale(0.5);
  opacity: 0;
  transition: all 0.5s cubic-bezier(0.68, -0.55, 0.265, 1.55);
  overflow: hidden;
  
  &.show {
    transform: scale(1);
    opacity: 1;
  }
}

/* 光效背景 */
.glow-effect {
  position: absolute;
  top: 50%;
  left: 50%;
  width: 300rpx;
  height: 300rpx;
  background: radial-gradient(circle, rgba(255, 215, 0, 0.3) 0%, transparent 70%);
  transform: translate(-50%, -50%);
  animation: glowPulse 2s ease-in-out infinite;
}

@keyframes glowPulse {
  0%, 100% { transform: translate(-50%, -50%) scale(1); opacity: 0.5; }
  50% { transform: translate(-50%, -50%) scale(1.2); opacity: 1; }
}

/* 解锁文字 */
.unlock-title {
  margin-bottom: 32rpx;
  position: relative;
  z-index: 1;
  
  .title-text {
    font-size: 40rpx;
    font-weight: bold;
    color: #ffd700;
    text-shadow: 0 0 20rpx rgba(255, 215, 0, 0.6);
  }
}

/* 勋章展示 */
.badge-container {
  position: relative;
  width: 160rpx;
  height: 160rpx;
  margin: 0 auto 32rpx;
  opacity: 0;
  transform: scale(0) rotate(-180deg);
  transition: all 0.8s cubic-bezier(0.68, -0.55, 0.265, 1.55);
  
  &.show {
    opacity: 1;
    transform: scale(1) rotate(0deg);
  }
}

.badge-glow {
  position: absolute;
  top: -20rpx;
  left: -20rpx;
  right: -20rpx;
  bottom: -20rpx;
  background: radial-gradient(circle, rgba(255, 215, 0, 0.4) 0%, transparent 70%);
  border-radius: 50%;
  animation: badgeGlow 1.5s ease-in-out infinite;
}

@keyframes badgeGlow {
  0%, 100% { transform: scale(1); opacity: 0.6; }
  50% { transform: scale(1.1); opacity: 1; }
}

.badge-icon {
  position: relative;
  width: 160rpx;
  height: 160rpx;
  background: linear-gradient(135deg, #ffd700 0%, #ffb700 100%);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 80rpx;
  box-shadow: 0 8rpx 32rpx rgba(255, 215, 0, 0.5);
}

/* 勋章信息 */
.badge-info {
  position: relative;
  z-index: 1;
  margin-bottom: 32rpx;
  opacity: 0;
  transform: translateY(20rpx);
  transition: all 0.5s ease;
  
  &.show {
    opacity: 1;
    transform: translateY(0);
  }
}

.badge-name {
  font-size: 36rpx;
  font-weight: bold;
  color: #fff;
  margin-bottom: 12rpx;
}

.badge-description {
  font-size: 26rpx;
  color: rgba(255, 255, 255, 0.7);
  line-height: 1.5;
}

/* 关闭按钮 */
.btn-close {
  position: relative;
  z-index: 1;
  width: 80%;
  height: 88rpx;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
  border: none;
  border-radius: 44rpx;
  font-size: 32rpx;
  font-weight: bold;
  box-shadow: 0 8rpx 24rpx rgba(102, 126, 234, 0.4);
  
  &:active {
    transform: scale(0.98);
  }
}

/* 星星装饰 */
.stars-decoration {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  pointer-events: none;
  overflow: hidden;
}

.star-particle {
  position: absolute;
  font-size: 24rpx;
  animation: starFloat 3s ease-out infinite;
  animation-delay: calc(var(--index) * 0.15s);
  left: calc(10% + var(--index) * 4%);
  top: calc(20% + var(--index) * 3%);
  opacity: 0;
}

@keyframes starFloat {
  0% {
    transform: translateY(0) scale(0);
    opacity: 0;
  }
  20% {
    opacity: 1;
    transform: translateY(-20rpx) scale(1);
  }
  100% {
    transform: translateY(-100rpx) scale(0);
    opacity: 0;
  }
}
</style>
