package com.oralstar.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 邀请记录实体类
 * 对应数据库表 invite_record
 */
@Data
@TableName("invite_record")
public class InviteRecord {

    /**
     * 邀请记录ID，自增主键
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 邀请人openid
     */
    private String inviterOpenid;

    /**
     * 被邀请人openid
     */
    private String inviteeOpenid;

    /**
     * 被邀请人设备ID
     */
    private String inviteeDeviceId;

    /**
     * 使用的邀请码
     */
    private String inviteCode;

    /**
     * 被邀请人是否已付费（0-未付费，1-已付费）
     */
    private Integer inviteePaid;

    /**
     * 奖励是否已发放（0-未发放，1-已发放）
     */
    private Integer rewardIssued;

    /**
     * 奖励发放时间
     */
    private LocalDateTime rewardIssuedAt;

    /**
     * 邀请时间
     */
    private LocalDateTime createdAt;

    /**
     * 记录更新时间
     */
    private LocalDateTime updatedAt;
}
