/**
 * 多孩管理页
 * 管理多个孩子档案
 */
<template>
  <view class="children-page">
    <!-- 导航栏 -->
    <view class="nav-bar">
      <view class="nav-back" @click="handleBack">
        <text class="back-icon">←</text>
      </view>
      <view class="nav-title">孩子管理</view>
      <view class="nav-right"></view>
    </view>
    
    <!-- 页面内容 -->
    <scroll-view class="page-content" scroll-y>
      <!-- 加载状态 -->
      <view v-if="loading" class="loading-state">
        <text class="loading-text">加载中...</text>
      </view>
      
      <!-- 错误状态 -->
      <view v-else-if="error" class="error-state">
        <text class="error-icon">😔</text>
        <text class="error-text">{{ error }}</text>
        <button class="retry-btn" @click="loadChildren">重试</button>
      </view>
      
      <!-- 孩子列表 -->
      <view v-else class="children-list">
        <!-- 孩子卡片 -->
        <view 
          v-for="child in children" 
          :key="child.id" 
          class="child-card"
          :class="{ 
            active: child.isActive, 
            frozen: child.isFrozen 
          }"
        >
          <!-- 激活标识 -->
          <view v-if="child.isActive" class="active-badge">
            <text>当前</text>
          </view>
          
          <!-- 冻结标识 -->
          <view v-if="child.isFrozen" class="frozen-badge">
            <text class="frozen-icon">🔒</text>
          </view>
          
          <!-- 卡片内容 -->
          <view class="card-content">
            <!-- 头像 -->
            <view class="child-avatar">
              <text class="avatar-emoji">{{ child.avatar || '👦' }}</text>
            </view>
            
            <!-- 信息 -->
            <view class="child-info">
              <text class="child-name">{{ child.name }}</text>
              <text class="child-grade">{{ getGradeLabel(child.grade) }}</text>
              <view class="child-level">
                <text class="level-icon">⭐</text>
                <text class="level-text">Lv.{{ child.level || 1 }}</text>
              </view>
            </view>
            
            <!-- 操作按钮 -->
            <view class="card-actions">
              <button 
                v-if="!child.isActive && !child.isFrozen"
                class="action-btn switch-btn"
                @click="handleSwitch(child)"
              >
                切换
              </button>
              <button 
                v-if="child.isFrozen"
                class="action-btn upgrade-btn"
                @click="handleUpgrade"
              >
                解锁
              </button>
              <button 
                class="action-btn edit-btn"
                @click="handleEdit(child)"
              >
                编辑
              </button>
            </view>
          </view>
        </view>
        
        <!-- 添加孩子按钮 -->
        <view 
          v-if="children.length < maxChildren" 
          class="add-child-card"
          @click="handleAdd"
        >
          <view class="add-icon">+</view>
          <text class="add-text">添加孩子</text>
          <text class="add-hint">最多可添加{{ maxChildren }}个孩子</text>
        </view>
      </view>
    </scroll-view>
    
    <!-- 编辑弹窗 -->
    <view v-if="editModal.show" class="modal-overlay" @click="closeEditModal">
      <view class="edit-modal" @click.stop>
        <view class="modal-header">
          <text class="modal-title">{{ editModal.isNew ? '添加孩子' : '编辑孩子' }}</text>
          <view class="modal-close" @click="closeEditModal">×</view>
        </view>
        
        <view class="modal-body">
          <!-- 头像选择 -->
          <view class="form-item">
            <text class="form-label">头像</text>
            <view class="avatar-grid">
              <view 
                v-for="avatar in avatarOptions" 
                :key="avatar"
                class="avatar-option"
                :class="{ selected: editForm.avatar === avatar }"
                @click="editForm.avatar = avatar"
              >
                <text>{{ avatar }}</text>
              </view>
            </view>
          </view>
          
          <!-- 姓名 -->
          <view class="form-item">
            <text class="form-label">姓名</text>
            <input 
              v-model="editForm.name"
              class="form-input"
              placeholder="请输入孩子姓名"
              maxlength="10"
            />
          </view>
          
          <!-- 年级 -->
          <view class="form-item">
            <text class="form-label">年级</text>
            <view class="grade-grid">
              <view 
                v-for="grade in gradeOptions" 
                :key="grade.value"
                class="grade-option"
                :class="{ selected: editForm.grade === grade.value }"
                @click="editForm.grade = grade.value"
              >
                <text>{{ grade.label }}</text>
              </view>
            </view>
          </view>
          
          <!-- 每日目标 -->
          <view class="form-item">
            <text class="form-label">每日目标（题）</text>
            <view class="goal-selector">
              <view 
                v-for="goal in goalOptions" 
                :key="goal"
                class="goal-option"
                :class="{ selected: editForm.dailyGoal === goal }"
                @click="editForm.dailyGoal = goal"
              >
                <text>{{ goal }}</text>
              </view>
            </view>
          </view>
        </view>
        
        <view class="modal-footer">
          <!-- 删除按钮（编辑模式且不是唯一孩子时显示） -->
          <button 
            v-if="!editModal.isNew && children.length > 1"
            class="delete-btn"
            @click="handleDelete"
          >
            删除
          </button>
          <view class="footer-right">
            <button class="cancel-btn" @click="closeEditModal">取消</button>
            <button class="save-btn" @click="handleSave">保存</button>
          </view>
        </view>
      </view>
    </view>
    
    <!-- 删除确认弹窗 -->
    <view v-if="deleteConfirm.show" class="modal-overlay">
      <view class="confirm-modal">
        <view class="confirm-icon">⚠️</view>
        <text class="confirm-title">确认删除</text>
        <text class="confirm-desc">删除后该孩子的所有数据将无法恢复，确定要删除吗？</text>
        <view class="confirm-actions">
          <button class="confirm-cancel" @click="deleteConfirm.show = false">取消</button>
          <button class="confirm-delete" @click="confirmDelete">确认删除</button>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { getChildren, createChild, updateChild, deleteChild, switchChild } from '@/api/child'
