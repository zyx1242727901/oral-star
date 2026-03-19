package com.oralstar.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

/**
 * 设置密码请求DTO
 */
@Data
public class PasswordSetRequest {

    /**
     * 密码，4-6位数字
     */
    @NotBlank(message = "密码不能为空")
    @Pattern(regexp = "^\\d{4,6}$", message = "密码必须为4-6位数字")
    private String password;
}
