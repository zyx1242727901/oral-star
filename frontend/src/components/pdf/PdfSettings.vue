<script setup lang="ts">
/**
 * PDF 设置组件
 * 配置 PDF 生成的各项参数
 */
import { ref, computed, watch } from 'vue'
import type { PdfSettings } from '@/types/pdf'

interface Props {
  /** 是否为 VIP 用户 */
  isVip?: boolean
  /** 今日剩余次数（免费用户） */
  remainingCount?: number
  /** 当前孩子的难度设置 */
  currentDifficulty?: string
}

const props = withDefaults(defineProps<Props>(), {
  isVip: false,
  remainingCount: 3,
  currentDifficulty: 'grade1'
})

const emit = defineEmits<{
  (e: 'change', settings: PdfSettings): void
  (e: 'generate'): void
}>()

// 题目数量选项
const questionCountOptions = [
  { value: 20, label: '20题' },
  { value: 50, label: '50题' },
  { value: 100, label: '100题' }
]

// 题型选项
const operationOptions = [
  { value: 'add', label: '加法', icon: '➕' },
  { value: 'sub', label: '减法', icon: '➖' },
  { value: 'mul', label: '乘法', icon: '✖️' },
  { value: 'div', label: '除法', icon: '➗' }
]

// 难度选项
const difficultyOptions = [
  { value: 'grade1', label: '一年级' },
  { value: 'grade2', label: '二年级' },
  { value: 'grade3', label: '三年级' },
  { value: 'grade4', label: '四年级' },
  { value: 'grade5', label: '五年级' },
  { value: 'grade6', label: '六年级' }
]

// 设置状态
const questionCount = ref<20 | 50 | 100>(20)
const selectedOperations = ref<string[]>(['add'])
const difficultyMode = ref<'follow' | 'manual'>('follow')
const manualDifficulty = ref(props.currentDifficulty)
const includeAnswer = ref(true)
const paperOrientation = ref<'portrait' | 'landscape'>('portrait')

// 计算当前设置
const currentSettings = computed<PdfSettings>(() => ({
  questionCount: questionCount.value,
  operations: selectedOperations.value as ('add' | 'sub' | 'mul' | 'div')[],
  difficultyMode: difficultyMode.value,
  difficulty: difficultyMode.value === 'manual' ? manualDifficulty.value : props.currentDifficulty,
  includeAnswer: includeAnswer.value,
  paperOrientation: paperOrientation.value
}))

// 监听设置变化
watch(currentSettings, (newSettings) => {
  emit('change', newSettings)
}, { deep: true, immediate: true })

// 切换题型选择
const toggleOperation = (op: string) => {
  const index = selectedOperations.value.indexOf(op)
  if (index === -1) {
    selectedOperations.value.push(op)
  } else if (selectedOperations.value.length > 1) {
    // 至少保留一个
    selectedOperations.value.splice(index, 1)
  }
}

// 检查题型是否选中
const isOperationSelected = (op: string) => {
  return selectedOperations.value.includes(op)
}

// 生成 PDF
const handleGenerate = () => {
  emit('generate')
}

// 是否可以生成
const canGenerate = computed(() => {
  return props.isVip || props.remainingCount > 0
})
</script>

