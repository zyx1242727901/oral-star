-- =============================================
-- 订单表 (payment_order)
-- 存储支付订单信息
-- =============================================

CREATE TABLE IF NOT EXISTS `payment_order` (
    -- 主键
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '订单ID，自增主键',
    
    -- 订单基本信息
    `order_no` VARCHAR(32) NOT NULL COMMENT '订单号，唯一',
    `user_openid` VARCHAR(64) NOT NULL COMMENT '用户openid，关联user表',
    `amount` INT NOT NULL COMMENT '订单金额，单位分',
    `product_type` VARCHAR(20) NOT NULL DEFAULT 'vip_permanent' COMMENT '商品类型：vip_permanent-永久会员',
    `status` VARCHAR(20) NOT NULL DEFAULT 'pending' COMMENT '订单状态：pending-待支付，paid-已支付，cancelled-已取消，refunded-已退款',
    
    -- 微信支付信息
    `wx_prepay_id` VARCHAR(64) DEFAULT NULL COMMENT '微信预支付ID',
    `wx_transaction_id` VARCHAR(64) DEFAULT NULL COMMENT '微信支付交易号',
    
    -- 支付时间
    `paid_at` DATETIME DEFAULT NULL COMMENT '支付时间',
    
    -- 时间戳
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    
    -- 主键约束
    PRIMARY KEY (`id`),
    
    -- 外键约束
    CONSTRAINT `fk_payment_order_user` FOREIGN KEY (`user_openid`) 
        REFERENCES `user` (`openid`) ON DELETE CASCADE,
    
    -- 唯一索引
    UNIQUE INDEX `uk_order_no` (`order_no`),
    
    -- 普通索引
    INDEX `idx_user_openid` (`user_openid`),
    INDEX `idx_status` (`status`),
    INDEX `idx_wx_transaction_id` (`wx_transaction_id`)
    
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='支付订单表';
