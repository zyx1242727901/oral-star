-- =============================================
-- V4.1__add_consecutive_correct_count.sql
-- 为错题表添加连续答对次数字段
-- =============================================

-- 添加连续答对次数字段
ALTER TABLE `wrong_question` 
ADD COLUMN `consecutive_correct_count` INT NOT NULL DEFAULT 0 COMMENT '连续答对次数，连续2次答对则移出错题库' 
AFTER `last_correct_time`;
