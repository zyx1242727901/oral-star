<script setup lang="ts">
import { ref, watch } from 'vue'

interface Props {
  visible?: boolean
  title?: string
}

const props = withDefaults(defineProps<Props>(), {
  visible: false,
  title: '请输入家长密码'
})

const emit = defineEmits<{
  (e: 'update:visible', value: boolean): void
  (e: 'confirm', password: string): void
  (e: 'cancel'): void
}>()

// 密码输入
const password = ref('')
const errorMessage = ref('')
const isLoading = ref(false)

// 监听visible变化，重置状态
watch(() => props.visible, (newVal) => {
  if (newVal) {
    password.value = ''
    errorMessage.value = ''
    isLoading.value = false
  }
})

// 关闭弹窗
function handleClose() {
  emit('update:visible', false)
  emit('cancel')
}

// 确认密码
function handleConfirm() {
  if (!password.value) {
    errorMessage.value = '请输入密码'
    return
  }
  
  if (password.value.length < 4) {
    errorMessage.value = '密码至少4位'
    return
  }
  
  errorMessage.value = ''
  emit('confirm', password.value)
}

// 数字键盘输入
function handleNumberInput(num: string) {
  if (password.value.length < 6) {
    password.value += num
    errorMessage.value = ''
  }
}

// 删除
function handleDelete() {
  if (password.value.length > 0) {
    password.value = password.value.slice(0, -1)
    errorMessage.value = ''
  }
}
</script>

<template>
  <view class="password-modal" v-if="visible" @tap="handleClose">
    <view class="modal-content" @tap.stop>
      <!-- 标题 -->
      <view class="modal-header">
        <text class="modal-title">{{ title }}</text>
        <view class="close-btn" @tap="handleClose">
          <text class="close-icon">×</text>
        </view>
      </view>
      
      <!-- 密码显示 -->
      <view class="password-display">
        <view 
          v-for="i in 6" 
          :key="i" 
          class="password-dot"
          :class="{ 'filled': password.length >= i }"
        >
          <view class="dot" v-if="password.length >= i"></view>
        </view>
      </view>
      
      <!-- 错误提示 -->
      <view class="error-message" v-if="errorMessage">
        <text>{{ errorMessage }}</text>
      </view>
      
      <!-- 数字键盘 -->
      <view class="number-keyboard">
        <view class="keyboard-row">
          <view class="key" @tap="handleNumberInput('1')">1</view>
          <view class="key" @tap="handleNumberInput('2')">2</view>
          <view class="key" @tap="handleNumberInput('3')">3</view>
        </view>
        <view class="keyboard-row">
          <view class="key" @tap="handleNumberInput('4')">4</view>
          <view class="key" @tap="handleNumberInput('5')">5</view>
          <view class="key" @tap="handleNumberInput('6')">6</view>
        </view>
        <view class="keyboard-row">
          <view class="key" @tap="handleNumberInput('7')">7</view>
          <view class="key" @tap="handleNumberInput('8')">8</view>
          <view class="key" @tap="handleNumberInput('9')">9</view>
        </view>
        <view class="keyboard-row">
          <view class="key empty"></view>
          <view class="key" @tap="handleNumberInput('0')">0</view>
          <view class="key delete" @tap="handleDelete">
            <text class="delete-icon">⌫</text>
          </view>
        </view>
      </view>
      
      <!-- 确认按钮 -->
      <view class="confirm-btn" :class="{ 'disabled': password.length < 4 }" @tap="handleConfirm">
        <text class="confirm-text">确认</text>
      </view>
    </view>
  </view>
</template>

<style scoped lang="scss">
.password-modal {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: flex-end;
  justify-content: center;
  z-index: 1000;
}

.modal-content {
  width: 100%;
  background: #fff;
  border-radius: 32rpx 32rpx 0 0;
  padding: 32rpx;
  padding-bottom: calc(32rpx + env(safe-area-inset-bottom));
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 32rpx;
}

.modal-title {
  font-size: 32rpx;
  font-weight: bold;
  color: #333;
}

.close-btn {
  width: 48rpx;
  height: 48rpx;
  display: flex;
  align-items: center;
  justify-content: center;
}

.close-icon {
  font-size: 40rpx;
  color: #999;
}

.password-display {
  display: flex;
  justify-content: center;
  gap: 24rpx;
  margin-bottom: 24rpx;
}

.password-dot {
  width: 48rpx;
  height: 48rpx;
  border: 2rpx solid #ddd;
  border-radius: 8rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  
  &.filled {
    border-color: #667eea;
  }
  
  .dot {
    width: 20rpx;
    height: 20rpx;
    background: #333;
    border-radius: 50%;
  }
}

.error-message {
  text-align: center;
  color: #ff4d4f;
  font-size: 24rpx;
  margin-bottom: 24rpx;
}

.number-keyboard {
  margin-bottom: 24rpx;
}

.keyboard-row {
  display: flex;
  justify-content: center;
  gap: 24rpx;
  margin-bottom: 16rpx;
}

.key {
  width: 160rpx;
  height: 96rpx;
  background: #f5f5f5;
  border-radius: 16rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 40rpx;
  font-weight: 500;
  color: #333;
  
  &:active {
    background: #e0e0e0;
  }
  
  &.empty {
    background: transparent;
  }
  
  &.delete {
    background: #f5f5f5;
    
    .delete-icon {
      font-size: 36rpx;
    }
  }
}

.confirm-btn {
  height: 88rpx;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 44rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  
  &:active {
    opacity: 0.9;
  }
  
  &.disabled {
    opacity: 0.5;
  }
  
  .confirm-text {
    font-size: 32rpx;
    font-weight: bold;
    color: #fff;
  }
}
</style>
