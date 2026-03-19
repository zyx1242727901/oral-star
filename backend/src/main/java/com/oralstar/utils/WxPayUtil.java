package com.oralstar.utils;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.UUID;

/**
 * 微信支付工具类
 */
@Slf4j
@Component
public class WxPayUtil {

    @Value("${wx.pay.app-id:}")
    private String appId;

    @Value("${wx.pay.mch-id:}")
    private String mchId;

    @Value("${wx.pay.api-key:}")
    private String apiKey;

    @Value("${wx.pay.notify-url:}")
    private String notifyUrl;

    /**
     * 永久会员价格（单位：分）
     */
    public static final int VIP_PERMANENT_PRICE = 3990;

    /**
     * 商品类型：永久会员
     */
    public static final String PRODUCT_TYPE_VIP_PERMANENT = "vip_permanent";

    /**
     * 生成订单号
     * 格式：时间戳 + 随机数
     */
    public String generateOrderNo() {
        long timestamp = System.currentTimeMillis();
        int random = new SecureRandom().nextInt(9000) + 1000;
        return "OS" + timestamp + random;
    }

    /**
     * 生成随机字符串
     */
    public String generateNonceStr() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 32);
    }

    /**
     * 获取当前时间戳（秒）
     */
    public String getTimestamp() {
        return String.valueOf(Instant.now().getEpochSecond());
    }

    /**
     * 获取AppId
     */
    public String getAppId() {
        return appId;
    }

    /**
     * 获取商户号
     */
    public String getMchId() {
        return mchId;
    }

    /**
     * 获取回调地址
     */
    public String getNotifyUrl() {
        return notifyUrl;
    }

    /**
     * 创建预支付订单（模拟）
     * 实际项目中需要调用微信支付API
     * 
     * @param orderNo 订单号
     * @param amount 金额（分）
     * @param openid 用户openid
     * @param description 商品描述
     * @return 预支付ID
     */
    public String createPrepayOrder(String orderNo, int amount, String openid, String description) {
        // 模拟返回预支付ID
        // 实际项目中需要调用微信支付统一下单API
        // https://pay.weixin.qq.com/wiki/doc/apiv3/apis/chapter3_5_1.shtml
        log.info("创建预支付订单: orderNo={}, amount={}, openid={}, description={}", 
                orderNo, amount, openid, description);
        
        // 返回模拟的prepay_id
        return "wx" + System.currentTimeMillis() + generateNonceStr().substring(0, 10);
    }

    /**
     * 生成支付签名
     * 
     * @param appId 小程序appId
     * @param timeStamp 时间戳
     * @param nonceStr 随机字符串
     * @param prepayId 预支付ID
     * @return 签名
     */
    public String generatePaySign(String appId, String timeStamp, String nonceStr, String prepayId) {
        // 构建签名串
        String message = appId + "\n" + timeStamp + "\n" + nonceStr + "\n" + "prepay_id=" + prepayId + "\n";
        
        // 实际项目中需要使用商户私钥进行RSA签名
        // 这里使用HMAC-SHA256模拟签名
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            SecretKeySpec secretKeySpec = new SecretKeySpec(apiKey.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
            mac.init(secretKeySpec);
            byte[] hash = mac.doFinal(message.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(hash);
        } catch (NoSuchAlgorithmException | InvalidKeyException e) {
            log.error("生成支付签名失败", e);
            return "";
        }
    }

    /**
     * 验证微信支付回调签名
     * 
     * @param timestamp 时间戳
     * @param nonce 随机字符串
     * @param body 请求体
     * @param signature 签名
     * @return 是否验证通过
     */
    public boolean verifyCallbackSignature(String timestamp, String nonce, String body, String signature) {
        // 实际项目中需要使用微信支付平台证书验证签名
        // 这里简化处理，直接返回true
        log.info("验证回调签名: timestamp={}, nonce={}", timestamp, nonce);
        return true;
    }

    /**
     * 获取商品价格（分）
     * 
     * @param productType 商品类型
     * @return 价格（分）
     */
    public int getProductPrice(String productType) {
        if (PRODUCT_TYPE_VIP_PERMANENT.equals(productType)) {
            return VIP_PERMANENT_PRICE;
        }
        throw new IllegalArgumentException("未知的商品类型: " + productType);
    }

    /**
     * 获取商品描述
     * 
     * @param productType 商品类型
     * @return 商品描述
     */
    public String getProductDescription(String productType) {
        if (PRODUCT_TYPE_VIP_PERMANENT.equals(productType)) {
            return "口算星球-永久会员";
        }
        throw new IllegalArgumentException("未知的商品类型: " + productType);
    }
}
