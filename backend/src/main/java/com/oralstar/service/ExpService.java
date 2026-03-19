package com.oralstar.service;

import java.math.BigDecimal;

/**
 * 经验值计算服务接口
 */
public interface ExpService {

    /**
     * 计算练习获得的经验值
     * 
     * @param correctCount 正确题数
     * @param accuracy 正确率（百分比，如85.50）
     * @param streakDays 连续打卡天数
     * @param isFirstPracticeToday 是否今日首次完成练习
     * @return 获得的经验值
     */
    int calculateExp(int correctCount, BigDecimal accuracy, int streakDays, boolean isFirstPracticeToday);

    /**
     * 根据经验值计算等级
     * 
     * @param totalExp 总经验值
     * @return 等级
     */
    int calculateLevel(int totalExp);

    /**
     * 计算升级到下一级所需的经验值
     * 
     * @param level 当前等级
     * @return 升级所需经验值
     */
    int getExpForLevel(int level);

    /**
     * 计算距离下一级还需要多少经验值
     * 
     * @param currentLevel 当前等级
     * @param currentExp 当前总经验值
     * @return 距离下一级的经验值
     */
    int getExpToNextLevel(int currentLevel, int currentExp);
}
