<script setup lang="ts">
/**
 * 结算动画组件
 * 星星飞入、经验值增长动画
 */
import { ref, watch, onMounted } from 'vue'

interface Props {
  visible: boolean
  totalQuestions: number
  correctCount: number
  wrongCount: number
  accuracy: number
  expGained: number
  timeSpent: number
  streakDays: number
}

const props = withDefaults(defineProps<Props>(), {
  visible: false,
  totalQuestions: 0,
  correctCount: 0,
  wrongCount: 0,
  accuracy: 0,
  expGained: 0,
  timeSpent: 0,
  streakDays: 0
})

const emit = defineEmits<{
  (e: 'animationComplete'): void
}>()

// 动画状态
const showStars = ref(false)
const showStats = ref(false)
const showExp = ref(false)
const animatedExp = ref(0)
const animatedAccuracy = ref(0)

// 星星数量（根据正确率计算）
const starCount = ref(0)

// 计算星星数量
const calculateStars = () => {
  if (props.accuracy >= 100) return 3
  if (props.accuracy >= 80) return 3
  if (props.accuracy >= 60) return 2
  if (props.accuracy >= 40) return 1
  return 0
}

// 格式化时间
const formatTime = (seconds: number): string => {
  const mins = Math.floor(seconds / 60)
  const secs = seconds % 60
  if (mins > 0) {
    return `${mins}分${secs}秒`
  }
  return `${secs}秒`
}

// 开始动画序列
const startAnimation = () => {
  starCount.value = calculateStars()
  
  // 第1步：显示星星（0.5秒后）
  setTimeout(() => {
    showStars.value = true
  }, 500)
  
  // 第2步：显示统计数据（1秒后）
  setTimeout(() => {
    showStats.value = true
    // 正确率数字动画
    animateNumber(animatedAccuracy, props.accuracy, 1000)
  }, 1000)
  
  // 第3步：显示经验值（1.5秒后）
  setTimeout(() => {
    showExp.value = true
    // 经验值数字动画
    animateNumber(animatedExp, props.expGained, 800)
  }, 1500)
  
  // 动画完成（2.5秒后）
  setTimeout(() => {
    emit('animationComplete')
  }, 2500)
}

// 数字增长动画
const animateNumber = (target: { value: number }, endValue: number, duration: number) => {
  const startValue = 0
  const startTime = Date.now()
  
  const animate = () => {
    const elapsed = Date.now() - startTime
    const progress = Math.min(elapsed / duration, 1)
    
    // 使用 easeOutQuart 缓动函数
    const easeProgress = 1 - Math.pow(1 - progress, 4)
    target.value = Math.round(startValue + (endValue - startValue) * easeProgress)
    
    if (progress < 1) {
      requestAnimationFrame(animate)
    }
  }
  
  requestAnimationFrame(animate)
}

