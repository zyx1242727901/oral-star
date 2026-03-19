package com.oralstar.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 绑定邀请请求DTO
 */
@Data
public class BindInviteRequest {

    /**
     * 邀请码（6位）
     */
    @NotBlank(message = "邀请码不能为空")
    @Size(min = 6, max = 6, message = "邀请码格式不正确")
    private String inviteCode;

    /**
     * 设备ID（用于防止同一设备重复绑定）
     */
    private String deviceId;
}
