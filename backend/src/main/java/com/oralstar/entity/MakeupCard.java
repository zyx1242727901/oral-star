package com.oralstar.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 补签卡实体类
 * 对应数据库表 makeup_card
 */
@Data
@TableName("makeup_card")
public class MakeupCard {

    /**
     * 补签卡ID，自增主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 用户openid
     */
    @TableField("user_openid")
    private String userOpenid;

    /**
     * 发放时间
     */
    @TableField("issued_at")
    private LocalDateTime issuedAt;

    /**
     * 过期时间（发放后48小时）
     */
    @TableField("expire_at")
    private LocalDateTime expireAt;

    /**
     * 状态：0-未使用，1-已使用，2-已过期
     */
    @TableField("status")
    private Integer status;

    /**
     * 使用时间
     */
    @TableField("used_at")
    private LocalDateTime usedAt;

    /**
     * 使用时补签的孩子ID
     */
    @TableField("used_for_child_id")
    private Long usedForChildId;

    /**
     * 记录创建时间
     */
    @TableField("created_at")
    private LocalDateTime createdAt;

    /**
     * 补签卡状态常量
     */
    public static final int STATUS_UNUSED = 0;
    public static final int STATUS_USED = 1;
    public static final int STATUS_EXPIRED = 2;
}
