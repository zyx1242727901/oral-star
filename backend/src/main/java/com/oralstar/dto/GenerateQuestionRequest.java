package com.oralstar.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * 生成题目请求DTO
 */
@Data
public class GenerateQuestionRequest {

    /**
     * 孩子ID（必填）
     */
    @NotNull(message = "孩子ID不能为空")
    private Long childId;

    /**
     * 生成题目数量（默认20，最大100）
     */
    @Min(value = 1, message = "题目数量至少为1")
    @Max(value = 100, message = "单次最多生成100道题")
    private Integer count = 20;

    /**
     * 题目类型列表（可选）
     * 支持的类型：add, sub, mul, div, decimal_add, decimal_sub, fraction_add, fraction_sub
     */
    private List<String> questionTypes;
}
