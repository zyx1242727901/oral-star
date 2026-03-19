package com.oralstar.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 验证密码响应DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PasswordVerifyResponse {

    /**
     * 是否验证成功
     */
    private Boolean verified;

    /**
     * 是否已设置密码
     */
    private Boolean hasPassword;

    /**
     * 剩余尝试次数（验证失败时返回）
     */
    private Integer remainingAttempts;

    /**
     * 是否被锁定
     */
    private Boolean isLocked;

    /**
     * 锁定剩余秒数（被锁定时返回）
     */
    private Long lockRemainingSeconds;

    /**
     * 创建验证成功响应
     */
    public static PasswordVerifyResponse success() {
        return PasswordVerifyResponse.builder()
                .verified(true)
                .hasPassword(true)
                .isLocked(false)
                .build();
    }

    /**
     * 创建未设置密码响应（允许直接进入）
     */
    public static PasswordVerifyResponse noPassword() {
        return PasswordVerifyResponse.builder()
                .verified(true)
                .hasPassword(false)
                .isLocked(false)
                .build();
    }

    /**
     * 创建验证失败响应
     */
    public static PasswordVerifyResponse failed(int remainingAttempts) {
        return PasswordVerifyResponse.builder()
                .verified(false)
                .hasPassword(true)
                .isLocked(false)
                .remainingAttempts(remainingAttempts)
                .build();
    }

    /**
     * 创建锁定响应
     */
    public static PasswordVerifyResponse locked(long remainingSeconds) {
        return PasswordVerifyResponse.builder()
                .verified(false)
                .hasPassword(true)
                .isLocked(true)
                .lockRemainingSeconds(remainingSeconds)
                .build();
    }
}
