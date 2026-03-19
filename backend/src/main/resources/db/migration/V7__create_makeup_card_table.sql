-- =============================================
-- 补签卡表 (makeup_card)
-- 存储用户的补签卡数据
-- =============================================

CREATE TABLE IF NOT EXISTS `makeup_card` (
    -- 主键
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '补签卡ID，自增主键',
    
    -- 关联字段
    `user_openid` VARCHAR(64) NOT NULL COMMENT '用户openid，关联user表',
    
    -- 补签卡信息
    `issued_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '发放时间',
    `expires_at` DATETIME NOT NULL COMMENT '过期时间',
    `is_used` TINYINT NOT NULL DEFAULT 0 COMMENT '是否已使用（0-未使用，1-已使用）',
    `used_at` DATETIME DEFAULT NULL COMMENT '使用时间',
    `used_for_date` DATE DEFAULT NULL COMMENT '补签的目标日期',
    
    -- 时间戳
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '记录创建时间',
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '记录更新时间',
    
    -- 主键约束
    PRIMARY KEY (`id`),
    
    -- 外键约束
    CONSTRAINT `fk_makeup_card_user` FOREIGN KEY (`user_openid`) 
        REFERENCES `user` (`openid`) ON DELETE CASCADE,
    
    -- 普通索引
    INDEX `idx_user_openid` (`user_openid`),
    INDEX `idx_expires_at` (`expires_at`),
    INDEX `idx_is_used` (`is_used`)
    
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='补签卡表';
