-- =============================================
-- 练习记录表 (practice_record)
-- 存储每次练习的完整数据
-- =============================================

CREATE TABLE IF NOT EXISTS `practice_record` (
    -- 主键
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '练习记录ID，自增主键',
    
    -- 关联字段
    `child_id` BIGINT NOT NULL COMMENT '孩子ID，关联child表',
    
    -- 练习基本信息
    `practice_date` DATE NOT NULL COMMENT '练习日期，用于打卡统计',
    `total_questions` INT NOT NULL COMMENT '本次练习总题数',
    `correct_count` INT NOT NULL DEFAULT 0 COMMENT '正确题数',
    `wrong_count` INT NOT NULL DEFAULT 0 COMMENT '错误题数',
    `accuracy` DECIMAL(5,2) NULL COMMENT '正确率，百分比（如85.50表示85.50%）',
    `duration_seconds` INT NOT NULL DEFAULT 0 COMMENT '用时秒数',
    
    -- 经验与难度
    `exp_earned` INT NOT NULL DEFAULT 0 COMMENT '获得经验值',
    `difficulty` VARCHAR(20) NULL COMMENT '练习难度',
    
    -- 题型信息
    `question_types` JSON NULL COMMENT '题型JSON数组',
    
    -- 状态字段
    `is_completed` TINYINT NOT NULL DEFAULT 0 COMMENT '是否完成（0-未完成/中途退出，1-已完成）',
    `source` VARCHAR(10) NOT NULL DEFAULT 'online' COMMENT '来源：online-在线练习，paper-纸质录入',
    
    -- 时间戳
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    
    -- 主键约束
    PRIMARY KEY (`id`),
    
    -- 外键约束
    CONSTRAINT `fk_practice_record_child` FOREIGN KEY (`child_id`) 
        REFERENCES `child` (`id`) ON DELETE CASCADE,
    
    -- 索引
    INDEX `idx_child_practice_date` (`child_id`, `practice_date`),
    INDEX `idx_practice_date` (`practice_date`)
    
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='练习记录表';
