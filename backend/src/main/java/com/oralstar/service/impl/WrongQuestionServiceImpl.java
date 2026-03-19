
package com.oralstar.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.oralstar.dto.WrongQuestionListResponse;
import com.oralstar.entity.WrongQuestion;
import com.oralstar.mapper.WrongQuestionMapper;
import com.oralstar.service.WrongQuestionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 错题服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class WrongQuestionServiceImpl implements WrongQuestionService {

    private final WrongQuestionMapper wrongQuestionMapper;

    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /**
     * 题型名称映射
     */
    private static final Map<String, String> TYPE_NAMES = new HashMap<>();
    static {
        TYPE_NAMES.put("add", "加法");
        TYPE_NAMES.put("sub", "减法");
        TYPE_NAMES.put("mul", "乘法");
        TYPE_NAMES.put("div", "除法");
        TYPE_NAMES.put("mixed", "混合运算");
        TYPE_NAMES.put("decimal_add", "小数加法");
        TYPE_NAMES.put("decimal_sub", "小数减法");
        TYPE_NAMES.put("fraction_add", "分数加法");
        TYPE_NAMES.put("fraction_sub", "分数减法");
    }

    @Override
    public WrongQuestionListResponse getWrongQuestionList(Long childId, String questionType, Integer page, Integer pageSize) {
        WrongQuestionListResponse response = new WrongQuestionListResponse();
        
        // 设置默认值
        if (page == null || page < 1) {
            page = 1;
        }
        if (pageSize == null || pageSize < 1) {
            pageSize = 20;
        }
        if (pageSize > 50) {
            pageSize = 50; // 最大每页50条
        }
        
        // 构建查询条件
        LambdaQueryWrapper<WrongQuestion> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(WrongQuestion::getChildId, childId);
        
        // 只查询未掌握的错题（活跃错题）
        wrapper.eq(WrongQuestion::getIsMastered, false);
        
        // 题型筛选
        if (questionType != null && !questionType.isEmpty() && !"all".equals(questionType)) {
            wrapper.eq(WrongQuestion::getType, questionType);
        }
        
        // 按最后错误时间倒序
        wrapper.orderByDesc(WrongQuestion::getLastWrongAt);
        
        // 分页查询
        Page<WrongQuestion> pageResult = wrongQuestionMapper.selectPage(new Page<>(page, pageSize), wrapper);
        
        // 转换为响应DTO
        List<WrongQuestionListResponse.WrongQuestionItem> items = new ArrayList<>();
        for (WrongQuestion wq : pageResult.getRecords()) {
            WrongQuestionListResponse.WrongQuestionItem item = new WrongQuestionListResponse.WrongQuestionItem();
            item.setId(wq.getId());
            item.setContent(wq.getContent());
            item.setCorrectAnswer(wq.getCorrectAnswer());
            item.setUserAnswer(wq.getUserAnswer());
            item.setQuestionType(wq.getType());
            item.setQuestionTypeName(TYPE_NAMES.getOrDefault(wq.getType(), wq.getType()));
            item.setDifficulty(wq.getDifficulty());
            item.setWrongCount(wq.getWrongCount());
            if (wq.getLastWrongAt() != null) {
                item.setLastWrongTime(wq.getLastWrongAt().format(DATE_TIME_FORMATTER));
            }
            item.setIsMastered(wq.getIsMastered());
            items.add(item);
        }
        
        response.setWrongQuestions(items);
        response.setTotal((int) pageResult.getTotal());
        response.setPage(page);
        response.setPageSize(pageSize);
        response.setTotalPages((int) pageResult.getPages());
        
        // 计算题型统计（统计所有未掌握的错题）
        List<WrongQuestionListResponse.TypeStat> typeStats = calculateTypeStats(childId);
        response.setTypeStats(typeStats);
        
        log.info("获取错题列表: childId={}, questionType={}, page={}, pageSize={}, total={}", 
                childId, questionType, page, pageSize, pageResult.getTotal());
        
        return response;
    }
    
    /**
     * 计算题型统计
     */
    private List<WrongQuestionListResponse.TypeStat> calculateTypeStats(Long childId) {
        // 查询所有未掌握的错题
        LambdaQueryWrapper<WrongQuestion> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(WrongQuestion::getChildId, childId)
               .eq(WrongQuestion::getIsMastered, false)
               .select(WrongQuestion::getType);
        
        List<WrongQuestion> allWrongQuestions = wrongQuestionMapper.selectList(wrapper);
        
        if (allWrongQuestions.isEmpty()) {
            return new ArrayList<>();
        }
        
        // 按题型分组统计
        Map<String, Long> typeCountMap = allWrongQuestions.stream()
                .collect(Collectors.groupingBy(
                        wq -> wq.getType() != null ? wq.getType() : "unknown",
                        Collectors.counting()
                ));
        
        int total = allWrongQuestions.size();
        
        // 转换为统计列表
        List<WrongQuestionListResponse.TypeStat> stats = new ArrayList<>();
        for (Map.Entry<String, Long> entry : typeCountMap.entrySet()) {
            WrongQuestionListResponse.TypeStat stat = new WrongQuestionListResponse.TypeStat();
            stat.setType(entry.getKey());
            stat.setTypeName(TYPE_NAMES.getOrDefault(entry.getKey(), entry.getKey()));
            stat.setCount(entry.getValue().intValue());
            stat.setPercentage(Math.round(entry.getValue() * 100.0 / total * 100) / 100.0);
            stats.add(stat);
        }
        
        // 按数量倒序排列
        stats.sort((a, b) -> b.getCount() - a.getCount());
        
        return stats;
    }
}
