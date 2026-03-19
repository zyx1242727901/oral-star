package com.oralstar.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.oralstar.dto.WeeklyReportResponse;
import com.oralstar.entity.Child;
import com.oralstar.entity.CheckinRecord;
import com.oralstar.entity.PracticeRecord;
import com.oralstar.entity.User;
import com.oralstar.entity.WrongQuestion;
import com.oralstar.mapper.CheckinRecordMapper;
import com.oralstar.mapper.ChildMapper;
import com.oralstar.mapper.PracticeRecordMapper;
import com.oralstar.mapper.UserMapper;
import com.oralstar.mapper.WrongQuestionMapper;
import com.oralstar.service.ReportService;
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
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 报告服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ReportServiceImpl implements ReportService {

    private final PracticeRecordMapper practiceRecordMapper;
    private final ChildMapper childMapper;
    private final UserMapper userMapper;
    private final CheckinRecordMapper checkinRecordMapper;
    private final WrongQuestionMapper wrongQuestionMapper;

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("MM-dd");

    @Override
    public WeeklyReportResponse getWeeklyReport(String userOpenid, Long childId) {
        // 验证孩子归属
        Child child = childMapper.selectById(childId);
        if (child == null || !userOpenid.equals(child.getUserOpenid())) {
            throw new IllegalArgumentException("孩子不存在或不属于当前用户");
        }

        // 获取用户VIP状态
        LambdaQueryWrapper<User> userWrapper = new LambdaQueryWrapper<>();
        userWrapper.eq(User::getOpenid, userOpenid);
        User user = userMapper.selectOne(userWrapper);
        boolean isVip = user != null && user.getIsVip() != null && user.getIsVip();

        // 计算本周的日期范围（周一到周日）
        LocalDate today = LocalDate.now();
        LocalDate weekStart = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        LocalDate weekEnd = today.with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY));

        // 查询本周练习记录
        List<PracticeRecord> weekRecords = practiceRecordMapper.selectByChildIdAndDateRange(
                childId, weekStart, weekEnd);

        // 构建响应
        WeeklyReportResponse response = new WeeklyReportResponse();

        // 统计本周数据
        int totalQuestions = 0;
        int correctCount = 0;
        int totalDurationSeconds = 0;
        int expEarned = 0;
        Map<LocalDate, List<PracticeRecord>> recordsByDate = new HashMap<>();

        for (PracticeRecord record : weekRecords) {
            if (record.getIsCompleted() != null && record.getIsCompleted()) {
                totalQuestions += record.getTotalQuestions() != null ? record.getTotalQuestions() : 0;
                correctCount += record.getCorrectCount() != null ? record.getCorrectCount() : 0;
                totalDurationSeconds += record.getDurationSeconds() != null ? record.getDurationSeconds() : 0;
                expEarned += record.getExpEarned() != null ? record.getExpEarned() : 0;
            }
            recordsByDate.computeIfAbsent(record.getPracticeDate(), k -> new ArrayList<>()).add(record);
        }

        response.setTotalQuestions(totalQuestions);
        response.setCorrectCount(correctCount);
        response.setTotalDurationSeconds(totalDurationSeconds);
        response.setExpEarned(expEarned);
        response.setPracticeDays(recordsByDate.size());

        // 计算平均正确率
        if (totalQuestions > 0) {
            BigDecimal accuracy = BigDecimal.valueOf(correctCount)
                    .multiply(BigDecimal.valueOf(100))
                    .divide(BigDecimal.valueOf(totalQuestions), 2, RoundingMode.HALF_UP);
            response.setAverageAccuracy(accuracy);
        } else {
            response.setAverageAccuracy(BigDecimal.ZERO);
        }

        // 构建每日数据
        List<WeeklyReportResponse.DailyData> dailyDataList = new ArrayList<>();
        for (int i = 0; i < 7; i++) {
            LocalDate date = weekStart.plusDays(i);
            WeeklyReportResponse.DailyData dailyData = new WeeklyReportResponse.DailyData();
            dailyData.setDate(date.format(DATE_FORMATTER));
            dailyData.setDayOfWeek(date.getDayOfWeek().getValue());

            List<PracticeRecord> dayRecords = recordsByDate.getOrDefault(date, new ArrayList<>());
            int dayQuestions = 0;
            int dayCorrect = 0;

            for (PracticeRecord record : dayRecords) {
                if (record.getIsCompleted() != null && record.getIsCompleted()) {
                    dayQuestions += record.getTotalQuestions() != null ? record.getTotalQuestions() : 0;
                    dayCorrect += record.getCorrectCount() != null ? record.getCorrectCount() : 0;
                }
            }

            dailyData.setQuestionCount(dayQuestions);
            if (dayQuestions > 0) {
                BigDecimal dayAccuracy = BigDecimal.valueOf(dayCorrect)
                        .multiply(BigDecimal.valueOf(100))
                        .divide(BigDecimal.valueOf(dayQuestions), 2, RoundingMode.HALF_UP);
                dailyData.setAccuracy(dayAccuracy);
            } else {
                dailyData.setAccuracy(BigDecimal.ZERO);
            }

            // 检查是否打卡（通过查询打卡记录是否存在）
            CheckinRecord checkinRecord = checkinRecordMapper.selectByChildIdAndDate(childId, date);
            dailyData.setCheckedIn(checkinRecord != null);

            dailyDataList.add(dailyData);
        }
        response.setDailyData(dailyDataList);

        // VIP专属功能
        if (isVip) {
            // 薄弱点分析
            response.setWeakPoints(analyzeWeakPoints(childId, weekStart, weekEnd));

            // 与上周对比
            response.setComparison(compareWithLastWeek(childId, weekStart, weekEnd, 
                    totalQuestions, response.getAverageAccuracy(), recordsByDate.size()));
        } else {
            response.setWeakPoints(null);
            response.setComparison(null);
        }

        return response;
    }

    /**
     * 分析薄弱点
     */
    private List<WeeklyReportResponse.WeakPoint> analyzeWeakPoints(Long childId, 
            LocalDate weekStart, LocalDate weekEnd) {
        // 查询本周错题
        LambdaQueryWrapper<WrongQuestion> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(WrongQuestion::getChildId, childId)
                .between(WrongQuestion::getCreatedAt, weekStart.atStartOfDay(), weekEnd.plusDays(1).atStartOfDay());
        List<WrongQuestion> wrongQuestions = wrongQuestionMapper.selectList(wrapper);

        // 按题型统计错误次数
        Map<String, Integer> wrongCountByType = new HashMap<>();
        for (WrongQuestion wq : wrongQuestions) {
            String type = wq.getType();
            if (type != null) {
                wrongCountByType.merge(type, 1, Integer::sum);
            }
        }

        // 转换为薄弱点列表
        List<WeeklyReportResponse.WeakPoint> weakPoints = new ArrayList<>();
        Map<String, String> typeNames = Map.of(
                "add", "加法",
                "sub", "减法",
                "mul", "乘法",
                "div", "除法",
                "mix", "混合运算"
        );
        Map<String, String> suggestions = Map.of(
                "add", "建议多练习进位加法",
                "sub", "建议多练习退位减法",
                "mul", "建议背熟乘法口诀表",
                "div", "建议理解除法与乘法的关系",
                "mix", "建议先掌握单一运算再练习混合"
        );

        for (Map.Entry<String, Integer> entry : wrongCountByType.entrySet()) {
            WeeklyReportResponse.WeakPoint wp = new WeeklyReportResponse.WeakPoint();
            wp.setQuestionType(entry.getKey());
            wp.setQuestionTypeName(typeNames.getOrDefault(entry.getKey(), entry.getKey()));
            wp.setWrongCount(entry.getValue());
            wp.setSuggestion(suggestions.getOrDefault(entry.getKey(), "建议加强练习"));
            weakPoints.add(wp);
        }

        // 按错误次数降序排序，取前3个
        return weakPoints.stream()
                .sorted((a, b) -> b.getWrongCount().compareTo(a.getWrongCount()))
                .limit(3)
                .collect(Collectors.toList());
    }

    /**
     * 与上周对比
     */
    private WeeklyReportResponse.Comparison compareWithLastWeek(Long childId,
            LocalDate thisWeekStart, LocalDate thisWeekEnd,
            int thisWeekQuestions, BigDecimal thisWeekAccuracy, int thisWeekDays) {
        // 计算上周日期范围
        LocalDate lastWeekStart = thisWeekStart.minusWeeks(1);
        LocalDate lastWeekEnd = thisWeekEnd.minusWeeks(1);

        // 查询上周练习记录
        List<PracticeRecord> lastWeekRecords = practiceRecordMapper.selectByChildIdAndDateRange(
                childId, lastWeekStart, lastWeekEnd);

        // 统计上周数据
        int lastWeekQuestions = 0;
        int lastWeekCorrect = 0;
        Map<LocalDate, Boolean> lastWeekDates = new HashMap<>();

        for (PracticeRecord record : lastWeekRecords) {
            if (record.getIsCompleted() != null && record.getIsCompleted()) {
                lastWeekQuestions += record.getTotalQuestions() != null ? record.getTotalQuestions() : 0;
                lastWeekCorrect += record.getCorrectCount() != null ? record.getCorrectCount() : 0;
                lastWeekDates.put(record.getPracticeDate(), true);
            }
        }

        BigDecimal lastWeekAccuracy = BigDecimal.ZERO;
        if (lastWeekQuestions > 0) {
            lastWeekAccuracy = BigDecimal.valueOf(lastWeekCorrect)
                    .multiply(BigDecimal.valueOf(100))
                    .divide(BigDecimal.valueOf(lastWeekQuestions), 2, RoundingMode.HALF_UP);
        }

        // 构建对比结果
        WeeklyReportResponse.Comparison comparison = new WeeklyReportResponse.Comparison();
        comparison.setQuestionCountChange(thisWeekQuestions - lastWeekQuestions);
        comparison.setAccuracyChange(thisWeekAccuracy.subtract(lastWeekAccuracy));
        comparison.setPracticeDaysChange(thisWeekDays - lastWeekDates.size());

        // 评价
        int positiveCount = 0;
        if (comparison.getQuestionCountChange() > 0) positiveCount++;
        if (comparison.getAccuracyChange().compareTo(BigDecimal.ZERO) > 0) positiveCount++;
        if (comparison.getPracticeDaysChange() > 0) positiveCount++;

        if (positiveCount >= 2) {
            comparison.setEvaluation("improved");
        } else if (positiveCount == 0) {
            comparison.setEvaluation("declined");
        } else {
            comparison.setEvaluation("stable");
        }

        return comparison;
    }
}
