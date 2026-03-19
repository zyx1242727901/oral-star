package com.oralstar.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 验证密码请求DTO
 */
@Data
public class PasswordVerifyRequest {

    /**
     * 密码
     */
    @NotBlank(message = "密码不能为空")
    private String password;
}
