package com.oralstar.dto;

import lombok.Data;

/**
 * 微信支付回调请求DTO
 * 微信支付V3版本回调通知格式
 */
@Data
public class WxPayCallbackRequest {

    /**
     * 通知ID
     */
    private String id;

    /**
     * 通知创建时间
     */
    private String create_time;

    /**
     * 通知类型
     * TRANSACTION.SUCCESS：支付成功通知
     */
    private String event_type;

    /**
     * 通知数据类型
     */
    private String resource_type;

    /**
     * 通知数据
     */
    private Resource resource;

    /**
     * 回调摘要
     */
    private String summary;

    /**
     * 通知数据内部类
     */
    @Data
    public static class Resource {
        /**
         * 加密算法类型
         */
        private String algorithm;

        /**
         * 数据密文
         */
        private String ciphertext;

        /**
         * 附加数据
         */
        private String associated_data;

        /**
         * 原始类型
         */
        private String original_type;

        /**
         * 随机串
         */
        private String nonce;
    }

    /**
     * 解密后的支付结果数据
     */
    @Data
    public static class DecryptedData {
        /**
         * 应用ID
         */
        private String appid;

        /**
         * 商户号
         */
        private String mchid;

        /**
         * 商户订单号
         */
        private String out_trade_no;

        /**
         * 微信支付订单号
         */
        private String transaction_id;

        /**
         * 交易类型
         */
        private String trade_type;

        /**
         * 交易状态
         * SUCCESS：支付成功
         */
        private String trade_state;

        /**
         * 交易状态描述
         */
        private String trade_state_desc;

        /**
         * 付款银行
         */
        private String bank_type;

        /**
         * 支付完成时间
         */
        private String success_time;

        /**
         * 支付者信息
         */
        private Payer payer;

        /**
         * 订单金额信息
         */
        private Amount amount;
    }

    /**
     * 支付者信息
     */
    @Data
    public static class Payer {
        /**
         * 用户标识
         */
        private String openid;
    }

    /**
     * 订单金额信息
     */
    @Data
    public static class Amount {
        /**
         * 总金额（分）
         */
        private Integer total;

        /**
         * 用户支付金额（分）
         */
        private Integer payer_total;

        /**
         * 货币类型
         */
        private String currency;

        /**
         * 用户支付货币类型
         */
        private String payer_currency;
    }
}
