package com.oralstar.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 支付响应DTO
 * 包含微信支付所需的参数
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentResponse {

    /**
     * 订单号
     */
    private String orderNo;

    /**
     * 微信小程序appId
     */
    private String appId;

    /**
     * 时间戳
     */
    private String timeStamp;

    /**
     * 随机字符串
     */
    private String nonceStr;

    /**
     * 预支付交易会话标识，格式：prepay_id=xxx
     */
    private String packageValue;

    /**
     * 签名类型，固定为RSA
     */
    private String signType;

    /**
     * 签名
     */
    private String paySign;
}
