package com.oralstar.dto;

import lombok.Data;

import java.util.List;

/**
 * 练习结果响应 DTO
 */
@Data
public class PracticeResultResponse {

    /**
     * 获得的经验值
     */
    private Integer expEarned;

    /**
     * 是否升级
     */
    private Boolean levelUp;

    /**
     * 新等级（如果升级了）
     */
    private Integer newLevel;

    /**
     * 当前总经验值
     */
    private Integer totalExp;

    /**
     * 升级所需经验值
     */
    private Integer expToNextLevel;

    /**
     * 新解锁的成就列表
     */
    private List<AchievementInfo> newAchievements;

    /**
     * 连续打卡天数
     */
    private Integer streakDays;

    /**
     * 今日是否首次完成练习
     */
    private Boolean isFirstPracticeToday;

    /**
     * 本次练习正确率
     */
    private Double accuracy;

    /**
     * 本次练习正确题数
     */
    private Integer correctCount;

    /**
     * 本次练习总题数
     */
    private Integer totalQuestions;

    /**
     * 成就信息内部类
     */
    @Data
    public static class AchievementInfo {
        /**
         * 勋章代码
         */
        private String code;

        /**
         * 勋章名称
         */
        private String name;

        /**
         * 勋章描述
         */
        private String description;
    }
}
