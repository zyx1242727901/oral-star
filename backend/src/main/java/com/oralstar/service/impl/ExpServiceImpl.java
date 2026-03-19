package com.oralstar.service.impl;

import com.oralstar.service.ExpService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

/**
 * 经验值计算服务实现类
 * 
 * 经验值计算规则：
 * 1. 基础经验：答对1题 = 10经验
 * 2. 正确率加成：
 *    - ≥90%：+20%
 *    - ≥80%：+10%
 *    - <80%：无加成
 * 3. 连续打卡加成：
 *    - 连续7天：+5%
 *    - 连续30天：+10%
 *    - 连续100天：+15%
 * 4. 首次完成当日练习：额外+50经验
 * 
 * 等级系统：
 * - 1级：0-100经验
 * - 2级：101-300经验
 * - 3级：301-600经验
 * - ...（每级所需经验递增）
 * - 满级：99级
 */
@Slf4j
@Service
public class ExpServiceImpl implements ExpService {

    /**
     * 基础经验：每答对1题获得10经验
     */
    private static final int BASE_EXP_PER_CORRECT = 10;

    /**
     * 首次完成当日练习额外经验
     */
    private static final int FIRST_PRACTICE_BONUS = 50;

    /**
     * 最大等级
     */
    private static final int MAX_LEVEL = 99;

    @Override
    public int calculateExp(int correctCount, BigDecimal accuracy, int streakDays, boolean isFirstPracticeToday) {
        // 1. 计算基础经验
        int baseExp = correctCount * BASE_EXP_PER_CORRECT;
        
        // 2. 计算正确率加成
        double accuracyBonus = calculateAccuracyBonus(accuracy);
        
        // 3. 计算连续打卡加成
        double streakBonus = calculateStreakBonus(streakDays);
        
        // 4. 应用加成
        double totalBonus = 1.0 + accuracyBonus + streakBonus;
        int totalExp = (int) Math.round(baseExp * totalBonus);
        
        // 5. 首次完成当日练习额外奖励
        if (isFirstPracticeToday) {
            totalExp += FIRST_PRACTICE_BONUS;
        }
        
        log.info("经验值计算: 正确题数={}, 正确率={}, 连续打卡天数={}, 首次练习={}, 基础经验={}, 加成比例={}, 总经验={}",
                correctCount, accuracy, streakDays, isFirstPracticeToday, baseExp, totalBonus, totalExp);
        
        return totalExp;
    }

    /**
     * 计算正确率加成
     */
    private double calculateAccuracyBonus(BigDecimal accuracy) {
        if (accuracy == null) {
            return 0.0;
        }
        double acc = accuracy.doubleValue();
        if (acc >= 90.0) {
            return 0.20; // +20%
        } else if (acc >= 80.0) {
            return 0.10; // +10%
        }
        return 0.0;
    }

    /**
     * 计算连续打卡加成
     */
    private double calculateStreakBonus(int streakDays) {
        if (streakDays >= 100) {
            return 0.15; // +15%
        } else if (streakDays >= 30) {
            return 0.10; // +10%
        } else if (streakDays >= 7) {
            return 0.05; // +5%
        }
        return 0.0;
    }

    @Override
    public int calculateLevel(int totalExp) {
        int level = 1;
        int expRequired = 0;
        
        while (level < MAX_LEVEL) {
            expRequired += getExpForLevel(level);
            if (totalExp < expRequired) {
                break;
            }
            level++;
        }
        
        return level;
    }

    @Override
    public int getExpForLevel(int level) {
        // 等级经验公式：level * 100
        // 1级：100经验
        // 2级：200经验（累计300）
        // 3级：300经验（累计600）
        // ...
        return level * 100;
    }

    @Override
    public int getExpToNextLevel(int currentLevel, int currentExp) {
        if (currentLevel >= MAX_LEVEL) {
            return 0; // 已满级
        }
        
        // 计算当前等级所需的累计经验
        int expForCurrentLevel = 0;
        for (int i = 1; i <= currentLevel; i++) {
            expForCurrentLevel += getExpForLevel(i);
        }
        
        // 计算下一级所需的累计经验
        int expForNextLevel = expForCurrentLevel + getExpForLevel(currentLevel + 1);
        
        // 返回距离下一级的经验值
        return Math.max(0, expForNextLevel - currentExp);
    }
}
