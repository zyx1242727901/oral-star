-- =============================================
-- 邀请记录表 (invite_record)
-- 存储邀请关系和奖励信息
-- =============================================

CREATE TABLE IF NOT EXISTS `invite_record` (
    -- 主键
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '邀请记录ID，自增主键',
    
    -- 邀请关系
    `inviter_openid` VARCHAR(64) NOT NULL COMMENT '邀请人openid，关联user表',
    `invitee_openid` VARCHAR(64) NOT NULL COMMENT '被邀请人openid，关联user表',
    `invitee_device_id` VARCHAR(64) DEFAULT NULL COMMENT '被邀请人设备ID，用于防刷',
    `invite_code` VARCHAR(6) NOT NULL COMMENT '使用的邀请码',
    
    -- 奖励状态
    `invitee_paid` TINYINT NOT NULL DEFAULT 0 COMMENT '被邀请人是否已付费（0-未付费，1-已付费）',
    `reward_issued` TINYINT NOT NULL DEFAULT 0 COMMENT '奖励是否已发放（0-未发放，1-已发放）',
    `reward_issued_at` DATETIME DEFAULT NULL COMMENT '奖励发放时间',
    
    -- 时间戳
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '邀请时间',
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '记录更新时间',
    
    -- 主键约束
    PRIMARY KEY (`id`),
    
    -- 外键约束
    CONSTRAINT `fk_invite_record_inviter` FOREIGN KEY (`inviter_openid`) 
        REFERENCES `user` (`openid`) ON DELETE CASCADE,
    CONSTRAINT `fk_invite_record_invitee` FOREIGN KEY (`invitee_openid`) 
        REFERENCES `user` (`openid`) ON DELETE CASCADE,
    
    -- 唯一索引（同一被邀请人只能有一条记录）
    UNIQUE INDEX `uk_invitee_openid` (`invitee_openid`),
    
    -- 普通索引
    INDEX `idx_inviter_openid` (`inviter_openid`),
    INDEX `idx_invite_code` (`invite_code`),
    INDEX `idx_invitee_device_id` (`invitee_device_id`)
    
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='邀请记录表';