import type { ChildInfo, CreateChildRequest, UpdateChildRequest } from '@/types/child'
import { GRADE_OPTIONS, AVATAR_OPTIONS } from '@/types/child'

// 最大孩子数量
const maxChildren = 3

// 加载状态
const loading = ref(false)
const error = ref('')

// 孩子列表
const children = ref<ChildInfo[]>([])

// 年级选项
const gradeOptions = GRADE_OPTIONS

// 头像选项
const avatarOptions = AVATAR_OPTIONS

// 每日目标选项
const goalOptions = [10, 20, 30, 50, 100]

// 编辑弹窗
const editModal = reactive({
  show: false,
  isNew: false,
  childId: 0
})

// 编辑表单
const editForm = reactive({
  name: '',
  avatar: '👦',
  grade: 1,
  dailyGoal: 20
})

// 删除确认弹窗
const deleteConfirm = reactive({
  show: false,
  childId: 0
})

// 获取年级标签
const getGradeLabel = (grade?: number): string => {
  if (!grade) return '未设置'
  const option = gradeOptions.find(g => g.value === grade)
  return option ? option.label : '未设置'
}

// 加载孩子列表
const loadChildren = async () => {
  loading.value = true
  error.value = ''
  
  try {
    const list = await getChildren()
    children.value = list
  } catch (err: any) {
    console.error('加载孩子列表失败:', err)
    error.value = err.message || '加载失败，请重试'
  } finally {
    loading.value = false
  }
}

// 切换孩子
const handleSwitch = async (child: ChildInfo) => {
  if (child.isFrozen) {
    handleUpgrade()
    return
  }
  
  try {
    await switchChild(child.id)
    
    // 更新本地状态
    children.value.forEach(c => {
      c.isActive = c.id === child.id
    })
    
    // 保存当前孩子ID到本地存储
    uni.setStorageSync('currentChildId', child.id)
    
    uni.showToast({
      title: `已切换到${child.name}`,
      icon: 'success'
    })
  } catch (err: any) {
    console.error('切换孩子失败:', err)
    uni.showToast({
      title: err.message || '切换失败，请重试',
      icon: 'none'
    })
  }
}

// 升级会员
const handleUpgrade = () => {
  uni.navigateTo({
    url: '/pages/vip/index'
  })
}

// 编辑孩子
const handleEdit = (child: ChildInfo) => {
  editModal.show = true
  editModal.isNew = false
  editModal.childId = child.id
  
  editForm.name = child.name
  editForm.avatar = child.avatar || '👦'
  editForm.grade = child.grade || 1
  editForm.dailyGoal = child.dailyGoal || 20
}

// 添加孩子
const handleAdd = () => {
  editModal.show = true
  editModal.isNew = true
  editModal.childId = 0
  
  // 重置表单
  editForm.name = ''
  editForm.avatar = '👦'
  editForm.grade = 1
  editForm.dailyGoal = 20
}

// 关闭编辑弹窗
const closeEditModal = () => {
  editModal.show = false
}

