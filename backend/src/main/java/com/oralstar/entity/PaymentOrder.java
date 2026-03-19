package com.oralstar.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 支付订单实体类
 * 对应数据库表 payment_order
 */
@Data
@TableName("payment_order")
public class PaymentOrder {

    /**
     * 订单ID，自增主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 订单号，唯一
     */
    @TableField("order_no")
    private String orderNo;

    /**
     * 用户openid，关联user表
     */
    @TableField("user_openid")
    private String userOpenid;

    /**
     * 订单金额，单位分
     */
    @TableField("amount")
    private Integer amount;

    /**
     * 商品类型：vip_permanent-永久会员
     */
    @TableField("product_type")
    private String productType;

    /**
     * 订单状态：pending-待支付，paid-已支付，cancelled-已取消，refunded-已退款
     */
    @TableField("status")
    private String status;

    /**
     * 微信预支付ID
     */
    @TableField("wx_prepay_id")
    private String wxPrepayId;

    /**
     * 微信支付交易号
     */
    @TableField("wx_transaction_id")
    private String wxTransactionId;

    /**
     * 支付时间
     */
    @TableField("paid_at")
    private LocalDateTime paidAt;

    /**
     * 创建时间
     */
    @TableField("created_at")
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    @TableField("updated_at")
    private LocalDateTime updatedAt;
}
