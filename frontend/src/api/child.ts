/**
 * 孩子相关接口
 */

import request from './request'
import type { ChildInfo, CreateChildRequest, UpdateChildRequest } from '../types/child'

/**
 * 获取孩子列表
 */
export const getChildren = (): Promise<ChildInfo[]> => {
  return request.get<ChildInfo[]>('/api/v1/child/list')
}

/**
 * 获取孩子详情
 */
export const getChildDetail = (childId: number): Promise<ChildInfo> => {
  return request.get<ChildInfo>(`/api/v1/child/${childId}`)
}

/**
 * 创建孩子
 */
export const createChild = (data: CreateChildRequest): Promise<ChildInfo> => {
  return request.post<ChildInfo>('/api/v1/child/create', data)
}

/**
 * 更新孩子信息
 */
export const updateChild = (childId: number, data: UpdateChildRequest): Promise<ChildInfo> => {
  return request.put<ChildInfo>('/api/v1/child/update', data)
}

/**
 * 删除孩子
 */
export const deleteChild = (childId: number): Promise<void> => {
  return request.delete<void>(`/api/v1/child/${childId}`)
}

/**
 * 切换激活孩子
 */
export const switchChild = (childId: number): Promise<void> => {
  return request.post<void>(`/api/v1/child/switch/${childId}`)
}