// 保存
const handleSave = async () => {
  // 验证
  if (!editForm.name.trim()) {
    uni.showToast({
      title: '请输入孩子姓名',
      icon: 'none'
    })
    return
  }
  
  try {
    if (editModal.isNew) {
      // 创建孩子
      const data: CreateChildRequest = {
        name: editForm.name.trim(),
        avatar: editForm.avatar,
        grade: editForm.grade,
        dailyGoal: editForm.dailyGoal
      }
      
      await createChild(data)
      
      uni.showToast({
        title: '添加成功',
        icon: 'success'
      })
    } else {
      // 更新孩子
      const data: UpdateChildRequest = {
        name: editForm.name.trim(),
        avatar: editForm.avatar,
        grade: editForm.grade,
        dailyGoal: editForm.dailyGoal
      }
      
      await updateChild(editModal.childId, data)
      
      uni.showToast({
        title: '保存成功',
        icon: 'success'
      })
    }
    
    closeEditModal()
    loadChildren()
  } catch (err: any) {
    console.error('保存失败:', err)
    uni.showToast({
      title: err.message || '保存失败，请重试',
      icon: 'none'
    })
  }
}

// 删除孩子
const handleDelete = () => {
  deleteConfirm.show = true
  deleteConfirm.childId = editModal.childId
}

// 确认删除
const confirmDelete = async () => {
  try {
    await deleteChild(deleteConfirm.childId)
    
    uni.showToast({
      title: '删除成功',
      icon: 'success'
    })
    
    deleteConfirm.show = false
    closeEditModal()
    loadChildren()
  } catch (err: any) {
    console.error('删除失败:', err)
    uni.showToast({
      title: err.message || '删除失败，请重试',
      icon: 'none'
    })
  }
}

// 返回上一页
const handleBack = () => {
  uni.navigateBack()
}

onMounted(() => {
  loadChildren()
})
</script>

<style lang="scss" scoped>
.children-page {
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
  width: 80rpx;
  height: 80rpx;
  display: flex;
  align-items: center;
  justify-content: center;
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

/* 页面内容 */
.page-content {
  height: calc(100vh - 88rpx - var(--status-bar-height, 44px));
  padding: 24rpx;
}

/* 加载状态 */
.loading-state {
  display: flex;
  align-items: center;
  justify-content: center;
  height: 400rpx;
}

.loading-text {
  font-size: 28rpx;
  color: #999;
}

/* 错误状态 */
.error-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 400rpx;
}

.error-icon {
  font-size: 80rpx;
  margin-bottom: 24rpx;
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
  border: none;
  font-size: 28rpx;
  color: #fff;
}

/* 孩子列表 */
.children-list {
  display: flex;
  flex-direction: column;
  gap: 24rpx;
}

/* 孩子卡片 */
.child-card {
  position: relative;
  background: #fff;
  border-radius: 24rpx;
  padding: 24rpx;
  box-shadow: 0 4rpx 16rpx rgba(0, 0, 0, 0.05);
  
  &.active {
    border: 3rpx solid #667eea;
    background: linear-gradient(135deg, #f8f9ff 0%, #fff 100%);
  }
  
  &.frozen {
    opacity: 0.7;
    background: #f5f5f5;
  }
}

.active-badge {
  position: absolute;
  top: 0;
  right: 24rpx;
  padding: 8rpx 20rpx;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 0 0 12rpx 12rpx;
  
  text {
    font-size: 22rpx;
    color: #fff;
  }
}

.frozen-badge {
  position: absolute;
  top: 24rpx;
  right: 24rpx;
}

.frozen-icon {
  font-size: 32rpx;
}

.card-content {
  display: flex;
  align-items: center;
}

.child-avatar {
  width: 100rpx;
  height: 100rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #e8f0fe 0%, #f0e8fe 100%);
  border-radius: 50%;
  margin-right: 20rpx;
}

.avatar-emoji {
  font-size: 48rpx;
}

.child-info {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.child-name {
  font-size: 32rpx;
  font-weight: bold;
  color: #333;
  margin-bottom: 8rpx;
}

.child-grade {
  font-size: 26rpx;
  color: #666;
  margin-bottom: 8rpx;
}

.child-level {
  display: flex;
  align-items: center;
}

.level-icon {
  font-size: 24rpx;
  margin-right: 4rpx;
}

.level-text {
  font-size: 24rpx;
  color: #ffa500;
  font-weight: 500;
}

.card-actions {
  display: flex;
  flex-direction: column;
  gap: 12rpx;
}

.action-btn {
  min-width: 120rpx;
  height: 56rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 28rpx;
  border: none;
  font-size: 24rpx;
  
  &.switch-btn {
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    color: #fff;
  }
  
  &.upgrade-btn {
    background: linear-gradient(135deg, #ffd54f 0%, #ffb300 100%);
    color: #333;
  }
  
  &.edit-btn {
    background: #f5f6fa;
    color: #666;
  }
}

/* 添加孩子卡片 */
.add-child-card {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 48rpx;
  background: #fff;
  border-radius: 24rpx;
  border: 3rpx dashed #ddd;
  
  &:active {
    background: #f8f9fa;
  }
}

.add-icon {
  width: 80rpx;
  height: 80rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 50%;
  font-size: 48rpx;
  color: #fff;
  margin-bottom: 16rpx;
}

.add-text {
  font-size: 30rpx;
  font-weight: 500;
  color: #333;
  margin-bottom: 8rpx;
}

.add-hint {
  font-size: 24rpx;
  color: #999;
}

/* 弹窗 */
.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
}

/* 编辑弹窗 */
.edit-modal {
  width: 640rpx;
  max-height: 80vh;
  background: #fff;
  border-radius: 24rpx;
  overflow: hidden;
}

.modal-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 24rpx 32rpx;
  border-bottom: 1rpx solid #f0f0f0;
}

.modal-title {
  font-size: 32rpx;
  font-weight: bold;
  color: #333;
}

.modal-close {
  width: 48rpx;
  height: 48rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 40rpx;
  color: #999;
}

.modal-body {
  padding: 24rpx 32rpx;
  max-height: 60vh;
  overflow-y: auto;
}

.form-item {
  margin-bottom: 24rpx;
}

.form-label {
  display: block;
  font-size: 28rpx;
  font-weight: 500;
  color: #333;
  margin-bottom: 12rpx;
}

.form-input {
  width: 100%;
  height: 80rpx;
  padding: 0 24rpx;
  background: #f5f6fa;
  border-radius: 16rpx;
  font-size: 28rpx;
  color: #333;
}

/* 头像选择 */
.avatar-grid {
  display: grid;
  grid-template-columns: repeat(6, 1fr);
  gap: 16rpx;
}

.avatar-option {
  aspect-ratio: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f5f6fa;
  border-radius: 16rpx;
  font-size: 36rpx;
  border: 3rpx solid transparent;
  
  &.selected {
    border-color: #667eea;
    background: #e8f0fe;
  }
}

/* 年级选择 */
.grade-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 16rpx;
}

