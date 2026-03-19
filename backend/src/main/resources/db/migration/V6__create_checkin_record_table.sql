-- =============================================
-- 打卡记录表 (checkin_record)
-- 存储每日打卡数据
-- =============================================

CREATE TABLE IF NOT EXISTS `checkin_record` (
    -- 主键
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '打卡记录ID，自增主键',
    
    -- 关联字段
    `child_id` BIGINT NOT NULL COMMENT '孩子ID，关联child表',
    
    -- 打卡信息
    `checkin_date` DATE NOT NULL COMMENT '打卡日期',
    `questions_completed` INT NOT NULL DEFAULT 0 COMMENT '当日完成题数',
    `is_target_reached` TINYINT NOT NULL DEFAULT 0 COMMENT '是否达成目标（0-未达成，1-已达成）',
    `is_makeup` TINYINT NOT NULL DEFAULT 0 COMMENT '是否为补签（0-正常打卡，1-补签）',
    
    -- 时间戳
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '记录创建时间',
    
    -- 主键约束
    PRIMARY KEY (`id`),
    
    -- 外键约束
    CONSTRAINT `fk_checkin_record_child` FOREIGN KEY (`child_id`) 
        REFERENCES `child` (`id`) ON DELETE CASCADE,
    
    -- 唯一索引（同一天只能有一条打卡记录）
    UNIQUE INDEX `uk_child_checkin_date` (`child_id`, `checkin_date`),
    
    -- 普通索引
    INDEX `idx_child_id` (`child_id`),
    INDEX `idx_checkin_date` (`checkin_date`)
    
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='打卡记录表';
