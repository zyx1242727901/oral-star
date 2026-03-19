
package com.oralstar.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 纸质练习录入响应DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaperSubmitResponse {

    /**
     * 获得的经验值
     */
    private Integer expEarned;

    /**
     * 连续打卡天数
     */
    private Integer streakDays;

    /**
     * 是否达成今日目标
     */
    private Boolean isTargetReached;

    /**
     * 正确率
     */
    private Double accuracy;

    /**
     * 是否升级
     */
    private Boolean levelUp;

    /**
     * 新等级
     */
    private Integer newLevel;

    /**
     * 当前总经验值
     */
    private Integer totalExp;

    /**
     * 距离下一级所需经验值
     */
    private Integer expToNextLevel;
}
