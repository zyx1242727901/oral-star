package com.oralstar.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.util.List;

/**
 * 创建孩子档案请求DTO
 */
@Data
public class CreateChildRequest {

    /**
     * 孩子姓名，最多8个字符，仅允许中文、英文、数字
     */
    @NotBlank(message = "孩子姓名不能为空")
    @Size(max = 8, message = "孩子姓名最多8个字符")
    @Pattern(regexp = "^[\\u4e00-\\u9fa5a-zA-Z0-9]+$", message = "姓名只能包含中文、英文、数字")
    private String name;

    /**
     * 年级：1-5
     */
    @NotNull(message = "年级不能为空")
    @Min(value = 1, message = "年级必须在1-5之间")
    @Max(value = 5, message = "年级必须在1-5之间")
    private Integer grade;

    /**
     * 摸底测试结果
     * 每个元素表示一道题的答题结果：true-正确，false-错误
     */
    @NotNull(message = "摸底测试结果不能为空")
    @Size(min = 3, max = 3, message = "摸底测试必须包含3道题的结果")
    private List<Boolean> quizResults;

    /**
     * 头像编号：1-12，可选，默认随机分配
     */
    @Min(value = 1, message = "头像编号必须在1-12之间")
    @Max(value = 12, message = "头像编号必须在1-12之间")
    private Integer avatarId;
}
