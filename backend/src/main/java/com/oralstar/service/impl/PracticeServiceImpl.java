package com.oralstar.service.impl;

import com.oralstar.dto.CompletePracticeRequest;
import com.oralstar.dto.PaperSubmitRequest;
import com.oralstar.dto.PaperSubmitResponse;
import com.oralstar.dto.PracticeResultResponse;
import com.oralstar.entity.CheckinRecord;
import com.oralstar.entity.Child;
import com.oralstar.entity.PracticeRecord;
import com.oralstar.mapper.CheckinRecordMapper;
import com.oralstar.mapper.ChildMapper;
import com.oralstar.mapper.PracticeRecordMapper;
import com.oralstar.service.AchievementService;
import com.oralstar.service.ExpService;
import com.oralstar.service.PracticeService;
import com.oralstar.service.ChildService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 练习服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PracticeServiceImpl implements PracticeService {

    private final ChildMapper childMapper;
    private final PracticeRecordMapper practiceRecordMapper;
    private final CheckinRecordMapper checkinRecordMapper;
    private final ExpService expService;
    private final AchievementService achievementService;

    @Override
    @Transactional
    public PracticeResultResponse completePractice(CompletePracticeRequest request) {
        Long childId = request.getChildId();
        
        // 1. 获取孩子信息
        Child child = childMapper.selectById(childId);
        if (child == null) {
            throw new IllegalArgumentException("孩子档案不存在: " + childId);
        }
        
        // 2. 计算答题结果
        List<CompletePracticeRequest.AnswerRecord> answers = request.getAnswers();
        int totalQuestions = answers != null ? answers.size() : 0;
        int correctCount = 0;
        
        if (answers != null) {
            for (CompletePracticeRequest.AnswerRecord answer : answers) {
                if (Boolean.TRUE.equals(answer.getIsCorrect())) {
                    correctCount++;
                }
            }
        }
        
        // 计算正确率
        BigDecimal accuracy = BigDecimal.ZERO;
        if (totalQuestions > 0) {
            accuracy = BigDecimal.valueOf(correctCount)
                    .multiply(BigDecimal.valueOf(100))
                    .divide(BigDecimal.valueOf(totalQuestions), 2, RoundingMode.HALF_UP);
        }
        
        // 3. 检查今日是否首次练习
        LocalDate today = LocalDate.now();
        boolean isFirstPracticeToday = !practiceRecordMapper.existsByChildIdAndDate(childId, today);
        
        // 4. 获取连续打卡天数
        int streakDays = getStreakDays(childId, today);
        
        // 如果今日首次练习，连续打卡天数+1（因为今天还没记录）
        if (isFirstPracticeToday) {
            streakDays++;
        }
        
        // 5. 计算经验值
        int expEarned = expService.calculateExp(correctCount, accuracy, streakDays, isFirstPracticeToday);
        
        // 6. 更新孩子经验值和等级
        int oldLevel = child.getLevel() != null ? child.getLevel() : 1;
        int oldExp = child.getExp() != null ? child.getExp() : 0;
        int newTotalExp = oldExp + expEarned;
        int newLevel = expService.calculateLevel(newTotalExp);
        boolean levelUp = newLevel > oldLevel;
        
        // 更新孩子信息
        child.setExp(newTotalExp);
        child.setLevel(newLevel);
        childMapper.updateById(child);
        
        // 7. 保存练习记录
        PracticeRecord practiceRecord = new PracticeRecord();
        practiceRecord.setChildId(childId);
        practiceRecord.setPracticeDate(today);
        practiceRecord.setTotalQuestions(totalQuestions);
        practiceRecord.setCorrectCount(correctCount);
        practiceRecord.setAccuracy(accuracy);
        practiceRecord.setDurationSeconds(request.getDurationSeconds());
        practiceRecord.setDifficulty(request.getDifficulty());
        practiceRecord.setExpEarned(expEarned);
        practiceRecord.setCreatedAt(LocalDateTime.now());
        practiceRecordMapper.insert(practiceRecord);
        
        // 8. 更新打卡记录
        updateCheckinRecord(childId, today, totalQuestions);
        
        // 9. 检测并解锁成就
        List<PracticeResultResponse.AchievementInfo> newAchievements = 
                achievementService.checkAndUnlockAchievements(childId, accuracy, totalQuestions, streakDays);
        
        // 10. 构建响应
        PracticeResultResponse response = new PracticeResultResponse();
        response.setExpEarned(expEarned);
        response.setLevelUp(levelUp);
        response.setNewLevel(newLevel);
        response.setTotalExp(newTotalExp);
        response.setExpToNextLevel(expService.getExpToNextLevel(newLevel, newTotalExp));
        response.setNewAchievements(newAchievements);
        response.setStreakDays(streakDays);
        response.setIsFirstPracticeToday(isFirstPracticeToday);
        response.setAccuracy(accuracy.doubleValue());
        response.setCorrectCount(correctCount);
        response.setTotalQuestions(totalQuestions);
        
        log.info("练习完成: childId={}, 正确率={}, 经验值={}, 是否升级={}", 
                childId, accuracy, expEarned, levelUp);
        
        return response;
    }
    
    /**
     * 获取连续打卡天数
     */
    private int getStreakDays(Long childId, LocalDate today) {
        // 查询最近的打卡记录，计算连续天数
        Integer streakDays = checkinRecordMapper.calculateStreakDays(childId, today);
        return streakDays != null ? streakDays : 0;
    }
    
    /**
     * 更新打卡记录
     */
    private void updateCheckinRecord(Long childId, LocalDate today, int questionsCompleted) {
        CheckinRecord existingRecord = checkinRecordMapper.selectByChildIdAndDate(childId, today);
        
        if (existingRecord != null) {
            // 更新已有记录
            existingRecord.setQuestionsCompleted(
                    existingRecord.getQuestionsCompleted() + questionsCompleted);
            checkinRecordMapper.updateById(existingRecord);
        } else {
            // 创建新记录
            CheckinRecord newRecord = new CheckinRecord();
            newRecord.setChildId(childId);
            newRecord.setCheckinDate(today);
            newRecord.setQuestionsCompleted(questionsCompleted);
            newRecord.setCreatedAt(LocalDateTime.now());
            checkinRecordMapper.insert(newRecord);
        }
    }

    @Override
    @Transactional
    public PaperSubmitResponse submitPaperPractice(PaperSubmitRequest request) {
        Long childId = request.getChildId();
        LocalDate today = LocalDate.now();
        
        // 1. 获取孩子信息
        Child child = childMapper.selectById(childId);
        if (child == null) {
            throw new IllegalArgumentException("孩子档案不存在: " + childId);
        }
        
        // 2. 检查今日是否已录入纸质练习
        if (practiceRecordMapper.existsPaperPracticeByChildIdAndDate(childId, today)) {
            throw new IllegalStateException("今日已录入纸质练习");
        }
        
        // 3. 校验正确数不能大于总题数
        int totalQuestions = request.getTotalQuestions();
        int correctCount = request.getCorrectCount();
        if (correctCount > totalQuestions) {
            throw new IllegalArgumentException("正确题数不能大于总题数");
        }
        
        // 4. 计算正确率
        BigDecimal accuracy = BigDecimal.ZERO;
        if (totalQuestions > 0) {
            accuracy = BigDecimal.valueOf(correctCount)
                    .multiply(BigDecimal.valueOf(100))
                    .divide(BigDecimal.valueOf(totalQuestions), 2, RoundingMode.HALF_UP);
        }
        
        // 5. 检查今日是否首次练习（包括在线和纸质）
        boolean isFirstPracticeToday = !practiceRecordMapper.existsByChildIdAndDate(childId, today);
        
        // 6. 获取连续打卡天数
        int streakDays = getStreakDays(childId, today);
        if (isFirstPracticeToday) {
            streakDays++;
        }
        
        // 7. 计算经验值（纸质练习按正确题数计算）
        int expEarned = expService.calculateExp(correctCount, accuracy, streakDays, isFirstPracticeToday);
        
        // 8. 更新孩子经验值和等级
        int oldLevel = child.getLevel() != null ? child.getLevel() : 1;
        int oldExp = child.getExp() != null ? child.getExp() : 0;
        int newTotalExp = oldExp + expEarned;
        int newLevel = expService.calculateLevel(newTotalExp);
        boolean levelUp = newLevel > oldLevel;
        
        // 更新孩子信息
        child.setExp(newTotalExp);
        child.setLevel(newLevel);
        childMapper.updateById(child);
        
        // 9. 保存练习记录（来源为paper）
        PracticeRecord practiceRecord = new PracticeRecord();
        practiceRecord.setChildId(childId);
        practiceRecord.setPracticeDate(today);
        practiceRecord.setTotalQuestions(totalQuestions);
        practiceRecord.setCorrectCount(correctCount);
        practiceRecord.setWrongCount(totalQuestions - correctCount);
        practiceRecord.setAccuracy(accuracy);
        practiceRecord.setDurationSeconds(0); // 纸质练习无用时记录
        practiceRecord.setDifficulty(request.getDifficulty());
        practiceRecord.setQuestionTypes(String.join(",", request.getQuestionTypes()));
        practiceRecord.setExpEarned(expEarned);
        practiceRecord.setIsCompleted(true);
        practiceRecord.setSource("paper"); // 标记为纸质录入
        practiceRecord.setCreatedAt(LocalDateTime.now());
        practiceRecordMapper.insert(practiceRecord);
        
        // 10. 更新打卡记录
        updateCheckinRecord(childId, today, totalQuestions);
        
        // 11. 检查是否达成今日目标（默认目标为50题）
        Integer todayTotal = practiceRecordMapper.sumTotalQuestionsByChildIdAndDate(childId, today);
        boolean isTargetReached = todayTotal != null && todayTotal >= 50;
        
        log.info("纸质练习录入完成: childId={}, 总题数={}, 正确数={}, 正确率={}, 经验值={}", 
                childId, totalQuestions, correctCount, accuracy, expEarned);
        
        // 12. 构建响应
        return PaperSubmitResponse.builder()
                .expEarned(expEarned)
                .streakDays(streakDays)
                .isTargetReached(isTargetReached)
                .accuracy(accuracy.doubleValue())
                .levelUp(levelUp)
                .newLevel(newLevel)
                .totalExp(newTotalExp)
                .expToNextLevel(expService.getExpToNextLevel(newLevel, newTotalExp))
                .build();
    }

    @Override
    public boolean hasPaperPracticeToday(Long childId) {
        return practiceRecordMapper.existsPaperPracticeByChildIdAndDate(childId, LocalDate.now());
    }
}
