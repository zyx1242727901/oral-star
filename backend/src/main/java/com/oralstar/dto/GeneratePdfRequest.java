
package com.oralstar.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * 生成PDF请求DTO
 */
@Data
public class GeneratePdfRequest {
    
    /**
     * 孩子ID
     */
    @NotNull(message = "孩子ID不能为空")
    private Long childId;
    
    /**
     * 题目数量：20/50/100
     */
    @NotNull(message = "题目数量不能为空")
    @Min(value = 1, message = "题目数量必须大于0")
    private Integer questionCount;
    
    /**
     * 题型列表：add/sub/mul/div
     */
    @NotEmpty(message = "请至少选择一种题型")
    private List<String> questionTypes;
    
    /**
     * 难度（可选，不传则使用孩子当前难度）
     */
    private String difficulty;
    
    /**
     * 是否包含答案页，默认true
     */
    private Boolean includeAnswer = true;
    
    /**
     * 纸张方向：vertical（竖版）/horizontal（横版），默认vertical
     */
    private String orientation = "vertical";
    
    /**
     * 是否显示孩子姓名
     */
    private Boolean showChildName = true;
}
