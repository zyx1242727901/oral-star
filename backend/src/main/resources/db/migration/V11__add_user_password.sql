-- V11: 添加用户密码相关字段
-- 用于家长模式密码设置与验证

-- 添加密码哈希字段
ALTER TABLE user ADD COLUMN password_hash VARCHAR(128) DEFAULT NULL COMMENT '密码哈希值，4-6位数字密码的SHA-256哈希';

-- 添加密码验证失败次数
ALTER TABLE user ADD COLUMN password_fail_count INT DEFAULT 0 COMMENT '密码验证连续失败次数';

-- 添加密码锁定时间
ALTER TABLE user ADD COLUMN password_locked_until DATETIME DEFAULT NULL COMMENT '密码锁定截止时间，连续失败5次后锁定10分钟';
