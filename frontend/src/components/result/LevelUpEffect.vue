<script setup lang="ts">
/**
 * 升级特效组件
 * 显示等级提升动画
 */
import { ref, watch, onMounted } from 'vue'

interface Props {
  visible: boolean
  oldLevel: number
  newLevel: number
  levelTitle?: string
}

const props = withDefaults(defineProps<Props>(), {
  visible: false,
  oldLevel: 1,
  newLevel: 1,
  levelTitle: ''
})

const emit = defineEmits<{
  (e: 'close'): void
}>()

// 动画状态
const showContent = ref(false)
const showLevel = ref(false)
const showTitle = ref(false)

// 等级称号映射
const getLevelTitle = (level: number): string => {
  if (props.levelTitle) return props.levelTitle
  const titles: Record<number, string> = {
    1: '口算新手',
    2: '口算学徒',
    3: '口算能手',
    4: '口算高手',
    5: '口算大师',
    6: '口算宗师',
    7: '口算王者',
    8: '口算传说',
    9: '口算神话',
    10: '口算至尊'
  }
  return titles[level] || `Lv.${level}`
}

// 开始动画
const startAnimation = () => {
  // 显示内容
  setTimeout(() => {
    showContent.value = true
  }, 300)
  
  // 显示等级
  setTimeout(() => {
    showLevel.value = true
  }, 800)
  
  // 显示称号
  setTimeout(() => {
    showTitle.value = true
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
    showLevel.value = false
    showTitle.value = false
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
  <div v-if="visible" class="level-up-effect">
    <div class="effect-overlay" @click="handleClose"></div>
    
    <div class="effect-content" :class="{ show: showContent }">
      <!-- 光芒背景 -->
      <div class="light-rays">
        <div v-for="i in 12" :key="i" class="ray" :style="{ '--index': i }"></div>
      </div>
      
      <!-- 升级文字 -->
      <div class="level-up-text">
        <span class="text-glow">🎉 升级啦！</span>
      </div>
      
      <!-- 等级显示 -->
      <div class="level-display" :class="{ show: showLevel }">
        <div class="level-old">Lv.{{ oldLevel }}</div>
        <div class="level-arrow">→</div>
        <div class="level-new">Lv.{{ newLevel }}</div>
      </div>
      
      <!-- 称号显示 -->
      <div class="title-display" :class="{ show: showTitle }">
        <span class="title-badge">{{ getLevelTitle(newLevel) }}</span>
      </div>
      
      <!-- 关闭按钮 -->
      <button class="btn-close" @click="handleClose">太棒了！</button>
      
      <!-- 粒子效果 -->
      <div class="particles">
        <div v-for="i in 30" :key="i" class="particle" :style="{ '--delay': `${i * 0.1}s` }"></div>
      </div>
    </div>
  </div>
</template>

<style scoped lang="scss">
.level-up-effect {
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

.effect-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.8);
}

.effect-content {
  position: relative;
  width: 90%;
  max-width: 600rpx;
  background: linear-gradient(135deg, #1a1a2e 0%, #16213e 100%);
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

/* 光芒效果 */
.light-rays {
  position: absolute;
  top: 50%;
  left: 50%;
  width: 400rpx;
  height: 400rpx;
  transform: translate(-50%, -50%);
  pointer-events: none;
}

.ray {
  position: absolute;
  top: 50%;
  left: 50%;
  width: 4rpx;
  height: 200rpx;
  background: linear-gradient(to top, transparent, rgba(255, 215, 0, 0.6));
  transform-origin: bottom center;
  transform: rotate(calc(var(--index) * 30deg));
  animation: rayPulse 2s ease-in-out infinite;
  animation-delay: calc(var(--index) * 0.1s);
}

@keyframes rayPulse {
  0%, 100% { opacity: 0.3; }
  50% { opacity: 1; }
}

/* 升级文字 */
.level-up-text {
  margin-bottom: 32rpx;
  
  .text-glow {
    font-size: 48rpx;
    font-weight: bold;
    color: #ffd700;
    text-shadow: 0 0 20rpx rgba(255, 215, 0, 0.8);
    animation: textPulse 1s ease-in-out infinite;
  }
}

@keyframes textPulse {
  0%, 100% { transform: scale(1); }
  50% { transform: scale(1.05); }
}

/* 等级显示 */
.level-display {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 24rpx;
  margin-bottom: 24rpx;
  opacity: 0;
  transform: translateY(20rpx);
  transition: all 0.5s ease;
  
  &.show {
    opacity: 1;
    transform: translateY(0);
  }
}

.level-old {
  font-size: 36rpx;
  color: #888;
}

.level-arrow {
  font-size: 32rpx;
  color: #ffd700;
  animation: arrowBounce 0.5s ease-in-out infinite;
}

@keyframes arrowBounce {
  0%, 100% { transform: translateX(0); }
  50% { transform: translateX(8rpx); }
}

.level-new {
  font-size: 56rpx;
  font-weight: bold;
  color: #ffd700;
  text-shadow: 0 0 16rpx rgba(255, 215, 0, 0.6);
}

/* 称号显示 */
.title-display {
  margin-bottom: 32rpx;
  opacity: 0;
  transform: scale(0.8);
  transition: all 0.5s cubic-bezier(0.68, -0.55, 0.265, 1.55);
  
  &.show {
    opacity: 1;
    transform: scale(1);
  }
}

.title-badge {
  display: inline-block;
  padding: 12rpx 32rpx;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
  font-size: 28rpx;
  font-weight: bold;
  border-radius: 32rpx;
  box-shadow: 0 8rpx 24rpx rgba(102, 126, 234, 0.4);
}

/* 关闭按钮 */
.btn-close {
  width: 80%;
  height: 88rpx;
  background: linear-gradient(135deg, #ffd700 0%, #ffb700 100%);
  color: #1a1a2e;
  border: none;
  border-radius: 44rpx;
  font-size: 32rpx;
  font-weight: bold;
  box-shadow: 0 8rpx 24rpx rgba(255, 215, 0, 0.4);
  
  &:active {
    transform: scale(0.98);
  }
}

/* 粒子效果 */
.particles {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  pointer-events: none;
  overflow: hidden;
}

.particle {
  position: absolute;
  width: 12rpx;
  height: 12rpx;
  background: #ffd700;
  border-radius: 50%;
  animation: particleFloat 3s ease-out infinite;
  animation-delay: var(--delay);
  left: calc(50% + (var(--delay, 0s) * 50));
  bottom: 0;
}

@keyframes particleFloat {
  0% {
    transform: translateY(0) scale(1);
    opacity: 1;
  }
  100% {
    transform: translateY(-500rpx) scale(0);
    opacity: 0;
  }
}
</style>
