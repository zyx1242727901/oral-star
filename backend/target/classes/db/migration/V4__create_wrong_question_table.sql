-- =============================================
-- 错题表 (wrong_question)
-- 存储孩子的错题记录
-- =============================================

CREATE TABLE IF NOT EXISTS `wrong_question` (
    -- 主键
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '错题ID，自增主键',
    
    -- 关联字段
    `child_id` BIGINT NOT NULL COMMENT '孩子ID，关联child表',
    
    -- 题目信息
    `question_content` VARCHAR(100) NOT NULL COMMENT '题目内容，如"5+3=?"',
    `correct_answer` VARCHAR(20) NOT NULL COMMENT '正确答案',
    `user_answer` VARCHAR(20) NULL COMMENT '用户错误答案',
    `question_type` VARCHAR(20) NOT NULL COMMENT '题型：add/sub/mul/div/decimal_add等',
    `difficulty` VARCHAR(20) NULL COMMENT '题目难度',
    
    -- 错题统计
    `wrong_count` INT NOT NULL DEFAULT 1 COMMENT '累计错误次数',
    `last_wrong_time` DATETIME NULL COMMENT '最近一次答错时间',
    `last_correct_time` DATETIME NULL COMMENT '最近一次答对时间，用于判断是否移出',
    
    -- 归档状态
    `is_archived` TINYINT NOT NULL DEFAULT 0 COMMENT '是否已归档（0-活跃，1-已归档）',
    `archived_reason` VARCHAR(20) NULL COMMENT '归档原因：mastered-已掌握，overflow-超出上限',
    
    -- 时间戳
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '首次答错时间',
    
    -- 主键约束
    PRIMARY KEY (`id`),
    
    -- 外键约束
    CONSTRAINT `fk_wrong_question_child` FOREIGN KEY (`child_id`) 
        REFERENCES `child` (`id`) ON DELETE CASCADE,
    
    -- 索引
    INDEX `idx_child_archived` (`child_id`, `is_archived`),
    INDEX `idx_child_question_type` (`child_id`, `question_type`),
    INDEX `idx_last_wrong_time` (`last_wrong_time`)
    
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='错题表';
