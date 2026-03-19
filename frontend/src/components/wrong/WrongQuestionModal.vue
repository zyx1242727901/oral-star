/**
 * 错题查看弹窗
 * 展示错题列表和统计信息
 */
<template>
  <view v-if="visible" class="modal-overlay" @click="handleClose">
    <view class="modal-container" @click.stop>
      <!-- 弹窗头部 -->
      <view class="modal-header">
        <text class="modal-title">错题本</text>
        <view class="close-btn" @click="handleClose">
          <text class="close-icon">×</text>
        </view>
      </view>
      
      <!-- 筛选栏 -->
      <view class="filter-bar">
        <scroll-view class="filter-scroll" scroll-x>
          <view class="filter-list">
            <view 
              v-for="option in filterOptions" 
              :key="option.value"
              class="filter-item"
              :class="{ active: currentFilter === option.value }"
              @click="handleFilterChange(option.value)"
            >
              <text>{{ option.label }}</text>
            </view>
          </view>
        </scroll-view>
      </view>
      
      <!-- 内容区域 -->
      <scroll-view class="modal-content" scroll-y @scrolltolower="handleLoadMore">
        <!-- 加载状态 -->
        <view v-if="loading && questions.length === 0" class="loading-state">
          <text class="loading-text">加载中...</text>
        </view>
        
        <!-- 加载失败 -->
        <view v-else-if="loadError" class="error-state">
          <text class="error-icon">😢</text>
          <text class="error-text">加载失败</text>
          <view class="retry-btn" @click="loadData">
            <text>重试</text>
          </view>
        </view>
        
        <!-- 统计信息 -->
        <WrongQuestionStats 
          v-if="!loading && stats" 
          :stats="stats" 
        />
        
        <!-- 错题列表 -->
        <WrongQuestionList 
          v-if="!loading"
          :questions="questions"
          :loading="loadingMore"
          :has-more="hasMore"
          @item-click="handleItemClick"
          @load-more="handleLoadMore"
        />
      </scroll-view>
      
      <!-- 底部操作栏 -->
      <view v-if="questions.length > 0" class="modal-footer">
        <button class="action-btn practice-btn" @click="handlePractice">
          <text class="btn-icon">📝</text>
          <text class="btn-text">错题练习</text>
        </button>
        <button class="action-btn clear-btn" @click="handleClear">
          <text class="btn-icon">🗑️</text>
          <text class="btn-text">清空错题</text>
        </button>
      </view>
    </view>
  </view>
</template>

<script setup lang="ts">
import { ref, watch, computed } from 'vue'
import { getWrongQuestionList, getWrongQuestionStats, practiceWrongQuestions, clearWrongBook } from '@/api/wrong'
import type { WrongQuestion, WrongQuestionStats, QuestionType } from '@/types/wrong'
import { QUESTION_TYPE_OPTIONS } from '@/types/wrong'
import WrongQuestionStats from './WrongQuestionStats.vue'
import WrongQuestionList from './WrongQuestionList.vue'

interface Props {
  visible: boolean
  childId: number
}

const props = withDefaults(defineProps<Props>(), {
  visible: false,
  childId: 0
})

const emit = defineEmits<{
  (e: 'update:visible', value: boolean): void
  (e: 'practice', sessionId: string): void
  (e: 'itemClick', question: WrongQuestion): void
}>()

// 状态
const loading = ref(false)
const loadingMore = ref(false)
const loadError = ref(false)
const questions = ref<WrongQuestion[]>([])
const stats = ref<WrongQuestionStats | null>(null)
const currentFilter = ref<QuestionType | 'all'>('all')
const currentPage = ref(1)
const pageSize = 10
const total = ref(0)

// 筛选选项
const filterOptions = QUESTION_TYPE_OPTIONS

// 是否有更多数据
const hasMore = computed(() => {
  return questions.value.length < total.value
})

// 监听弹窗显示
watch(() => props.visible, (newVal) => {
  if (newVal && props.childId) {
    loadData()
  }
})

// 加载数据
const loadData = async () => {
  if (!props.childId) return
  
  loading.value = true
  loadError.value = false
  currentPage.value = 1
  
  try {
    // 并行加载统计和列表
    const [statsRes, listRes] = await Promise.all([
      getWrongQuestionStats(props.childId),
      getWrongQuestionList({
        childId: props.childId,
        questionType: currentFilter.value,
        page: 1,
        pageSize
      })
    ])
    
    stats.value = statsRes
    questions.value = listRes.list
    total.value = listRes.total
  } catch (err) {
    console.error('加载错题数据失败:', err)
    loadError.value = true
  } finally {
    loading.value = false
  }
}

