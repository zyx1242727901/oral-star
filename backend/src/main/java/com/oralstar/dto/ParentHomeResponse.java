package com.oralstar.dto;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 家长首页响应 DTO
 */
@Data
public class ParentHomeResponse {

    /**
     * 是否有孩子档案
     */
    private Boolean hasChild;

    /**
     * 孩子信息
     */
    private ChildInfo childInfo;

    /**
     * 今日统计
     */
    private TodayStats todayStats;

    /**
     * 本周统计
     */
    private WeekStats weekStats;

    /**
     * 错题数量
     */
    private Integer wrongCount;

    /**
     * 孩子信息内部类
     */
    @Data
    public static class ChildInfo {
        /**
         * 孩子ID
         */
        private Long id;

        /**
         * 孩子姓名
         */
        private String name;

        /**
         * 年级
         */
        private Integer grade;

        /**
         * 头像编号
         */
        private Integer avatarId;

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

        /**
         * 主题色
         */
        private String themeColor;
    }

    /**
     * 今日统计内部类
     */
    @Data
    public static class TodayStats {
        /**
         * 今日已完成题数
         */
        private Integer completed;

        /**
         * 今日目标题数
         */
        private Integer target;

        /**
         * 今日正确率（百分比）
         */
        private BigDecimal accuracy;

        /**
         * 连续打卡天数
         */
        private Integer streakDays;
    }

    /**
     * 本周统计内部类
     */
    @Data
    public static class WeekStats {
        /**
         * 本周完成总题数
         */
        private Integer totalQuestions;

        /**
         * 本周平均正确率（百分比）
         */
        private BigDecimal avgAccuracy;

        /**
         * 本周练习天数
         */
        private Integer practiceDays;
    }
}
