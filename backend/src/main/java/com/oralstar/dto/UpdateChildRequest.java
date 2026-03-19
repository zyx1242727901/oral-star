package com.oralstar.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 更新孩子信息请求DTO
 */
@Data
public class UpdateChildRequest {

    /**
     * 孩子ID（必填）
     */
    @NotNull(message = "孩子ID不能为空")
    private Long childId;

    /**
     * 孩子姓名（可选）
     * 最多8个字符，仅允许中文、英文、数字
     */
    @Size(max = 8, message = "孩子姓名最多8个字符")
    @Pattern(regexp = "^[\\u4e00-\\u9fa5a-zA-Z0-9]*$", message = "姓名只能包含中文、英文、数字")
    private String name;

    /**
     * 年级（可选）
     * 范围：1-5
     */
    @Min(value = 1, message = "年级必须在1-5之间")
    @Max(value = 5, message = "年级必须在1-5之间")
    private Integer grade;

    /**
     * 头像编号（可选）
     * 范围：1-12
     */
    @Min(value = 1, message = "头像编号必须在1-12之间")
    @Max(value = 12, message = "头像编号必须在1-12之间")
    private Integer avatarId;

    /**
     * 每日目标题数（可选）
     * 范围：10-100，必须是5的倍数
     */
    @Min(value = 10, message = "每日目标必须在10-100之间")
    @Max(value = 100, message = "每日目标必须在10-100之间")
    private Integer dailyTarget;
}
