package com.oralstar.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户实体类
 * 对应数据库表 user
 */
@Data
@TableName("user")
public class User {

    /**
     * 微信openid，主键
     */
    @TableId(value = "openid", type = IdType.INPUT)
    private String openid;

    /**
     * 微信unionid，可选，用于跨产品识别
     */
    private String unionid;

    /**
     * 是否付费用户：0-否，1-是
     */
    @TableField("is_vip")
    private Boolean isVip;

    /**
     * 付费时间
     */
    @TableField("vip_time")
    private LocalDateTime vipTime;

    /**
     * VIP过期时间
     */
    @TableField("vip_expire_time")
    private LocalDateTime vipExpireTime;

    /**
     * 是否已开始试用：0-否，1-是
     */
    @TableField("trial_started")
    private Boolean trialStarted;

    /**
     * 试用开始时间，首次完成练习时记录
     */
    @TableField("trial_start_time")
    private LocalDateTime trialStartTime;

    /**
     * 试用是否已过期：0-否，1-是
     */
    @TableField("trial_expired")
    private Boolean trialExpired;

    /**
     * 用户专属邀请码，6位字母数字
     */
    @TableField("invite_code")
    private String inviteCode;

    /**
     * 邀请人的invite_code
     */
    @TableField("invited_by")
    private String invitedBy;

    /**
     * 注册时间
     */
    @TableField("created_at")
    private LocalDateTime createdAt;

    /**
     * 最后登录时间
     */
    @TableField("last_login_at")
    private LocalDateTime lastLoginAt;

    /**
     * 密码哈希值，4-6位数字密码的SHA-256哈希
     */
    @TableField("password_hash")
    private String passwordHash;

    /**
     * 密码验证连续失败次数
     */
    @TableField("password_fail_count")
    private Integer passwordFailCount;

    /**
     * 密码锁定截止时间，连续失败5次后锁定10分钟
     */
    @TableField("password_locked_until")
    private LocalDateTime passwordLockedUntil;
}