<template>
  <view class="pdf-settings">
    <!-- 题目数量 -->
    <view class="setting-section">
      <view class="section-header">
        <text class="section-title">题目数量</text>
      </view>
      <view class="option-group">
        <view 
          v-for="option in questionCountOptions"
          :key="option.value"
          class="option-item"
          :class="{ active: questionCount === option.value }"
          @click="questionCount = option.value as 20 | 50 | 100"
        >
          <text class="option-label">{{ option.label }}</text>
        </view>
      </view>
    </view>

    <!-- 题型选择 -->
    <view class="setting-section">
      <view class="section-header">
        <text class="section-title">题型选择</text>
        <text class="section-hint">至少选择1个</text>
      </view>
      <view class="option-group operation-group">
        <view 
          v-for="option in operationOptions"
          :key="option.value"
          class="option-item operation-item"
          :class="{ active: isOperationSelected(option.value) }"
          @click="toggleOperation(option.value)"
        >
          <text class="option-icon">{{ option.icon }}</text>
          <text class="option-label">{{ option.label }}</text>
        </view>
      </view>
    </view>

    <!-- 难度选择 -->
    <view class="setting-section">
      <view class="section-header">
        <text class="section-title">难度选择</text>
      </view>
      <view class="difficulty-mode">
        <view 
          class="mode-item"
          :class="{ active: difficultyMode === 'follow' }"
          @click="difficultyMode = 'follow'"
        >
          <view class="radio-circle">
            <view v-if="difficultyMode === 'follow'" class="radio-dot"></view>
          </view>
          <text class="mode-label">跟随当前设置</text>
          <text class="mode-hint">（{{ difficultyOptions.find(d => d.value === currentDifficulty)?.label || '一年级' }}）</text>
        </view>
        <view 
          class="mode-item"
          :class="{ active: difficultyMode === 'manual' }"
          @click="difficultyMode = 'manual'"
        >
          <view class="radio-circle">
            <view v-if="difficultyMode === 'manual'" class="radio-dot"></view>
          </view>
          <text class="mode-label">手动选择</text>
        </view>
      </view>
      
      <!-- 手动选择难度 -->
      <view v-if="difficultyMode === 'manual'" class="manual-difficulty">
        <view class="option-group difficulty-group">
          <view 
            v-for="option in difficultyOptions"
            :key="option.value"
            class="option-item difficulty-item"
            :class="{ active: manualDifficulty === option.value }"
            @click="manualDifficulty = option.value"
          >
            <text class="option-label">{{ option.label }}</text>
          </view>
        </view>
      </view>
    </view>

    <!-- 答案页 -->
    <view class="setting-section">
      <view class="section-header">
        <text class="section-title">是否包含答案页</text>
      </view>
      <view class="switch-group">
        <view 
          class="switch-item"
          :class="{ active: includeAnswer }"
          @click="includeAnswer = true"
        >
          <text class="switch-label">是</text>
        </view>
        <view 
          class="switch-item"
          :class="{ active: !includeAnswer }"
          @click="includeAnswer = false"
        >
          <text class="switch-label">否</text>
        </view>
      </view>
    </view>

    <!-- 纸张方向 -->
    <view class="setting-section">
      <view class="section-header">
        <text class="section-title">纸张方向</text>
      </view>
      <view class="paper-group">
        <view 
          class="paper-item"
          :class="{ active: paperOrientation === 'portrait' }"
          @click="paperOrientation = 'portrait'"
        >
          <view class="paper-preview portrait">
            <view class="paper-lines">
              <view class="line"></view>
              <view class="line"></view>
              <view class="line"></view>
            </view>
          </view>
          <text class="paper-label">竖版</text>
        </view>
        <view 
          class="paper-item"
          :class="{ active: paperOrientation === 'landscape' }"
          @click="paperOrientation = 'landscape'"
        >
          <view class="paper-preview landscape">
            <view class="paper-lines">
              <view class="line"></view>
              <view class="line"></view>
            </view>
          </view>
          <text class="paper-label">横版</text>
        </view>
      </view>
    </view>

    <!-- 生成按钮 -->
    <view class="generate-section">
      <!-- 剩余次数提示（免费用户） -->
      <view v-if="!isVip" class="remaining-hint">
        <text class="remaining-text">
          今日剩余 <text class="remaining-count">{{ remainingCount }}</text> 次
        </text>
        <text class="upgrade-link" @click="$emit('upgrade')">升级会员无限制</text>
      </view>
      
      <button 
        class="btn-generate"
        :class="{ disabled: !canGenerate }"
        :disabled="!canGenerate"
        @click="handleGenerate"
      >
        <text class="btn-icon">📄</text>
        <text class="btn-text">{{ canGenerate ? '生成PDF' : '今日次数已用完' }}</text>
      </button>
    </view>
  </view>
</template>

<style scoped lang="scss">
.pdf-settings {
  padding: 24rpx;
}

/* 设置区块 */
.setting-section {
  margin-bottom: 32rpx;
  padding: 24rpx;
  background: #fff;
  border-radius: 16rpx;
  box-shadow: 0 2rpx 12rpx rgba(0, 0, 0, 0.04);
}

.section-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 20rpx;
}

.section-title {
  font-size: 30rpx;
  font-weight: 600;
  color: #333;
}

.section-hint {
  font-size: 24rpx;
  color: #999;
}

/* 选项组 */
.option-group {
  display: flex;
  flex-wrap: wrap;
  gap: 16rpx;
}

