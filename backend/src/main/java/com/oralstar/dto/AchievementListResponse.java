
package com.oralstar.dto;

import lombok.Data;

import java.util.List;

/**
 * 成就列表响应DTO
 */
@Data
public class AchievementListResponse {

    /**
     * 成就列表（12个勋章位）
     */
    private List<AchievementItem> achievements;

    /**
     * 已解锁数量
     */
    private Integer unlockedCount;

    /**
     * 总勋章数量
     */
    private Integer totalCount;

    /**
     * 下一个待解锁的勋章（全部解锁时为null）
     */
    private NextAchievement nextAchievement;

    /**
     * 成就项
     */
    @Data
    public static class AchievementItem {
        /**
         * 勋章代码
         */
        private String code;

        /**
         * 勋章名称
         */
        private String name;

        /**
         * 勋章描述/解锁条件
         */
        private String description;

        /**
         * 解锁条件描述
         */
        private String condition;

        /**
         * 是否已解锁
         */
        private Boolean isUnlocked;

        /**
         * 解锁时间（已解锁时有值，格式：yyyy-MM-dd HH:mm:ss）
         */
        private String unlockedAt;

        /**
         * 当前进度（未解锁时有值，如：50/100）
         */
        private String progress;

        /**
         * 进度百分比（0-100）
         */
        private Integer progressPercent;

        /**
         * 勋章图标
         */
        private String icon;

        /**
         * 勋章分类：accuracy/count/streak
         */
        private String category;
    }

    /**
     * 下一个待解锁的勋章
     */
    @Data
    public static class NextAchievement {
        /**
         * 勋章代码
         */
        private String code;

        /**
         * 勋章名称
         */
        private String name;

        /**
         * 解锁条件描述
         */
        private String condition;

        /**
         * 当前进度
         */
        private String progress;

        /**
         * 进度百分比（0-100）
         */
        private Integer progressPercent;

        /**
         * 勋章图标
         */
        private String icon;
    }
}
