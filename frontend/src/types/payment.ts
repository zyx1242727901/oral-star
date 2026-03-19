/**
 * 支付相关类型定义
 */

/**
 * 会员商品信息
 */
export interface VipProduct {
  id: number
  name: string
  price: number
  originalPrice?: number
  description: string
  benefits: VipBenefit[]
  type: 'permanent' | 'monthly' | 'yearly'
}

/**
 * 会员权益
 */
export interface VipBenefit {
  icon: string
  title: string
  description?: string
}

/**
 * 创建订单请求
 */
export interface CreateOrderRequest {
  productId: number
  childId?: number
}

/**
 * 创建订单响应
 */
export interface CreateOrderResponse {
  success: boolean
  orderId: string
  paymentParams?: WxPaymentParams
  message?: string
}

/**
 * 微信支付参数
 */
export interface WxPaymentParams {
  timeStamp: string
  nonceStr: string
  package: string
  signType: string
  paySign: string
}

/**
 * 支付结果
 */
export interface PaymentResult {
  success: boolean
  orderId: string
  status: 'success' | 'failed' | 'cancelled' | 'pending'
  message?: string
}

/**
 * 订单信息
 */
export interface OrderInfo {
  orderId: string
  productId: number
  productName: string
  amount: number
  status: 'pending' | 'paid' | 'failed' | 'refunded'
  createTime: string
  payTime?: string
}

/**
 * VIP 状态
 */
export interface VipStatus {
  isVip: boolean
  expireTime?: string
  type?: 'permanent' | 'monthly' | 'yearly'
}