// 加载更多
const handleLoadMore = async () => {
  if (loadingMore.value || !hasMore.value) return
  
  loadingMore.value = true
  currentPage.value++
  
  try {
    const res = await getWrongQuestionList({
      childId: props.childId,
      questionType: currentFilter.value,
      page: currentPage.value,
      pageSize
    })
    
    questions.value = [...questions.value, ...res.list]
    total.value = res.total
  } catch (err) {
    console.error('加载更多失败:', err)
    currentPage.value--
  } finally {
    loadingMore.value = false
  }
}

// 筛选变化
const handleFilterChange = (filter: QuestionType | 'all') => {
  if (currentFilter.value === filter) return
  currentFilter.value = filter
  loadData()
}

// 点击错题项
const handleItemClick = (question: WrongQuestion) => {
  emit('itemClick', question)
}

// 错题练习
const handlePractice = async () => {
  if (!props.childId) return
  
  try {
    uni.showLoading({ title: '准备练习...' })
    const res = await practiceWrongQuestions(props.childId)
    uni.hideLoading()
    
    emit('update:visible', false)
    emit('practice', res.sessionId)
  } catch (err) {
    uni.hideLoading()
    uni.showToast({
      title: '准备练习失败',
      icon: 'none'
    })
  }
}

// 清空错题
const handleClear = () => {
  uni.showModal({
    title: '确认清空',
    content: '清空后错题数据将无法恢复，确定要清空吗？',
    success: async (res) => {
      if (res.confirm) {
        try {
          uni.showLoading({ title: '清空中...' })
          await clearWrongBook(props.childId)
          uni.hideLoading()
          
          uni.showToast({
            title: '已清空',
            icon: 'success'
          })
          
          // 重新加载数据
          loadData()
        } catch (err) {
          uni.hideLoading()
          uni.showToast({
            title: '清空失败',
            icon: 'none'
          })
        }
      }
    }
  })
}

// 关闭弹窗
const handleClose = () => {
  emit('update:visible', false)
}
</script>

<style lang="scss" scoped>
.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: flex-end;
  z-index: 1000;
}

.modal-container {
  width: 100%;
  max-height: 85vh;
  background: #f5f6fa;
  border-radius: 32rpx 32rpx 0 0;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

/* 弹窗头部 */
.modal-header {
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  padding: 32rpx;
  background: #fff;
  border-bottom: 1rpx solid #f0f0f0;
}

.modal-title {
  font-size: 34rpx;
  font-weight: bold;
  color: #333;
}

.close-btn {
  position: absolute;
  right: 24rpx;
  top: 50%;
  transform: translateY(-50%);
  width: 56rpx;
  height: 56rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f5f5f5;
  border-radius: 50%;
}

.close-icon {
  font-size: 36rpx;
  color: #999;
}

/* 筛选栏 */
.filter-bar {
  background: #fff;
  padding: 16rpx 0;
  border-bottom: 1rpx solid #f0f0f0;
}

.filter-scroll {
  white-space: nowrap;
}

.filter-list {
  display: inline-flex;
  padding: 0 24rpx;
  gap: 16rpx;
}

.filter-item {
  display: inline-flex;
  padding: 12rpx 24rpx;
  background: #f5f5f5;
  border-radius: 24rpx;
  font-size: 26rpx;
  color: #666;
  
  &.active {
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    color: #fff;
  }
}

/* 内容区域 */
.modal-content {
  flex: 1;
  overflow-y: auto;
  padding-bottom: 24rpx;
}

/* 加载状态 */
.loading-state,
.error-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 80rpx 0;
}

.loading-text {
  font-size: 28rpx;
  color: #999;
}

.error-icon {
  font-size: 64rpx;
  margin-bottom: 16rpx;
}

.error-text {
  font-size: 28rpx;
  color: #666;
  margin-bottom: 24rpx;
}

.retry-btn {
  padding: 16rpx 48rpx;
  background: #667eea;
  border-radius: 32rpx;
  
  text {
    font-size: 28rpx;
    color: #fff;
  }
}

/* 底部操作栏 */
.modal-footer {
  display: flex;
  gap: 24rpx;
  padding: 24rpx;
  background: #fff;
  border-top: 1rpx solid #f0f0f0;
}

.action-btn {
  flex: 1;
  height: 88rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 44rpx;
  border: none;
  
  &.practice-btn {
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    
    .btn-text {
      color: #fff;
    }
  }
  
  &.clear-btn {
    background: #f5f5f5;
    
    .btn-text {
      color: #666;
    }
  }
}

.btn-icon {
  font-size: 32rpx;
  margin-right: 8rpx;
}

.btn-text {
  font-size: 28rpx;
}
</style>
