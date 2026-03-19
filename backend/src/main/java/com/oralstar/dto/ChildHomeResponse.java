package com.oralstar.dto;

import lombok.Data;

import java.util.List;

/**
 * 孩子首页（星球首页）响应DTO
 */
@Data
public class ChildHomeResponse {

    /**
     * 孩子信息
     */
    private ChildInfo childInfo;

    /**
     * 今日进度
     */
    private TodayProgress todayProgress;

    /**
     * 勋章预览（最新6个）
     */
    private List<AchievementPreview> achievementsPreview;

    /**
     * 统计数据
     */
    private Stats stats;

    /**
     * 孩子信息
     */
    @Data
    public static class ChildInfo {
        private Long id;
        private String name;
        private Integer grade;
        private Integer avatarId;
        private Integer level;
        private String themeColor;
    }

    /**
     * 今日进度
     */
    @Data
    public static class TodayProgress {
        /**
         * 今日已完成题数
         */
        private Integer completed;

        /**
         * 每日目标题数
         */
        private Integer target;

        /**
         * 是否达成目标
         */
        private Boolean isTargetReached;
    }

    /**
     * 勋章预览
     */
    @Data
    public static class AchievementPreview {
        /**
         * 勋章代码
         */
        private String code;

        /**
         * 勋章名称
         */
        private String name;

        /**
         * 勋章图标
         */
        private String icon;

        /**
         * 解锁时间
         */
        private String unlockedAt;
    }

    /**
     * 统计数据
     */
    @Data
    public static class Stats {
        /**
         * 连续打卡天数
         */
        private Integer streakDays;

        /**
         * 累计答对题数
         */
        private Integer totalCorrect;

        /**
         * 当前等级
         */
        private Integer level;

        /**
         * 当前经验值
         */
        private Integer exp;

        /**
         * 升级所需经验值
         */
        private Integer expToNextLevel;
    }
}
