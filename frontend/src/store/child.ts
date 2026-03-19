/**
 * 孩子状态管理
 */

import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import type { ChildInfo } from '../types/child'
import * as childApi from '../api/child'

export const useChildStore = defineStore('child', () => {
  // 状态
  const children = ref<ChildInfo[]>([])
  const currentChild = ref<ChildInfo | null>(null)

  /**
   * 获取孩子列表
   */
  async function fetchChildren() {
    const list = await childApi.getChildren()
    children.value = list
  }

  /**
   * 获取当前孩子
   */
  async function fetchCurrentChild() {
    const childId = uni.getStorageSync('currentChildId')
    if (childId) {
      const child = await childApi.getChildDetail(childId)
      currentChild.value = child
    }
  }

  /**
   * 创建孩子
   */
  async function createChild(data: any) {
    const child = await childApi.createChild(data)
    children.value.push(child)
    return child
  }

  /**
   * 更新孩子信息
   */
  async function updateChild(childId: number, data: any) {
    const child = await childApi.updateChild(childId, data)
    const index = children.value.findIndex(c => c.id === childId)
    if (index !== -1) {
      children.value[index] = child
    }
    if (currentChild.value?.id === childId) {
      currentChild.value = child
    }
  }

  /**
   * 删除孩子
   */
  async function deleteChild(childId: number) {
    await childApi.deleteChild(childId)
    children.value = children.value.filter(c => c.id !== childId)
    if (currentChild.value?.id === childId) {
      currentChild.value = null
      uni.removeStorageSync('currentChildId')
    }
  }

  /**
   * 切换当前孩子
   */
  async function switchCurrentChild(childId: number) {
    await childApi.switchChild(childId)
    const child = children.value.find(c => c.id === childId)
    if (child) {
      currentChild.value = child
      uni.setStorageSync('currentChildId', childId)
    }
  }

  /**
   * 设置当前孩子（本地）
   */
  function setCurrentChildLocal(child: ChildInfo) {
    currentChild.value = child
    uni.setStorageSync('currentChildId', child.id)
  }

  return {
    children,
    currentChild,
    fetchChildren,
    fetchCurrentChild,
    createChild,
    updateChild,
    deleteChild,
    switchCurrentChild,
    setCurrentChildLocal
  }
})
