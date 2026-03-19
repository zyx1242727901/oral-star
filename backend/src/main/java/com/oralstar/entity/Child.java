package com.oralstar.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 孩子档案实体类
 * 对应数据库表 child
 */
@Data
@TableName("child")
public class Child {

    /**
     * 自增主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 关联用户表的openid
     */
    @TableField("user_openid")
    private String userOpenid;

    /**
     * 孩子姓名，最多8个字符
     */
    private String name;

    /**
     * 年级：1-5
     */
    private Integer grade;

    /**
     * 头像编号：1-12
     */
    @TableField("avatar_id")
    private Integer avatarId;

    /**
     * 当前难度
     */
    private String difficulty;

    /**
     * 是否为当前激活孩子：0-否，1-是
     */
    @TableField("is_active")
    private Boolean isActive;

    /**
     * 是否被冻结：0-否，1-是
     */
    @TableField("is_frozen")
    private Boolean isFrozen;

    /**
     * 每日目标题数，默认20
     */
    @TableField("daily_target")
    private Integer dailyTarget;

    /**
     * 创建时间
     */
    @TableField("created_at")
    private LocalDateTime createdAt;

    /**
     * 主题色，用于多孩区分
     */
    @TableField("theme_color")
    private String themeColor;

    /**
     * 当前等级
     */
    private Integer level;

    /**
     * 当前经验值
     */
    private Integer exp;
}
