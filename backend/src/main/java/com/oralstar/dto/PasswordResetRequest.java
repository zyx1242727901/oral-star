package com.oralstar.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

/**
 * 重置密码请求DTO
 */
@Data
public class PasswordResetRequest {

    /**
     * 新密码，4-6位数字
     */
    @NotBlank(message = "新密码不能为空")
    @Pattern(regexp = "^\\d{4,6}$", message = "密码必须为4-6位数字")
    private String newPassword;
}
