package com.oralstar.service;

import com.oralstar.dto.WeeklyReportResponse;

/**
 * 报告服务接口
 */
public interface ReportService {

    /**
     * 获取周报数据
     * @param userOpenid 用户openid
     * @param childId 孩子ID
     * @return 周报数据
     */
    WeeklyReportResponse getWeeklyReport(String userOpenid, Long childId);
}
