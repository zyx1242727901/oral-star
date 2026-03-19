package com.oralstar.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 补签请求DTO
 */
@Data
public class MakeupCheckinRequest {

    /**
     * 孩子ID
     */
    @NotNull(message = "孩子ID不能为空")
    private Long childId;
}
