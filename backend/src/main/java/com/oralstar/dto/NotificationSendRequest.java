package com.oralstar.dto;

import lombok.Data;

import java.util.Map;

/**
 * 通知发送请求DTO
 */
@Data
public class NotificationSendRequest {

    /**
     * 用户ID（openid）
     */
    private String userId;

    /**
     * 通知类型
     * practice_complete - 练习完成
     * checkin_remind - 打卡提醒
     * milestone - 里程碑通知
     * trial_expire - 试用期提醒
     * weekly_report - 周报通知
     * invite_success - 邀请成功
     * vip_expire - 会员到期提醒
     */
    private String type;

    /**
     * 模板数据，用于填充微信订阅消息模板
     */
    private Map<String, Object> templateData;
}
