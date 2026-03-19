package com.oralstar.dto;

import lombok.Builder;
import lombok.Data;

/**
 * 补签响应DTO
 */
@Data
@Builder
public class MakeupCheckinResponse {

    /**
     * 是否成功
     */
    private Boolean success;

    /**
     * 补签后的新连续打卡天数
     */
    private Integer newStreakDays;
}
