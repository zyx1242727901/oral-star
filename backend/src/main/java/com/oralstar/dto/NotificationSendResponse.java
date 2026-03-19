package com.oralstar.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 通知发送响应DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationSendResponse {

    /**
     * 是否发送成功
     */
    private Boolean success;

    /**
     * 消息ID（微信返回的msgid）
     */
    private String messageId;

    /**
     * 错误信息（发送失败时返回）
     */
    private String message;

    /**
     * 创建成功响应
     */
    public static NotificationSendResponse success(String messageId) {
        return NotificationSendResponse.builder()
                .success(true)
                .messageId(messageId)
                .build();
    }

    /**
     * 创建失败响应
     */
    public static NotificationSendResponse fail(String message) {
        return NotificationSendResponse.builder()
                .success(false)
                .message(message)
                .build();
    }
}
