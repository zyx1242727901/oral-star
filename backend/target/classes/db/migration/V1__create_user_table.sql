-- ============================================================
-- V1__create_user_table.sql
-- 创建用户表(user)，存储微信用户基础信息
-- ============================================================

CREATE TABLE IF NOT EXISTS `user` (
    -- 微信openid，主键
    `openid` VARCHAR(64) NOT NULL COMMENT '微信openid，主键',
    
    -- 微信unionid，可选，用于跨产品识别
    `unionid` VARCHAR(64) NULL COMMENT '微信unionid，用于跨产品识别',
    
    -- 是否付费用户，0-否，1-是
    `is_vip` TINYINT NOT NULL DEFAULT 0 COMMENT '是否付费用户，0-否，1-是',
    
    -- 付费时间
    `vip_time` DATETIME NULL COMMENT '付费时间',
    
    -- VIP过期时间
    `vip_expire_time` DATETIME NULL COMMENT 'VIP过期时间',
    
    -- 是否已开始试用，0-否，1-是
    `trial_started` TINYINT NOT NULL DEFAULT 0 COMMENT '是否已开始试用，0-否，1-是',
    
    -- 试用开始时间，首次完成练习时记录
    `trial_start_time` DATETIME NULL COMMENT '试用开始时间，首次完成练习时记录',
    
    -- 试用是否已过期，0-否，1-是
    `trial_expired` TINYINT NOT NULL DEFAULT 0 COMMENT '试用是否已过期，0-否，1-是',
    
    -- 用户专属邀请码，6位字母数字
    `invite_code` VARCHAR(6) NOT NULL COMMENT '用户专属邀请码，6位字母数字',
    
    -- 邀请人的invite_code
    `invited_by` VARCHAR(6) NULL COMMENT '邀请人的invite_code',
    
    -- 注册时间
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间',
    
    -- 最后登录时间
    `last_login_at` DATETIME NULL COMMENT '最后登录时间',
    
    -- 主键
    PRIMARY KEY (`openid`),
    
    -- 邀请码唯一索引
    UNIQUE INDEX `uk_invite_code` (`invite_code`),
    
    -- unionid索引（用于跨产品查询）
    INDEX `idx_unionid` (`unionid`)
    
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';
