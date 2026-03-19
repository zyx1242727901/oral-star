package com.oralstar.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 周报数据响应DTO
 */
@Data
public class WeeklyReportResponse {

    /**
     * 本周练习天数
     */
    private Integer practiceDays;

    /**
     * 本周总题数
     */
    private Integer totalQuestions;

    /**
     * 本周正确题数
     */
    private Integer correctCount;

    /**
     * 本周平均正确率（百分比）
     */
    private BigDecimal averageAccuracy;

    /**
     * 本周总用时（秒）
     */
    private Integer totalDurationSeconds;

    /**
     * 本周获得经验值
     */
    private Integer expEarned;

    /**
     * 每日练习数据（周一到周日）
     */
    private List<DailyData> dailyData;

    /**
     * 薄弱点分析（仅VIP可见，非VIP返回null）
     */
    private List<WeakPoint> weakPoints;

    /**
     * 与上周对比（仅VIP可见，非VIP返回null）
     */
    private Comparison comparison;

    /**
     * 每日练习数据
     */
    @Data
    public static class DailyData {
        /**
         * 日期（格式：MM-dd）
         */
        private String date;

        /**
         * 星期几（1-7，1表示周一）
         */
        private Integer dayOfWeek;

        /**
         * 当天题数
         */
        private Integer questionCount;

        /**
         * 当天正确率
         */
        private BigDecimal accuracy;

        /**
         * 是否已打卡
         */
        private Boolean checkedIn;
    }

    /**
     * 薄弱点
     */
    @Data
    public static class WeakPoint {
        /**
         * 题型（如：add-加法，sub-减法，mul-乘法，div-除法）
         */
        private String questionType;

        /**
         * 题型名称
         */
        private String questionTypeName;

        /**
         * 错误次数
         */
        private Integer wrongCount;

        /**
         * 建议
         */
        private String suggestion;
    }

    /**
     * 与上周对比
     */
    @Data
    public static class Comparison {
        /**
         * 题数变化（正数表示增加，负数表示减少）
         */
        private Integer questionCountChange;

        /**
         * 正确率变化（百分点）
         */
        private BigDecimal accuracyChange;

        /**
         * 练习天数变化
         */
        private Integer practiceDaysChange;

        /**
         * 总体评价（improved-进步，declined-退步，stable-稳定）
         */
        private String evaluation;
    }
}
