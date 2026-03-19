/**
 * 支付相关接口
 */

import request from './request'
import type { 
  CreateOrderRequest, 
  CreateOrderResponse, 
  PaymentResult, 
  VipProduct, 
  VipStatus,
  OrderInfo 
} from '../types/payment'

/**
 * 创建支付订单
 */
export const createPaymentOrder = (data: CreateOrderRequest): Promise<CreateOrderResponse> => {
  return request.post<CreateOrderResponse>('/api/v1/payment/create', data)
}

/**
 * 查询支付结果
 */
export const queryPaymentResult = (orderId: string): Promise<PaymentResult> => {
  return request.get<PaymentResult>(`/api/v1/payment/result/${orderId}`)
}

/**
 * 获取商品列表
 */
export const getProductList = (): Promise<VipProduct[]> => {
  return request.get<VipProduct[]>('/api/v1/payment/products')
}

/**
 * 获取VIP状态
 */
export const getVipStatus = (): Promise<VipStatus> => {
  return request.get<VipStatus>('/api/v1/user/vip/status')
}

/**
 * 获取订单列表
 */
export const getOrderList = (params: { page: number; pageSize: number }): Promise<{ list: OrderInfo[]; total: number }> => {
  return request.get<{ list: OrderInfo[]; total: number }>('/api/v1/payment/orders', params)
}

/**
 * 申请退款
 */
export const requestRefund = (orderId: string): Promise<{ success: boolean; message?: string }> => {
  return request.post<{ success: boolean; message?: string }>(`/api/v1/payment/refund/${orderId}`)
}
