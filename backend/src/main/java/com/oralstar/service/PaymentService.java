package com.oralstar.service;

import com.oralstar.dto.CreatePaymentRequest;
import com.oralstar.dto.PaymentResponse;
import com.oralstar.entity.PaymentOrder;

/**
 * 支付服务接口
 */
public interface PaymentService {

    /**
     * 创建支付订单
     * 
     * @param userOpenid 用户openid
     * @param request 创建支付请求
     * @return 支付响应（包含微信支付参数）
     */
    PaymentResponse createPaymentOrder(String userOpenid, CreatePaymentRequest request);

    /**
     * 检查用户是否已是VIP
     * 
     * @param userOpenid 用户openid
     * @return 是否是VIP
     */
    boolean isUserVip(String userOpenid);

    /**
     * 根据订单号查询订单
     * 
     * @param orderNo 订单号
     * @return 订单信息
     */
    PaymentOrder getOrderByOrderNo(String orderNo);

    /**
     * 处理支付成功
     * 
     * @param orderNo 订单号
     * @param wxTransactionId 微信交易号
     */
    void handlePaymentSuccess(String orderNo, String wxTransactionId);

    /**
     * 处理微信支付回调
     * 
     * @param orderNo 商户订单号
     * @param wxTransactionId 微信交易号
     * @param payerOpenid 支付者openid
     * @return 是否处理成功
     */
    boolean handlePaymentCallback(String orderNo, String wxTransactionId, String payerOpenid);

    /**
     * 验证微信支付签名
     * 
     * @param signature 签名
     * @param timestamp 时间戳
     * @param nonce 随机串
     * @param body 请求体
     * @return 是否验证通过
     */
    boolean verifyWxPaySignature(String signature, String timestamp, String nonce, String body);

    /**
     * 解密微信支付回调数据
     * 
     * @param ciphertext 密文
     * @param nonce 随机串
     * @param associatedData 附加数据
     * @return 解密后的JSON字符串
     */
    String decryptCallbackData(String ciphertext, String nonce, String associatedData);
}
