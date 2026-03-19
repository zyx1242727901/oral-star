package com.oralstar.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 提交答案请求DTO
 */
@Data
public class SubmitAnswerRequest {

    /**
     * 题目ID（必填）
     */
    @NotBlank(message = "题目ID不能为空")
    private String questionId;

    /**
     * 用户答案（必填）
     */
    @NotBlank(message = "答案不能为空")
    private String answer;

    /**
     * 孩子ID（必填）
     */
    @NotNull(message = "孩子ID不能为空")
    private Long childId;

    /**
     * 用时秒数（可选）
     */
    private Integer timeSpent;
}
