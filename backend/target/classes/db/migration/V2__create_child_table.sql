-- ============================================================
-- V2__create_child_table.sql
-- 创建孩子档案表(child)，存储孩子信息和练习配置
-- ============================================================

CREATE TABLE IF NOT EXISTS `child` (
    -- 自增主键
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '自增主键',
    
    -- 关联用户表
    `user_openid` VARCHAR(64) NOT NULL COMMENT '关联用户表openid',
    
    -- 孩子姓名，最多8个字符（UTF-8中文最多24字节）
    `name` VARCHAR(24) NOT NULL COMMENT '孩子姓名，最多8个字符',
    
    -- 年级：1-5
    `grade` TINYINT NOT NULL COMMENT '年级：1-5',
    
    -- 头像编号：1-12
    `avatar_id` TINYINT NOT NULL DEFAULT 1 COMMENT '头像编号：1-12',
    
    -- 当前难度
    `difficulty` VARCHAR(20) NULL COMMENT '当前难度',
    
    -- 是否为当前激活孩子，0-否，1-是
    `is_active` TINYINT NOT NULL DEFAULT 0 COMMENT '是否为当前激活孩子，0-否，1-是',
    
    -- 是否被冻结（试用期结束后第2+个孩子），0-否，1-是
    `is_frozen` TINYINT NOT NULL DEFAULT 0 COMMENT '是否被冻结，0-否，1-是',
    
    -- 每日目标题数，默认20
    `daily_target` INT NOT NULL DEFAULT 20 COMMENT '每日目标题数，默认20',
    
    -- 创建时间
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    
    -- 主题色，用于多孩区分
    `theme_color` VARCHAR(10) NULL COMMENT '主题色，用于多孩区分',
    
    -- 主键
    PRIMARY KEY (`id`),
    
    -- 用户openid索引（用于查询某用户的所有孩子）
    INDEX `idx_user_openid` (`user_openid`),
    
    -- 外键约束：关联用户表
    CONSTRAINT `fk_child_user` FOREIGN KEY (`user_openid`) 
        REFERENCES `user` (`openid`) 
        ON DELETE CASCADE 
        ON UPDATE CASCADE
    
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='孩子档案表';
