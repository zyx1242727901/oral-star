/**
 * 邀请海报组件
 * 使用 Canvas 本地生成邀请海报
 */
<template>
  <view v-if="visible" class="poster-overlay" @click="handleClose">
    <view class="poster-container" @click.stop>
      <!-- 海报预览 -->
      <view class="poster-preview">
        <canvas 
          canvas-id="invitePoster" 
          id="invitePoster"
          class="poster-canvas"
          :style="{ width: canvasWidth + 'px', height: canvasHeight + 'px' }"
        ></canvas>
        
        <!-- 生成中遮罩 -->
        <view v-if="generating" class="generating-mask">
          <text class="generating-text">生成中...</text>
        </view>
      </view>
      
      <!-- 操作按钮 -->
      <view class="poster-actions">
        <button class="action-btn save-btn" @click="handleSave" :disabled="generating">
          <text class="btn-icon">💾</text>
          <text class="btn-text">保存到相册</text>
        </button>
        <button class="action-btn share-btn" @click="handleShare" :disabled="generating">
          <text class="btn-icon">📤</text>
          <text class="btn-text">分享海报</text>
        </button>
      </view>
      
      <!-- 关闭按钮 -->
      <view class="close-btn" @click="handleClose">
        <text class="close-icon">×</text>
      </view>
    </view>
  </view>
</template>

<script setup lang="ts">
import { ref, watch, nextTick } from 'vue'

interface Props {
  visible: boolean
  inviteCode: string
  nickname?: string
  avatarUrl?: string
}

const props = withDefaults(defineProps<Props>(), {
  visible: false,
  inviteCode: '',
  nickname: '口算星球用户',
  avatarUrl: ''
})

const emit = defineEmits<{
  (e: 'update:visible', value: boolean): void
  (e: 'saved'): void
}>()

// Canvas 尺寸（2倍图保证清晰度）
const canvasWidth = 300
const canvasHeight = 450
const scale = 2

// 状态
const generating = ref(false)
const posterPath = ref('')

// 监听显示状态
watch(() => props.visible, async (newVal) => {
  if (newVal && props.inviteCode) {
    await nextTick()
    generatePoster()
  }
})

// 生成海报
const generatePoster = async () => {
  generating.value = true
  
  try {
    const ctx = uni.createCanvasContext('invitePoster')
    
    // 设置缩放
    ctx.scale(scale, scale)
    
    // 绘制背景渐变
    const gradient = ctx.createLinearGradient(0, 0, 0, canvasHeight / scale)
    gradient.addColorStop(0, '#667eea')
    gradient.addColorStop(0.4, '#764ba2')
    gradient.addColorStop(1, '#f5f6fa')
    ctx.setFillStyle(gradient)
    ctx.fillRect(0, 0, canvasWidth / scale, canvasHeight / scale)
    
    // 绘制顶部装饰圆
    ctx.setFillStyle('rgba(255, 255, 255, 0.1)')
    ctx.beginPath()
    ctx.arc(-20, -20, 80, 0, Math.PI * 2)
    ctx.fill()
    ctx.beginPath()
    ctx.arc(canvasWidth / scale + 30, 50, 60, 0, Math.PI * 2)
    ctx.fill()
    
    // 绘制标题
    ctx.setFillStyle('#ffffff')
    ctx.setFontSize(18)
    ctx.setTextAlign('center')
    ctx.fillText('口算星球', canvasWidth / scale / 2, 40)
    
    ctx.setFontSize(12)
    ctx.fillText('让孩子爱上口算', canvasWidth / scale / 2, 58)
    
    // 绘制白色卡片背景
    const cardY = 75
    const cardHeight = 120
    ctx.setFillStyle('#ffffff')
    roundRect(ctx, 15, cardY, canvasWidth / scale - 30, cardHeight, 12)
    ctx.fill()
    
    // 绘制头像占位
    ctx.setFillStyle('#e8f0fe')
    ctx.beginPath()
    ctx.arc(canvasWidth / scale / 2, cardY + 35, 25, 0, Math.PI * 2)
    ctx.fill()
    
    // 绘制头像图标
    ctx.setFillStyle('#667eea')
    ctx.setFontSize(20)
    ctx.setTextAlign('center')
    ctx.fillText('👤', canvasWidth / scale / 2, cardY + 42)
    
    // 绘制昵称
    ctx.setFillStyle('#333333')
    ctx.setFontSize(14)
    ctx.fillText(props.nickname || '口算星球用户', canvasWidth / scale / 2, cardY + 75)
    
    // 绘制邀请文案
    ctx.setFillStyle('#666666')
    ctx.setFontSize(11)
    ctx.fillText('邀请你一起来练口算', canvasWidth / scale / 2, cardY + 95)
    
    // 绘制邀请码区域
    const codeY = cardY + cardHeight + 15
    ctx.setFillStyle('#ffffff')
    roundRect(ctx, 15, codeY, canvasWidth / scale - 30, 55, 12)
    ctx.fill()
    
    // 绘制邀请码标签
    ctx.setFillStyle('#999999')
    ctx.setFontSize(10)
    ctx.fillText('专属邀请码', canvasWidth / scale / 2, codeY + 18)
    
    // 绘制邀请码
    ctx.setFillStyle('#667eea')
    ctx.setFontSize(20)
    ctx.fillText(props.inviteCode, canvasWidth / scale / 2, codeY + 42)
    
    // 绘制奖励说明
    const rewardY = codeY + 65
    ctx.setFillStyle('#ffffff')
    roundRect(ctx, 15, rewardY, canvasWidth / scale - 30, 45, 12)
    ctx.fill()
    
    ctx.setFillStyle('#52c41a')
    ctx.setFontSize(11)
    ctx.fillText('🎁 双方各得3天VIP', canvasWidth / scale / 2, rewardY + 28)
    
    // 绘制底部说明
    ctx.setFillStyle('#999999')
    ctx.setFontSize(9)
    ctx.fillText('长按识别小程序码', canvasWidth / scale / 2, canvasHeight / scale - 25)
    ctx.fillText('或搜索"口算星球"小程序', canvasWidth / scale / 2, canvasHeight / scale - 12)
    
    // 绘制完成
    ctx.draw(false, () => {
      generating.value = false
    })
    
  } catch (err) {
    console.error('生成海报失败:', err)
    generating.value = false
    uni.showToast({
      title: '生成失败，请重试',
      icon: 'none'
    })
  }
}