.grade-option {
  padding: 16rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f5f6fa;
  border-radius: 12rpx;
  font-size: 26rpx;
  color: #333;
  border: 3rpx solid transparent;
  
  &.selected {
    border-color: #667eea;
    background: #e8f0fe;
    color: #667eea;
  }
}

/* 目标选择 */
.goal-selector {
  display: flex;
  gap: 16rpx;
}

.goal-option {
  flex: 1;
  padding: 16rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f5f6fa;
  border-radius: 12rpx;
  font-size: 26rpx;
  color: #333;
  border: 3rpx solid transparent;
  
  &.selected {
    border-color: #667eea;
    background: #e8f0fe;
    color: #667eea;
  }
}

.modal-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 24rpx 32rpx;
  border-top: 1rpx solid #f0f0f0;
}

.footer-right {
  display: flex;
  gap: 16rpx;
}

.delete-btn {
  padding: 16rpx 32rpx;
  background: #fff;
  border: 2rpx solid #f56c6c;
  border-radius: 32rpx;
  font-size: 28rpx;
  color: #f56c6c;
}

.cancel-btn {
  padding: 16rpx 32rpx;
  background: #f5f6fa;
  border: none;
  border-radius: 32rpx;
  font-size: 28rpx;
  color: #666;
}

.save-btn {
  padding: 16rpx 48rpx;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
  border-radius: 32rpx;
  font-size: 28rpx;
  color: #fff;
}

/* 确认弹窗 */
.confirm-modal {
  width: 560rpx;
  background: #fff;
  border-radius: 24rpx;
  padding: 48rpx 32rpx;
  display: flex;
  flex-direction: column;
  align-items: center;
}

.confirm-icon {
  font-size: 80rpx;
  margin-bottom: 24rpx;
}

.confirm-title {
  font-size: 36rpx;
  font-weight: bold;
  color: #333;
  margin-bottom: 16rpx;
}

.confirm-desc {
  font-size: 28rpx;
  color: #666;
  text-align: center;
  line-height: 1.6;
  margin-bottom: 32rpx;
}

.confirm-actions {
  display: flex;
  gap: 24rpx;
  width: 100%;
}

.confirm-cancel {
  flex: 1;
  height: 80rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f5f6fa;
  border: none;
  border-radius: 40rpx;
  font-size: 28rpx;
  color: #666;
}

.confirm-delete {
  flex: 1;
  height: 80rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f56c6c;
  border: none;
  border-radius: 40rpx;
  font-size: 28rpx;
  color: #fff;
}
</style>
