package com.oralstar.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.oralstar.dto.AchievementListResponse;
import com.oralstar.dto.PracticeResultResponse;
import com.oralstar.entity.Achievement;
import com.oralstar.mapper.AchievementMapper;
import com.oralstar.mapper.CheckinRecordMapper;
import com.oralstar.mapper.PracticeRecordMapper;
import com.oralstar.service.AchievementService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 成就勋章服务实现类
 * 
 * 勋章类型：
 * 正确率勋章（4个）：
 *   accuracy_80: 小小数学家（单次练习正确率≥80%）
 *   accuracy_90: 数学小达人（单次练习正确率≥90%）
 *   accuracy_100: 数学小天才（单次练习正确率100%，≥10题）
 *   accuracy_master: 零失误大师（累计10次100%正确率）
 * 
 * 数量勋章（4个）：
 *   count_100: 百题斩（累计完成100题）
 *   count_1000: 千题斩（累计完成1000题）
 *   count_10000: 万题斩（累计完成10000题）
 *   count_50000: 题海无涯（累计完成50000题）
 * 
 * 坚持勋章（4个）：
 *   streak_3: 初露锋芒（连续打卡3天）
 *   streak_7: 小有成就（连续打卡7天）
 *   streak_30: 持之以恒（连续打卡30天）
 *   streak_100: 学霸养成（连续打卡100天）
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AchievementServiceImpl implements AchievementService {

    private final AchievementMapper achievementMapper;
    private final PracticeRecordMapper practiceRecordMapper;
    private final CheckinRecordMapper checkinRecordMapper;

    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final int TOTAL_ACHIEVEMENTS = 12;

    /**
     * 勋章定义：code -> (name, description)
     */
    private static final Map<String, String[]> ACHIEVEMENT_DEFINITIONS = new HashMap<>();
    
    static {
        // 正确率勋章
        ACHIEVEMENT_DEFINITIONS.put("accuracy_80", new String[]{"小小数学家", "单次练习正确率≥80%"});
        ACHIEVEMENT_DEFINITIONS.put("accuracy_90", new String[]{"数学小达人", "单次练习正确率≥90%"});
        ACHIEVEMENT_DEFINITIONS.put("accuracy_100", new String[]{"数学小天才", "单次练习正确率100%（≥10题）"});
        ACHIEVEMENT_DEFINITIONS.put("accuracy_master", new String[]{"零失误大师", "累计10次100%正确率"});
        
        // 数量勋章
        ACHIEVEMENT_DEFINITIONS.put("count_100", new String[]{"百题斩", "累计完成100题"});
        ACHIEVEMENT_DEFINITIONS.put("count_1000", new String[]{"千题斩", "累计完成1000题"});
        ACHIEVEMENT_DEFINITIONS.put("count_10000", new String[]{"万题斩", "累计完成10000题"});
        ACHIEVEMENT_DEFINITIONS.put("count_50000", new String[]{"题海无涯", "累计完成50000题"});
        
        // 坚持勋章
        ACHIEVEMENT_DEFINITIONS.put("streak_3", new String[]{"初露锋芒", "连续打卡3天"});
        ACHIEVEMENT_DEFINITIONS.put("streak_7", new String[]{"小有成就", "连续打卡7天"});
        ACHIEVEMENT_DEFINITIONS.put("streak_30", new String[]{"持之以恒", "连续打卡30天"});
        ACHIEVEMENT_DEFINITIONS.put("streak_100", new String[]{"学霸养成", "连续打卡100天"});
    }

    @Override
    @Transactional
    public List<PracticeResultResponse.AchievementInfo> checkAndUnlockAchievements(
            Long childId, BigDecimal accuracy, int totalQuestions, int streakDays) {
        
        List<PracticeResultResponse.AchievementInfo> newAchievements = new ArrayList<>();
        
        // 获取已解锁的勋章代码
        List<String> unlockedCodes = achievementMapper.selectAchievementCodesByChildId(childId);
        
        // 1. 检查正确率勋章
        checkAccuracyAchievements(childId, accuracy, totalQuestions, unlockedCodes, newAchievements);
        
        // 2. 检查数量勋章
        checkCountAchievements(childId, unlockedCodes, newAchievements);
        
        // 3. 检查坚持勋章
        checkStreakAchievements(childId, streakDays, unlockedCodes, newAchievements);
        
        log.info("成就检测完成: childId={}, 新解锁成就数={}", childId, newAchievements.size());
        
        return newAchievements;
    }

    /**
     * 检查正确率勋章
     */
    private void checkAccuracyAchievements(Long childId, BigDecimal accuracy, int totalQuestions,
                                           List<String> unlockedCodes, 
                                           List<PracticeResultResponse.AchievementInfo> newAchievements) {
        if (accuracy == null) {
            return;
        }
        
        double acc = accuracy.doubleValue();
        
        // accuracy_80: 单次练习正确率≥80%
        if (acc >= 80.0 && !unlockedCodes.contains("accuracy_80")) {
            unlockAchievement(childId, "accuracy_80", newAchievements);
        }
        
        // accuracy_90: 单次练习正确率≥90%
        if (acc >= 90.0 && !unlockedCodes.contains("accuracy_90")) {
            unlockAchievement(childId, "accuracy_90", newAchievements);
        }
        
        // accuracy_100: 单次练习正确率100%（≥10题）
        if (acc == 100.0 && totalQuestions >= 10 && !unlockedCodes.contains("accuracy_100")) {
            unlockAchievement(childId, "accuracy_100", newAchievements);
        }
        
        // accuracy_master: 累计10次100%正确率
        if (acc == 100.0 && totalQuestions >= 10 && !unlockedCodes.contains("accuracy_master")) {
            Integer perfectCount = practiceRecordMapper.countPerfectPractices(childId);
            if (perfectCount != null && perfectCount >= 10) {
                unlockAchievement(childId, "accuracy_master", newAchievements);
            }
        }
    }

    /**
     * 检查数量勋章
     */
    private void checkCountAchievements(Long childId, List<String> unlockedCodes,
                                        List<PracticeResultResponse.AchievementInfo> newAchievements) {
        Integer totalQuestions = practiceRecordMapper.sumTotalQuestionsByChildId(childId);
        if (totalQuestions == null) {
            totalQuestions = 0;
        }
        
        // count_100: 累计完成100题
        if (totalQuestions >= 100 && !unlockedCodes.contains("count_100")) {
            unlockAchievement(childId, "count_100", newAchievements);
        }
        
        // count_1000: 累计完成1000题
        if (totalQuestions >= 1000 && !unlockedCodes.contains("count_1000")) {
            unlockAchievement(childId, "count_1000", newAchievements);
        }
        
        // count_10000: 累计完成10000题
        if (totalQuestions >= 10000 && !unlockedCodes.contains("count_10000")) {
            unlockAchievement(childId, "count_10000", newAchievements);
        }
        
        // count_50000: 累计完成50000题
        if (totalQuestions >= 50000 && !unlockedCodes.contains("count_50000")) {
            unlockAchievement(childId, "count_50000", newAchievements);
        }
    }

    /**
     * 检查坚持勋章
     */
    private void checkStreakAchievements(Long childId, int streakDays, List<String> unlockedCodes,
                                         List<PracticeResultResponse.AchievementInfo> newAchievements) {
        // streak_3: 连续打卡3天
        if (streakDays >= 3 && !unlockedCodes.contains("streak_3")) {
            unlockAchievement(childId, "streak_3", newAchievements);
        }
        
        // streak_7: 连续打卡7天
        if (streakDays >= 7 && !unlockedCodes.contains("streak_7")) {
            unlockAchievement(childId, "streak_7", newAchievements);
        }
        
        // streak_30: 连续打卡30天
        if (streakDays >= 30 && !unlockedCodes.contains("streak_30")) {
            unlockAchievement(childId, "streak_30", newAchievements);
        }
        
        // streak_100: 连续打卡100天
        if (streakDays >= 100 && !unlockedCodes.contains("streak_100")) {
            unlockAchievement(childId, "streak_100", newAchievements);
        }
    }

    /**
     * 解锁成就
     */
    private void unlockAchievement(Long childId, String code, 
                                   List<PracticeResultResponse.AchievementInfo> newAchievements) {
        String[] definition = ACHIEVEMENT_DEFINITIONS.get(code);
        if (definition == null) {
            log.warn("未知的勋章代码: {}", code);
            return;
        }
        
        // 插入成就记录
        Achievement achievement = new Achievement();
        achievement.setChildId(childId);
        achievement.setAchievementCode(code);
        achievement.setAchievementName(definition[0]);
        achievement.setUnlockedAt(LocalDateTime.now());
        achievement.setIsNew(true);
        achievementMapper.insert(achievement);
        
        // 添加到返回列表
        PracticeResultResponse.AchievementInfo info = new PracticeResultResponse.AchievementInfo();
        info.setCode(code);
        info.setName(definition[0]);
        info.setDescription(definition[1]);
        newAchievements.add(info);
        
        log.info("解锁成就: childId={}, code={}, name={}", childId, code, definition[0]);
    }

    @Override
    public List<Achievement> getAchievementsByChildId(Long childId) {
        LambdaQueryWrapper<Achievement> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Achievement::getChildId, childId)
               .orderByDesc(Achievement::getUnlockedAt);
        return achievementMapper.selectList(wrapper);
    }

    @Override
    @Transactional
    public void markAchievementsAsViewed(Long childId) {
        LambdaUpdateWrapper<Achievement> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(Achievement::getChildId, childId)
               .eq(Achievement::getIsNew, true)
               .set(Achievement::getIsNew, false);
        achievementMapper.update(null, wrapper);
    }

    @Override
    public AchievementListResponse getAchievementList(Long childId) {
        AchievementListResponse response = new AchievementListResponse();
        
        // 获取已解锁的勋章
        List<Achievement> unlockedAchievements = getAchievementsByChildId(childId);
        Set<String> unlockedCodes = unlockedAchievements.stream()
                .map(Achievement::getAchievementCode)
                .collect(Collectors.toSet());
        
        // 构建已解锁勋章的Map，方便查询解锁时间
        Map<String, Achievement> unlockedMap = unlockedAchievements.stream()
                .collect(Collectors.toMap(Achievement::getAchievementCode, a -> a));
        
        // 获取当前进度数据
        Integer totalQuestions = practiceRecordMapper.sumTotalQuestionsByChildId(childId);
        if (totalQuestions == null) totalQuestions = 0;
        
        Integer perfectCount = practiceRecordMapper.countPerfectPractices(childId);
        if (perfectCount == null) perfectCount = 0;
        
        Integer streakDays = checkinRecordMapper.calculateStreakDays(childId, LocalDate.now());
        if (streakDays == null) streakDays = 0;
        
        // 构建12个勋章的完整列表
        List<AchievementListResponse.AchievementItem> achievements = new ArrayList<>();
        AchievementListResponse.NextAchievement nextAchievement = null;
        int minProgressPercent = 101; // 用于找到进度最高的未解锁勋章
        
        // 按顺序定义所有勋章
        List<String[]> allAchievements = getAllAchievementDefinitions();
        
        for (String[] def : allAchievements) {
            String code = def[0];
            String name = def[1];
            String description = def[2];
            String condition = def[3];
            String category = def[4];
            String icon = def[5];
            int target = Integer.parseInt(def[6]);
            
            AchievementListResponse.AchievementItem item = new AchievementListResponse.AchievementItem();
            item.setCode(code);
            item.setName(name);
            item.setDescription(description);
            item.setCondition(condition);
            item.setCategory(category);
            item.setIcon(icon);
            
            if (unlockedCodes.contains(code)) {
                // 已解锁
                item.setIsUnlocked(true);
                Achievement achievement = unlockedMap.get(code);
                if (achievement.getUnlockedAt() != null) {
                    item.setUnlockedAt(achievement.getUnlockedAt().format(DATE_TIME_FORMATTER));
                }
                item.setProgress(null);
                item.setProgressPercent(100);
            } else {
                // 未解锁，计算进度
                item.setIsUnlocked(false);
                item.setUnlockedAt(null);
                
                int current = getCurrentProgress(code, totalQuestions, perfectCount, streakDays);
                int progressPercent = Math.min((current * 100) / target, 99); // 未解锁最多显示99%
                
                item.setProgress(current + "/" + target);
                item.setProgressPercent(progressPercent);
                
                // 找到进度最高的未解锁勋章作为下一个目标
                int remaining = target - current;
                if (remaining > 0 && (100 - progressPercent) < minProgressPercent) {
                    minProgressPercent = 100 - progressPercent;
                    nextAchievement = new AchievementListResponse.NextAchievement();
                    nextAchievement.setCode(code);
                    nextAchievement.setName(name);
                    nextAchievement.setCondition(condition);
                    nextAchievement.setProgress(current + "/" + target);
                    nextAchievement.setProgressPercent(progressPercent);
                    nextAchievement.setIcon(icon);
                }
            }
            
            achievements.add(item);
        }
        
        response.setAchievements(achievements);
        response.setUnlockedCount(unlockedCodes.size());
        response.setTotalCount(TOTAL_ACHIEVEMENTS);
        response.setNextAchievement(nextAchievement); // 全部解锁时为null
        
        log.info("获取成就列表: childId={}, unlockedCount={}", childId, unlockedCodes.size());
        
        return response;
    }
    
    /**
     * 获取所有勋章定义
     * 返回格式: [code, name, description, condition, category, icon, target]
     */
    private List<String[]> getAllAchievementDefinitions() {
        List<String[]> definitions = new ArrayList<>();
        
        // 正确率勋章（4个）
        definitions.add(new String[]{"accuracy_80", "小小数学家", "单次练习正确率达到80%", "单次练习正确率≥80%", "accuracy", "🎯", "80"});
        definitions.add(new String[]{"accuracy_90", "数学小达人", "单次练习正确率达到90%", "单次练习正确率≥90%", "accuracy", "🏹", "90"});
        definitions.add(new String[]{"accuracy_100", "数学小天才", "单次练习正确率100%且题数≥10", "单次练习正确率100%（≥10题）", "accuracy", "💯", "100"});
        definitions.add(new String[]{"accuracy_master", "零失误大师", "累计10次100%正确率", "累计10次100%正确率", "accuracy", "👑", "10"});
        
        // 数量勋章（4个）
        definitions.add(new String[]{"count_100", "百题斩", "累计完成100道题目", "累计完成100题", "count", "⚔️", "100"});
        definitions.add(new String[]{"count_1000", "千题斩", "累计完成1000道题目", "累计完成1000题", "count", "🗡️", "1000"});
        definitions.add(new String[]{"count_10000", "万题斩", "累计完成10000道题目", "累计完成10000题", "count", "🏆", "10000"});
        definitions.add(new String[]{"count_50000", "题海无涯", "累计完成50000道题目", "累计完成50000题", "count", "🌊", "50000"});
        
        // 坚持勋章（4个）
        definitions.add(new String[]{"streak_3", "初露锋芒", "连续打卡3天", "连续打卡3天", "streak", "🔥", "3"});
        definitions.add(new String[]{"streak_7", "小有成就", "连续打卡7天", "连续打卡7天", "streak", "⭐", "7"});
        definitions.add(new String[]{"streak_30", "持之以恒", "连续打卡30天", "连续打卡30天", "streak", "🌟", "30"});
        definitions.add(new String[]{"streak_100", "学霸养成", "连续打卡100天", "连续打卡100天", "streak", "💎", "100"});
        
        return definitions;
    }
    
    /**
     * 获取当前进度
     */
    private int getCurrentProgress(String code, int totalQuestions, int perfectCount, int streakDays) {
        if (code.startsWith("accuracy_")) {
            if (code.equals("accuracy_master")) {
                return perfectCount;
            }
            // 正确率勋章的进度无法用数字表示，返回0
            return 0;
        } else if (code.startsWith("count_")) {
            return totalQuestions;
        } else if (code.startsWith("streak_")) {
            return streakDays;
        }
        return 0;
    }
}
