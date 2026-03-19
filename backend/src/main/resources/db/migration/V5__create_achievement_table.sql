-- =============================================
-- 成就勋章表 (achievement)
-- 存储孩子获得的勋章
-- =============================================

CREATE TABLE IF NOT EXISTS `achievement` (
    -- 主键
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '成就ID，自增主键',
    
    -- 关联字段
    `child_id` BIGINT NOT NULL COMMENT '孩子ID，关联child表',
    
    -- 勋章信息
    `achievement_code` VARCHAR(30) NOT NULL COMMENT '勋章代码，如：accuracy_80、streak_3等',
    `achievement_name` VARCHAR(50) NOT NULL COMMENT '勋章名称，如：小小数学家、初露锋芒等',
    
    -- 状态字段
    `unlocked_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '解锁时间',
    `is_new` TINYINT NOT NULL DEFAULT 1 COMMENT '是否新获得（0-已查看，1-新获得，用于展示动画）',
    
    -- 主键约束
    PRIMARY KEY (`id`),
    
    -- 外键约束
    CONSTRAINT `fk_achievement_child` FOREIGN KEY (`child_id`) 
        REFERENCES `child` (`id`) ON DELETE CASCADE,
    
    -- 唯一索引（同一勋章不能重复获得）
    UNIQUE INDEX `uk_child_achievement` (`child_id`, `achievement_code`),
    
    -- 普通索引
    INDEX `idx_child_id` (`child_id`),
    INDEX `idx_unlocked_at` (`unlocked_at`)
    
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='成就勋章表';

-- =============================================
-- 勋章代码说明：
-- 正确率勋章（4个）：
--   accuracy_80: 小小数学家（单次练习正确率≥80%）
--   accuracy_90: 数学小达人（单次练习正确率≥90%）
--   accuracy_100: 数学小天才（单次练习正确率100%，≥10题）
--   accuracy_master: 零失误大师（累计10次100%正确率）
-- 
-- 数量勋章（4个）：
--   count_100: 百题斩（累计完成100题）
--   count_1000: 千题斩（累计完成1000题）
--   count_10000: 万题斩（累计完成10000题）
--   count_50000: 题海无涯（累计完成50000题）
-- 
-- 坚持勋章（4个）：
--   streak_3: 初露锋芒（连续打卡3天）
--   streak_7: 小有成就（连续打卡7天）
--   streak_30: 持之以恒（连续打卡30天）
--   streak_100: 学霸养成（连续打卡100天）
-- =============================================
