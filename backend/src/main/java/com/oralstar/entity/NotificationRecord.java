package com.oralstar.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 通知记录实体类
 */
@Data
@TableName("notification_record")
public class NotificationRecord {

    /**
     * 通知记录ID，自增主键
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 用户openid，关联user表
     */
    @TableField("user_openid")
    private String userOpenid;

    /**
     * 通知类型：practice_complete-练习完成，checkin_remind-打卡提醒，
     * milestone-里程碑通知，trial_expire-试用期提醒，weekly_report-周报通知
     */
    @TableField("notification_type")
    private String notificationType;

    /**
     * 微信订阅消息模板ID
     */
    @TableField("template_id")
    private String templateId;

    /**
     * 通知内容JSON
     */
    @TableField("content")
    private String content;

    /**
     * 发送状态：pending-待发送，sent-已发送，failed-发送失败
     */
    @TableField("status")
    private String status;

    /**
     * 发送时间
     */
    @TableField("sent_at")
    private LocalDateTime sentAt;

    /**
     * 失败原因
     */
    @TableField("error_message")
    private String errorMessage;

    /**
     * 创建时间
     */
    @TableField("created_at")
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    @TableField("updated_at")
    private LocalDateTime updatedAt;

    /**
     * 通知类型常量
     */
    public static final String TYPE_PRACTICE_COMPLETE = "practice_complete";
    public static final String TYPE_CHECKIN_REMIND = "checkin_remind";
    public static final String TYPE_MILESTONE = "milestone";
    public static final String TYPE_TRIAL_EXPIRE = "trial_expire";
    public static final String TYPE_WEEKLY_REPORT = "weekly_report";
    public static final String TYPE_INVITE_SUCCESS = "invite_success";
    public static final String TYPE_VIP_EXPIRE = "vip_expire";

    /**
     * 发送状态常量
     */
    public static final String STATUS_PENDING = "pending";
    public static final String STATUS_SENT = "sent";
    public static final String STATUS_FAILED = "failed";
}
