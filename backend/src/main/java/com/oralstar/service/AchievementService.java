package com.oralstar.service;

import com.oralstar.dto.AchievementListResponse;
import com.oralstar.dto.PracticeResultResponse;
import com.oralstar.entity.Achievement;

import java.math.BigDecimal;
import java.util.List;

/**
 * 成就勋章服务接口
 */
public interface AchievementService {

    /**
     * 获取成就列表（包含已解锁和未解锁的所有勋章）
     * 
     * @param childId 孩子ID
     * @return 成就列表响应
     */
    AchievementListResponse getAchievementList(Long childId);

    /**
     * 检测并解锁新成就
     * 
     * @param childId 孩子ID
     * @param accuracy 本次练习正确率
     * @param totalQuestions 本次练习总题数
     * @param streakDays 连续打卡天数
     * @return 新解锁的成就列表
     */
    List<PracticeResultResponse.AchievementInfo> checkAndUnlockAchievements(
            Long childId, BigDecimal accuracy, int totalQuestions, int streakDays);

    /**
     * 获取孩子已解锁的所有成就
     * 
     * @param childId 孩子ID
     * @return 成就列表
     */
    List<Achievement> getAchievementsByChildId(Long childId);

    /**
     * 标记成就为已查看
     * 
     * @param childId 孩子ID
     */
    void markAchievementsAsViewed(Long childId);
}
