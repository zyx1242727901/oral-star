package com.oralstar.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.oralstar.dto.ChildHomeResponse;
import com.oralstar.dto.ParentHomeResponse;
import com.oralstar.entity.Achievement;
import com.oralstar.entity.Child;
import com.oralstar.entity.PracticeRecord;
import com.oralstar.mapper.AchievementMapper;
import com.oralstar.mapper.CheckinRecordMapper;
import com.oralstar.mapper.ChildMapper;
import com.oralstar.mapper.PracticeRecordMapper;
import com.oralstar.mapper.WrongQuestionMapper;
import com.oralstar.service.ExpService;
import com.oralstar.service.HomeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 首页服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class HomeServiceImpl implements HomeService {

    private final ChildMapper childMapper;
    private final PracticeRecordMapper practiceRecordMapper;
    private final CheckinRecordMapper checkinRecordMapper;
    private final WrongQuestionMapper wrongQuestionMapper;
    private final AchievementMapper achievementMapper;
    private final ExpService expService;

    /**
     * 勋章代码到名称的映射
     */
    private static final Map<String, String> ACHIEVEMENT_NAMES = Map.ofEntries(
            Map.entry("accuracy_90", "精准小能手"),
            Map.entry("accuracy_95", "神算子"),
            Map.entry("accuracy_100", "完美答卷"),
            Map.entry("count_100", "百题斩"),
            Map.entry("count_500", "五百题达人"),
            Map.entry("count_1000", "千题王者"),
            Map.entry("streak_7", "周周坚持"),
            Map.entry("streak_30", "月度之星"),
            Map.entry("streak_100", "百日传奇"),
            Map.entry("perfect_10", "十全十美"),
            Map.entry("perfect_50", "半百完美"),
            Map.entry("perfect_100", "百次完美")
    );

    /**
     * 勋章代码到图标的映射
     */
    private static final Map<String, String> ACHIEVEMENT_ICONS = Map.ofEntries(
            Map.entry("accuracy_90", "🎯"),
            Map.entry("accuracy_95", "🧮"),
            Map.entry("accuracy_100", "💯"),
            Map.entry("count_100", "⚔️"),
            Map.entry("count_500", "🏆"),
            Map.entry("count_1000", "👑"),
            Map.entry("streak_7", "🔥"),
            Map.entry("streak_30", "⭐"),
            Map.entry("streak_100", "🌟"),
            Map.entry("perfect_10", "🎖️"),
            Map.entry("perfect_50", "🏅"),
            Map.entry("perfect_100", "🥇")
    );

    @Override
    public ParentHomeResponse getParentHomeData(String userOpenid, Long childId) {
        ParentHomeResponse response = new ParentHomeResponse();
        
        // 1. 获取孩子信息
        Child child = getChild(userOpenid, childId);
        
        if (child == null) {
            // 无孩子档案
            response.setHasChild(false);
            response.setChildInfo(null);
            response.setTodayStats(createEmptyTodayStats());
            response.setWeekStats(createEmptyWeekStats());
            response.setWrongCount(0);
            return response;
        }
        
        response.setHasChild(true);
        
        // 2. 构建孩子信息
        response.setChildInfo(buildChildInfo(child));
        
        // 3. 构建今日统计
        response.setTodayStats(buildTodayStats(child));
        
        // 4. 构建本周统计
        response.setWeekStats(buildWeekStats(child.getId()));
        
        // 5. 获取错题数量
        Integer wrongCount = wrongQuestionMapper.countByChildId(child.getId());
        response.setWrongCount(wrongCount != null ? wrongCount : 0);
        
        log.info("获取家长首页数据: userOpenid={}, childId={}", userOpenid, child.getId());
        
        return response;
    }
    
    /**
     * 获取孩子信息
     */
    private Child getChild(String userOpenid, Long childId) {
        if (childId != null) {
            // 指定了孩子ID，验证是否属于该用户
            Child child = childMapper.selectById(childId);
            if (child != null && userOpenid.equals(child.getUserOpenid())) {
                return child;
            }
        }
        
        // 获取当前激活的孩子
        LambdaQueryWrapper<Child> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Child::getUserOpenid, userOpenid)
               .eq(Child::getIsActive, true)
               .last("LIMIT 1");
        Child activeChild = childMapper.selectOne(wrapper);
        
        if (activeChild != null) {
            return activeChild;
        }
        
        // 没有激活的孩子，获取第一个孩子
        LambdaQueryWrapper<Child> firstWrapper = new LambdaQueryWrapper<>();
        firstWrapper.eq(Child::getUserOpenid, userOpenid)
                    .orderByAsc(Child::getCreatedAt)
                    .last("LIMIT 1");
        return childMapper.selectOne(firstWrapper);
    }
    
    /**
     * 构建孩子信息
     */
    private ParentHomeResponse.ChildInfo buildChildInfo(Child child) {
        ParentHomeResponse.ChildInfo childInfo = new ParentHomeResponse.ChildInfo();
        childInfo.setId(child.getId());
        childInfo.setName(child.getName());
        childInfo.setGrade(child.getGrade());
        childInfo.setAvatarId(child.getAvatarId());
        childInfo.setLevel(child.getLevel() != null ? child.getLevel() : 1);
        childInfo.setExp(child.getExp() != null ? child.getExp() : 0);
        childInfo.setExpToNextLevel(expService.getExpToNextLevel(
                childInfo.getLevel(), childInfo.getExp()));
        childInfo.setThemeColor(child.getThemeColor());
        return childInfo;
    }
    
    /**
     * 构建今日统计
     */
    private ParentHomeResponse.TodayStats buildTodayStats(Child child) {
        ParentHomeResponse.TodayStats todayStats = new ParentHomeResponse.TodayStats();
        LocalDate today = LocalDate.now();
        Long childId = child.getId();
        
        // 今日完成题数
        List<PracticeRecord> todayRecords = practiceRecordMapper.selectByChildIdAndDate(childId, today);
        int completed = 0;
        int correctCount = 0;
        int totalQuestions = 0;
        
        for (PracticeRecord record : todayRecords) {
            if (record.getTotalQuestions() != null) {
                completed += record.getTotalQuestions();
                totalQuestions += record.getTotalQuestions();
            }
            if (record.getCorrectCount() != null) {
                correctCount += record.getCorrectCount();
            }
        }
        
        todayStats.setCompleted(completed);
        todayStats.setTarget(child.getDailyTarget() != null ? child.getDailyTarget() : 20);
        
        // 今日正确率
        if (totalQuestions > 0) {
            BigDecimal accuracy = BigDecimal.valueOf(correctCount)
                    .multiply(BigDecimal.valueOf(100))
                    .divide(BigDecimal.valueOf(totalQuestions), 2, RoundingMode.HALF_UP);
            todayStats.setAccuracy(accuracy);
        } else {
            todayStats.setAccuracy(BigDecimal.ZERO);
        }
        
        // 连续打卡天数
        Integer streakDays = checkinRecordMapper.calculateStreakDays(childId, today);
        todayStats.setStreakDays(streakDays != null ? streakDays : 0);
        
        return todayStats;
    }
    
    /**
     * 构建本周统计
     */
    private ParentHomeResponse.WeekStats buildWeekStats(Long childId) {
        ParentHomeResponse.WeekStats weekStats = new ParentHomeResponse.WeekStats();
        
        // 计算本周的开始和结束日期（周一到周日）
        LocalDate today = LocalDate.now();
        LocalDate weekStart = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        LocalDate weekEnd = today.with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY));
        
        // 查询本周的练习记录
        List<PracticeRecord> weekRecords = practiceRecordMapper.selectByChildIdAndDateRange(
                childId, weekStart, weekEnd);
        
        int totalQuestions = 0;
        int totalCorrect = 0;
        int practiceDays = 0;
        LocalDate lastPracticeDate = null;
        
        for (PracticeRecord record : weekRecords) {
            if (record.getTotalQuestions() != null) {
                totalQuestions += record.getTotalQuestions();
            }
            if (record.getCorrectCount() != null) {
                totalCorrect += record.getCorrectCount();
            }
            // 统计练习天数（去重）
            if (record.getPracticeDate() != null && 
                    (lastPracticeDate == null || !record.getPracticeDate().equals(lastPracticeDate))) {
                practiceDays++;
                lastPracticeDate = record.getPracticeDate();
            }
        }
        
        weekStats.setTotalQuestions(totalQuestions);
        weekStats.setPracticeDays(practiceDays);
        
        // 计算平均正确率
        if (totalQuestions > 0) {
            BigDecimal avgAccuracy = BigDecimal.valueOf(totalCorrect)
                    .multiply(BigDecimal.valueOf(100))
                    .divide(BigDecimal.valueOf(totalQuestions), 2, RoundingMode.HALF_UP);
            weekStats.setAvgAccuracy(avgAccuracy);
        } else {
            weekStats.setAvgAccuracy(BigDecimal.ZERO);
        }
        
        return weekStats;
    }
    
    /**
     * 创建空的今日统计
     */
    private ParentHomeResponse.TodayStats createEmptyTodayStats() {
        ParentHomeResponse.TodayStats todayStats = new ParentHomeResponse.TodayStats();
        todayStats.setCompleted(0);
        todayStats.setTarget(20);
        todayStats.setAccuracy(BigDecimal.ZERO);
        todayStats.setStreakDays(0);
        return todayStats;
    }
    
    /**
     * 创建空的本周统计
     */
    private ParentHomeResponse.WeekStats createEmptyWeekStats() {
        ParentHomeResponse.WeekStats weekStats = new ParentHomeResponse.WeekStats();
        weekStats.setTotalQuestions(0);
        weekStats.setAvgAccuracy(BigDecimal.ZERO);
        weekStats.setPracticeDays(0);
        return weekStats;
    }

    @Override
    public ChildHomeResponse getChildHomeData(String userOpenid, Long childId) {
        ChildHomeResponse response = new ChildHomeResponse();
        
        // 1. 获取孩子信息
        Child child = getChild(userOpenid, childId);
        
        if (child == null) {
            // 无孩子档案，返回空数据
            response.setChildInfo(null);
            response.setTodayProgress(createEmptyTodayProgress());
            response.setAchievementsPreview(new ArrayList<>());
            response.setStats(createEmptyStats());
            return response;
        }
        
        // 2. 构建孩子信息
        response.setChildInfo(buildChildHomeInfo(child));
        
        // 3. 构建今日进度
        response.setTodayProgress(buildTodayProgress(child));
        
        // 4. 构建勋章预览（最新6个）
        response.setAchievementsPreview(buildAchievementsPreview(child.getId()));
        
        // 5. 构建统计数据
        response.setStats(buildStats(child));
        
        log.info("获取孩子首页数据: userOpenid={}, childId={}", userOpenid, child.getId());
        
        return response;
    }
    
    /**
     * 构建孩子首页的孩子信息
     */
    private ChildHomeResponse.ChildInfo buildChildHomeInfo(Child child) {
        ChildHomeResponse.ChildInfo childInfo = new ChildHomeResponse.ChildInfo();
        childInfo.setId(child.getId());
        childInfo.setName(child.getName());
        childInfo.setGrade(child.getGrade());
        childInfo.setAvatarId(child.getAvatarId());
        childInfo.setLevel(child.getLevel() != null ? child.getLevel() : 1);
        childInfo.setThemeColor(child.getThemeColor());
        return childInfo;
    }
    
    /**
     * 构建今日进度
     */
    private ChildHomeResponse.TodayProgress buildTodayProgress(Child child) {
        ChildHomeResponse.TodayProgress todayProgress = new ChildHomeResponse.TodayProgress();
        LocalDate today = LocalDate.now();
        Long childId = child.getId();
        
        // 今日完成题数
        List<PracticeRecord> todayRecords = practiceRecordMapper.selectByChildIdAndDate(childId, today);
        int completed = 0;
        
        for (PracticeRecord record : todayRecords) {
            if (record.getTotalQuestions() != null) {
                completed += record.getTotalQuestions();
            }
        }
        
        int target = child.getDailyTarget() != null ? child.getDailyTarget() : 20;
        
        todayProgress.setCompleted(completed);
        todayProgress.setTarget(target);
        todayProgress.setIsTargetReached(completed >= target);
        
        return todayProgress;
    }
    
    /**
     * 构建勋章预览（最新6个）
     */
    private List<ChildHomeResponse.AchievementPreview> buildAchievementsPreview(Long childId) {
        List<ChildHomeResponse.AchievementPreview> previews = new ArrayList<>();
        
        // 查询最新6个勋章
        List<Achievement> achievements = achievementMapper.selectLatestAchievementsByChildId(childId, 6);
        
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        
        for (Achievement achievement : achievements) {
            ChildHomeResponse.AchievementPreview preview = new ChildHomeResponse.AchievementPreview();
            String code = achievement.getAchievementCode();
            preview.setCode(code);
            preview.setName(ACHIEVEMENT_NAMES.getOrDefault(code, "未知勋章"));
            preview.setIcon(ACHIEVEMENT_ICONS.getOrDefault(code, "🏅"));
            if (achievement.getUnlockedAt() != null) {
                preview.setUnlockedAt(achievement.getUnlockedAt().format(formatter));
            }
            previews.add(preview);
        }
        
        return previews;
    }
    
    /**
     * 构建统计数据
     */
    private ChildHomeResponse.Stats buildStats(Child child) {
        ChildHomeResponse.Stats stats = new ChildHomeResponse.Stats();
        LocalDate today = LocalDate.now();
        Long childId = child.getId();
        
        // 连续打卡天数
        Integer streakDays = checkinRecordMapper.calculateStreakDays(childId, today);
        stats.setStreakDays(streakDays != null ? streakDays : 0);
        
        // 累计答对题数
        Integer totalCorrect = practiceRecordMapper.sumCorrectCountByChildId(childId);
        stats.setTotalCorrect(totalCorrect != null ? totalCorrect : 0);
        
        // 当前等级和经验值
        int level = child.getLevel() != null ? child.getLevel() : 1;
        int exp = child.getExp() != null ? child.getExp() : 0;
        stats.setLevel(level);
        stats.setExp(exp);
        stats.setExpToNextLevel(expService.getExpToNextLevel(level, exp));
        
        return stats;
    }
    
    /**
     * 创建空的今日进度
     */
    private ChildHomeResponse.TodayProgress createEmptyTodayProgress() {
        ChildHomeResponse.TodayProgress todayProgress = new ChildHomeResponse.TodayProgress();
        todayProgress.setCompleted(0);
        todayProgress.setTarget(20);
        todayProgress.setIsTargetReached(false);
        return todayProgress;
    }
    
    /**
     * 创建空的统计数据
     */
    private ChildHomeResponse.Stats createEmptyStats() {
        ChildHomeResponse.Stats stats = new ChildHomeResponse.Stats();
        stats.setStreakDays(0);
        stats.setTotalCorrect(0);
        stats.setLevel(1);
        stats.setExp(0);
        stats.setExpToNextLevel(100);
        return stats;
    }
}
