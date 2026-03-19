package com.oralstar.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 登录请求DTO
 */
@Data
public class LoginRequest {

    /**
     * 微信登录code
     */
    @NotBlank(message = "code不能为空")
    private String code;

    /**
     * 邀请码（可选，用于记录邀请关系）
     */
    private String inviteCode;
}
