-- ============================================================
-- H2 数据库测试环境初始化脚本
-- ============================================================

-- 创建用户表
CREATE TABLE IF NOT EXISTS "user" (
    openid VARCHAR(64) NOT NULL PRIMARY KEY,
    unionid VARCHAR(64) NULL,
    is_vip TINYINT NOT NULL DEFAULT 0,
    vip_time DATETIME NULL,
    vip_expire_time DATETIME NULL,
    trial_started TINYINT NOT NULL DEFAULT 0,
    trial_start_time DATETIME NULL,
    trial_expired TINYINT NOT NULL DEFAULT 0,
    invite_code VARCHAR(6) NOT NULL,
    invited_by VARCHAR(6) NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    last_login_at DATETIME NULL
);

-- 创建孩子档案表
CREATE TABLE IF NOT EXISTS child (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    user_openid VARCHAR(64) NOT NULL,
    name VARCHAR(24) NOT NULL,
    grade TINYINT NOT NULL,
    avatar_id TINYINT NOT NULL DEFAULT 1,
    difficulty VARCHAR(20) NULL,
    is_active TINYINT NOT NULL DEFAULT 0,
    is_frozen TINYINT NOT NULL DEFAULT 0,
    daily_target INT NOT NULL DEFAULT 20,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    theme_color VARCHAR(10) NULL,
    level INT DEFAULT 1,
    exp INT DEFAULT 0
);

-- 创建练习记录表
CREATE TABLE IF NOT EXISTS practice_record (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    child_id BIGINT NOT NULL,
    practice_date DATE NOT NULL,
    difficulty VARCHAR(20) NOT NULL,
    total_questions INT NOT NULL DEFAULT 0,
    correct_count INT NOT NULL DEFAULT 0,
    wrong_count INT NOT NULL DEFAULT 0,
    duration_seconds INT NOT NULL DEFAULT 0,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- 创建错题表
CREATE TABLE IF NOT EXISTS wrong_question (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    child_id BIGINT NOT NULL,
    content VARCHAR(100) NOT NULL,
    type VARCHAR(20) NOT NULL,
    difficulty VARCHAR(20) NULL,
    correct_answer VARCHAR(20) NOT NULL,
    user_answer VARCHAR(20) NULL,
    wrong_count INT NOT NULL DEFAULT 1,
    last_wrong_at DATETIME NULL,
    last_correct_time DATETIME NULL,
    consecutive_correct_count INT NOT NULL DEFAULT 0,
    is_mastered TINYINT NOT NULL DEFAULT 0,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NULL
);

-- 创建成就表
CREATE TABLE IF NOT EXISTS achievement (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    child_id BIGINT NOT NULL,
    achievement_type VARCHAR(50) NOT NULL,
    achievement_name VARCHAR(100) NOT NULL,
    achieved_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    extra_data TEXT NULL
);

-- 创建签到记录表
CREATE TABLE IF NOT EXISTS checkin_record (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    child_id BIGINT NOT NULL,
    checkin_date DATE NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- 创建补签卡表
CREATE TABLE IF NOT EXISTS makeup_card (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    child_id BIGINT NOT NULL,
    source VARCHAR(50) NOT NULL,
    used TINYINT NOT NULL DEFAULT 0,
    used_for_date DATE NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    used_at DATETIME NULL
);

-- 创建邀请记录表
CREATE TABLE IF NOT EXISTS invite_record (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    inviter_openid VARCHAR(64) NOT NULL,
    invitee_openid VARCHAR(64) NOT NULL,
    reward_type VARCHAR(50) NOT NULL,
    reward_days INT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- 创建支付订单表
CREATE TABLE IF NOT EXISTS payment_order (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    user_openid VARCHAR(64) NOT NULL,
    order_no VARCHAR(64) NOT NULL,
    amount INT NOT NULL,
    product_type VARCHAR(50) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'pending',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    paid_at DATETIME NULL
);

-- 创建通知记录表
CREATE TABLE IF NOT EXISTS notification_record (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    user_openid VARCHAR(64) NOT NULL,
    notification_type VARCHAR(50) NOT NULL,
    title VARCHAR(100) NOT NULL,
    content TEXT NULL,
    is_read TINYINT NOT NULL DEFAULT 0,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    read_at DATETIME NULL
);