.option-item {
  flex: 1;
  min-width: 140rpx;
  padding: 20rpx 24rpx;
  background: #f5f6fa;
  border-radius: 12rpx;
  text-align: center;
  transition: all 0.3s ease;
  border: 2rpx solid transparent;
  
  &.active {
    background: linear-gradient(135deg, #e8f0fe 0%, #f0e8fe 100%);
    border-color: #667eea;
  }
  
  &:active {
    transform: scale(0.98);
  }
}

.option-icon {
  font-size: 32rpx;
  margin-right: 8rpx;
}

.option-label {
  font-size: 28rpx;
  color: #333;
}

/* 题型选项 */
.operation-group {
  .operation-item {
    display: flex;
    align-items: center;
    justify-content: center;
    min-width: 150rpx;
  }
}

/* 难度模式 */
.difficulty-mode {
  display: flex;
  flex-direction: column;
  gap: 16rpx;
}

.mode-item {
  display: flex;
  align-items: center;
  padding: 16rpx 0;
  
  &.active {
    .radio-dot {
      display: block;
    }
  }
}

.radio-circle {
  width: 36rpx;
  height: 36rpx;
  border: 2rpx solid #ddd;
  border-radius: 50%;
  margin-right: 16rpx;
  display: flex;
  align-items: center;
  justify-content: center;
}

.radio-dot {
  width: 20rpx;
  height: 20rpx;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 50%;
}

.mode-label {
  font-size: 28rpx;
  color: #333;
}

.mode-hint {
  font-size: 24rpx;
  color: #999;
  margin-left: 8rpx;
}

/* 手动选择难度 */
.manual-difficulty {
  margin-top: 16rpx;
  padding-top: 16rpx;
  border-top: 1rpx solid #f0f0f0;
}

.difficulty-group {
  .difficulty-item {
    flex: 0 0 auto;
    min-width: 120rpx;
    padding: 16rpx 20rpx;
  }
}

/* 开关组 */
.switch-group {
  display: flex;
  gap: 16rpx;
}

.switch-item {
  flex: 1;
  padding: 20rpx;
  background: #f5f6fa;
  border-radius: 12rpx;
  text-align: center;
  border: 2rpx solid transparent;
  transition: all 0.3s ease;
  
  &.active {
    background: linear-gradient(135deg, #e8f0fe 0%, #f0e8fe 100%);
    border-color: #667eea;
  }
}

.switch-label {
  font-size: 28rpx;
  color: #333;
}

/* 纸张方向 */
.paper-group {
  display: flex;
  gap: 32rpx;
  justify-content: center;
}

.paper-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 20rpx;
  border-radius: 16rpx;
  border: 2rpx solid transparent;
  transition: all 0.3s ease;
  
  &.active {
    border-color: #667eea;
    background: linear-gradient(135deg, #e8f0fe 0%, #f0e8fe 100%);
    
    .paper-preview {
      border-color: #667eea;
    }
  }
}

.paper-preview {
  background: #fff;
  border: 2rpx solid #ddd;
  border-radius: 8rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 12rpx;
  
  &.portrait {
    width: 80rpx;
    height: 110rpx;
  }
  
  &.landscape {
    width: 110rpx;
    height: 80rpx;
  }
}

.paper-lines {
  display: flex;
  flex-direction: column;
  gap: 8rpx;
  padding: 12rpx;
  width: 100%;
}

.line {
  height: 4rpx;
  background: #e0e0e0;
  border-radius: 2rpx;
}

.paper-label {
  font-size: 26rpx;
  color: #333;
}

/* 生成按钮区域 */
.generate-section {
  margin-top: 40rpx;
  padding: 0 24rpx;
}

.remaining-hint {
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 20rpx;
}

.remaining-text {
  font-size: 26rpx;
  color: #666;
}

.remaining-count {
  color: #f5a623;
  font-weight: bold;
}

.upgrade-link {
  font-size: 26rpx;
  color: #667eea;
  margin-left: 16rpx;
  text-decoration: underline;
}

.btn-generate {
  width: 100%;
  height: 96rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 48rpx;
  border: none;
  box-shadow: 0 8rpx 24rpx rgba(102, 126, 234, 0.3);
  
  &.disabled {
    background: #ccc;
    box-shadow: none;
  }
  
  &:active:not(.disabled) {
    transform: scale(0.98);
  }
}

.btn-icon {
  font-size: 36rpx;
  margin-right: 12rpx;
}

.btn-text {
  font-size: 32rpx;
  font-weight: bold;
  color: #fff;
}
</style>
