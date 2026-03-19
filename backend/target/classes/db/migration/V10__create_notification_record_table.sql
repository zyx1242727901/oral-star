-- =============================================
-- 通知记录表 (notification_record)
-- 存储推送通知记录
-- =============================================

CREATE TABLE IF NOT EXISTS `notification_record` (
    -- 主键
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '通知记录ID，自增主键',
    
    -- 关联字段
    `user_openid` VARCHAR(64) NOT NULL COMMENT '用户openid，关联user表',
    
    -- 通知信息
    `notification_type` VARCHAR(30) NOT NULL COMMENT '通知类型：practice_complete-练习完成，checkin_remind-打卡提醒，milestone-里程碑通知，trial_expire-试用期提醒，weekly_report-周报通知',
    `template_id` VARCHAR(64) DEFAULT NULL COMMENT '微信订阅消息模板ID',
    `content` JSON DEFAULT NULL COMMENT '通知内容JSON',
    
    -- 发送状态
    `status` VARCHAR(20) NOT NULL DEFAULT 'pending' COMMENT '发送状态：pending-待发送，sent-已发送，failed-发送失败',
    `sent_at` DATETIME DEFAULT NULL COMMENT '发送时间',
    `error_message` VARCHAR(500) DEFAULT NULL COMMENT '失败原因',
    
    -- 时间戳
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    
    -- 主键约束
    PRIMARY KEY (`id`),
    
    -- 外键约束
    CONSTRAINT `fk_notification_record_user` FOREIGN KEY (`user_openid`) 
        REFERENCES `user` (`openid`) ON DELETE CASCADE,
    
    -- 普通索引
    INDEX `idx_user_openid` (`user_openid`),
    INDEX `idx_notification_type` (`notification_type`),
    INDEX `idx_status` (`status`),
    INDEX `idx_user_type_created` (`user_openid`, `notification_type`, `created_at`)
    
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='通知记录表';