// 绘制圆角矩形
const roundRect = (
  ctx: UniApp.CanvasContext, 
  x: number, 
  y: number, 
  w: number, 
  h: number, 
  r: number
) => {
  ctx.beginPath()
  ctx.moveTo(x + r, y)
  ctx.lineTo(x + w - r, y)
  ctx.arcTo(x + w, y, x + w, y + r, r)
  ctx.lineTo(x + w, y + h - r)
  ctx.arcTo(x + w, y + h, x + w - r, y + h, r)
  ctx.lineTo(x + r, y + h)
  ctx.arcTo(x, y + h, x, y + h - r, r)
  ctx.lineTo(x, y + r)
  ctx.arcTo(x, y, x + r, y, r)
  ctx.closePath()
}

// 保存到相册
const handleSave = async () => {
  if (generating.value) return
  
  try {
    // 先获取授权
    const authRes = await uni.getSetting({})
    const hasAuth = authRes.authSetting?.['scope.writePhotosAlbum']
    
    if (hasAuth === false) {
      // 用户之前拒绝过，引导去设置页
      uni.showModal({
        title: '提示',
        content: '需要您授权保存图片到相册',
        confirmText: '去设置',
        success: (res) => {
          if (res.confirm) {
            uni.openSetting({})
          }
        }
      })
      return
    }
    
    if (hasAuth === undefined) {
      // 首次请求授权
      await uni.authorize({ scope: 'scope.writePhotosAlbum' })
    }
    
    // 将 canvas 转为图片
    const canvasRes = await new Promise<UniApp.CanvasToTempFilePathRes>((resolve, reject) => {
      uni.canvasToTempFilePath({
        canvasId: 'invitePoster',
        width: canvasWidth * scale,
        height: canvasHeight * scale,
        destWidth: canvasWidth * scale,
        destHeight: canvasHeight * scale,
        success: resolve,
        fail: reject
      })
    })
    
    posterPath.value = canvasRes.tempFilePath
    
    // 保存到相册
    await uni.saveImageToPhotosAlbum({
      filePath: posterPath.value
    })
    
    uni.showToast({
      title: '已保存到相册',
      icon: 'success'
    })
    
    emit('saved')
    
  } catch (err: any) {
    console.error('保存失败:', err)
    if (err.errMsg?.includes('auth deny')) {
      uni.showToast({
        title: '请授权保存图片',
        icon: 'none'
      })
    } else {
      uni.showToast({
        title: '保存失败',
        icon: 'none'
      })
    }
  }
}

// 分享海报
const handleShare = async () => {
  if (generating.value) return
  
  // #ifdef MP-WEIXIN
  uni.showToast({
    title: '请长按海报分享',
    icon: 'none'
  })
  // #endif
  
  // #ifndef MP-WEIXIN
  // 其他平台先保存再提示分享
  await handleSave()
  uni.showToast({
    title: '已保存，请从相册分享',
    icon: 'none'
  })
  // #endif
}

// 关闭弹窗
const handleClose = () => {
  emit('update:visible', false)
}
</script>

<style lang="scss" scoped>
.poster-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.7);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
}

.poster-container {
  position: relative;
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 24rpx;
}

/* 海报预览 */
.poster-preview {
  position: relative;
  border-radius: 24rpx;
  overflow: hidden;
  box-shadow: 0 16rpx 48rpx rgba(0, 0, 0, 0.3);
}

.poster-canvas {
  display: block;
}

.generating-mask {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(255, 255, 255, 0.9);
  display: flex;
  align-items: center;
  justify-content: center;
}

.generating-text {
  font-size: 28rpx;
  color: #667eea;
}

/* 操作按钮 */
.poster-actions {
  display: flex;
  gap: 24rpx;
  margin-top: 32rpx;
}

.action-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 20rpx 40rpx;
  border-radius: 40rpx;
  border: none;
  
  &.save-btn {
    background: #fff;
    
    .btn-text {
      color: #333;
    }
  }
  
  &.share-btn {
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    
    .btn-text {
      color: #fff;
    }
  }
  
  &[disabled] {
    opacity: 0.6;
  }
}

.btn-icon {
  font-size: 28rpx;
  margin-right: 8rpx;
}

.btn-text {
  font-size: 28rpx;
}

/* 关闭按钮 */
.close-btn {
  position: absolute;
  top: -20rpx;
  right: -20rpx;
  width: 56rpx;
  height: 56rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(255, 255, 255, 0.9);
  border-radius: 50%;
}

.close-icon {
  font-size: 36rpx;
  color: #666;
}
</style>