// 监听显示状态
watch(() => props.visible, (newVal) => {
  if (newVal) {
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
  <div class="result-animation" v-if="visible">
    <!-- 背景 -->
    <div class="animation-bg"></div>
    
    <!-- 星星动画 -->
    <div class="stars-container" :class="{ show: showStars }">
      <div 
        v-for="i in 3" 
        :key="i" 
        class="star"
        :class="{ 
          active: i <= starCount,
          'delay-1': i === 1,
          'delay-2': i === 2,
          'delay-3': i === 3
        }"
      >
        <span class="star-icon">⭐</span>
      </div>
    </div>
    
    <!-- 统计数据 -->
    <div class="stats-container" :class="{ show: showStats }">
      <div class="stat-row">
        <div class="stat-item">
          <span class="stat-value">{{ totalQuestions }}</span>
          <span class="stat-label">总题数</span>
        </div>
        <div class="stat-item correct">
          <span class="stat-value">{{ correctCount }}</span>
          <span class="stat-label">正确</span>
        </div>
        <div class="stat-item wrong">
          <span class="stat-value">{{ wrongCount }}</span>
          <span class="stat-label">错误</span>
        </div>
      </div>
      
      <div class="stat-row">
        <div class="stat-item accuracy">
          <span class="stat-value">{{ animatedAccuracy }}%</span>
          <span class="stat-label">正确率</span>
        </div>
        <div class="stat-item time">
          <span class="stat-value">{{ formatTime(timeSpent) }}</span>
          <span class="stat-label">用时</span>
        </div>
        <div class="stat-item streak">
          <span class="stat-value">{{ streakDays }}</span>
          <span class="stat-label">连续打卡</span>
        </div>
      </div>
    </div>
    
    <!-- 经验值获得 -->
    <div class="exp-container" :class="{ show: showExp }">
      <div class="exp-badge">
        <span class="exp-icon">✨</span>
        <span class="exp-text">+{{ animatedExp }} 经验值</span>
      </div>
    </div>
    
    <!-- 100%正确率特效 -->
    <div v-if="accuracy === 100 && showStats" class="perfect-effect">
      <div class="perfect-text">🎉 完美通关！</div>
      <div class="confetti-container">
        <div v-for="i in 20" :key="i" class="confetti" :style="{ '--delay': `${i * 0.1}s` }"></div>
      </div>
    </div>
  </div>
</template>

<style scoped lang="scss">
.result-animation {
  position: relative;
  width: 100%;
  padding: 32rpx;
}

.animation-bg {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: linear-gradient(180deg, rgba(102, 126, 234, 0.1) 0%, rgba(118, 75, 162, 0.1) 100%);
  border-radius: 24rpx;
}

/* 星星动画 */
.stars-container {
  display: flex;
  justify-content: center;
  gap: 24rpx;
  margin-bottom: 32rpx;
  opacity: 0;
  transform: translateY(-20rpx);
  transition: all 0.5s ease;
  
  &.show {
    opacity: 1;
    transform: translateY(0);
  }
}

.star {
  width: 80rpx;
  height: 80rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  opacity: 0;
  transform: scale(0) rotate(-180deg);
  transition: all 0.5s cubic-bezier(0.68, -0.55, 0.265, 1.55);
  
  &.active {
    opacity: 1;
    transform: scale(1) rotate(0deg);
  }
  
  &.delay-1 { transition-delay: 0s; }
  &.delay-2 { transition-delay: 0.2s; }
  &.delay-3 { transition-delay: 0.4s; }
  
  .star-icon {
    font-size: 64rpx;
    filter: drop-shadow(0 4rpx 8rpx rgba(255, 193, 7, 0.4));
  }
}

/* 统计数据 */
.stats-container {
  position: relative;
  background: #fff;
  border-radius: 20rpx;
  padding: 24rpx;
  margin-bottom: 24rpx;
  opacity: 0;
  transform: translateY(20rpx);
  transition: all 0.5s ease;
  
  &.show {
    opacity: 1;
    transform: translateY(0);
  }
}

.stat-row {
  display: flex;
  justify-content: space-around;
  
  &:not(:last-child) {
    margin-bottom: 24rpx;
    padding-bottom: 24rpx;
    border-bottom: 2rpx solid #f5f5f5;
  }
}

.stat-item {
  text-align: center;
  flex: 1;
  
  .stat-value {
    display: block;
    font-size: 40rpx;
    font-weight: bold;
    color: #333;
    margin-bottom: 8rpx;
  }
  
  .stat-label {
    font-size: 24rpx;
    color: #999;
  }
  
  &.correct .stat-value {
    color: #4caf50;
  }
  
  &.wrong .stat-value {
    color: #f44336;
  }
  
  &.accuracy .stat-value {
    color: #667eea;
  }
  
  &.streak .stat-value {
    color: #ff9800;
  }
}

/* 经验值 */
.exp-container {
  display: flex;
  justify-content: center;
  opacity: 0;
  transform: scale(0.8);
  transition: all 0.5s cubic-bezier(0.68, -0.55, 0.265, 1.55);
  
  &.show {
    opacity: 1;
    transform: scale(1);
  }
}

.exp-badge {
  display: flex;
  align-items: center;
  gap: 12rpx;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
  padding: 16rpx 32rpx;
  border-radius: 40rpx;
  box-shadow: 0 8rpx 24rpx rgba(102, 126, 234, 0.4);
  
  .exp-icon {
    font-size: 32rpx;
  }
  
  .exp-text {
    font-size: 32rpx;
    font-weight: bold;
  }
}

/* 完美通关特效 */
.perfect-effect {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  pointer-events: none;
}

.perfect-text {
  font-size: 48rpx;
  font-weight: bold;
  color: #ff9800;
  text-shadow: 0 4rpx 8rpx rgba(255, 152, 0, 0.4);
  animation: perfectPulse 1s ease-in-out infinite;
}

@keyframes perfectPulse {
  0%, 100% { transform: scale(1); }
  50% { transform: scale(1.1); }
}

.confetti-container {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  overflow: hidden;
}

.confetti {
  position: absolute;
  width: 16rpx;
  height: 16rpx;
  background: linear-gradient(135deg, #ff9800, #ff5722, #4caf50, #2196f3);
  border-radius: 4rpx;
  animation: confettiFall 2s ease-out forwards;
  animation-delay: var(--delay);
  left: calc(50% + (var(--delay, 0s) * 100));
  top: -20rpx;
}

@keyframes confettiFall {
  0% {
    transform: translateY(0) rotate(0deg);
    opacity: 1;
  }
  100% {
    transform: translateY(400rpx) rotate(720deg);
    opacity: 0;
  }
}
</style>
