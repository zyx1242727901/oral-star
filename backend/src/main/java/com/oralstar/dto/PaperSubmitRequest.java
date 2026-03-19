
package com.oralstar.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * 纸质练习录入请求DTO
 */
@Data
public class PaperSubmitRequest {

    /**
     * 孩子ID
     */
    @NotNull(message = "孩子ID不能为空")
    private Long childId;

    /**
     * 总题数
     */
    @NotNull(message = "总题数不能为空")
    @Min(value = 1, message = "总题数必须大于0")
    private Integer totalQuestions;

    /**
     * 正确题数
     */
    @NotNull(message = "正确题数不能为空")
    @Min(value = 0, message = "正确题数不能为负数")
    private Integer correctCount;

    /**
     * 题型列表（可多选）
     */
    @NotEmpty(message = "请至少选择一种题型")
    private List<String> questionTypes;

    /**
     * 难度（可选）
     */
    private String difficulty;
}
