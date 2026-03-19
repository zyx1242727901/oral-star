package com.oralstar.controller;

import com.oralstar.common.ApiResponse;
import com.oralstar.dto.WeeklyReportResponse;
import com.oralstar.exception.BusinessException;
import com.oralstar.service.ReportService;
import com.oralstar.utils.JwtUtil;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * 报告控制器
 * 处理周报、月报等统计报告相关的API请求
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/report")
@RequiredArgsConstructor
public class ReportController {

    private final ReportService reportService;
    private final JwtUtil jwtUtil;

    /**
     * 获取周报数据
     * GET /api/v1/report/weekly
     *
     * @param childId 孩子ID
     * @param httpRequest HTTP请求，用于获取token
     * @return 周报数据
     */
    @GetMapping("/weekly")
    public ApiResponse<WeeklyReportResponse> getWeeklyReport(
            @RequestParam Long childId,
            HttpServletRequest httpRequest) {
        try {
            String userOpenid = getUserOpenidFromRequest(httpRequest);
            log.info("获取周报请求: userOpenid={}, childId={}", userOpenid, childId);

            if (childId == null) {
                return ApiResponse.error(400, "孩子ID不能为空");
            }

            WeeklyReportResponse response = reportService.getWeeklyReport(userOpenid, childId);
            return ApiResponse.success(response);
        } catch (BusinessException e) {
            log.warn("获取周报失败: {}", e.getMessage());
            return ApiResponse.error(e.getCode(), e.getMessage());
        } catch (IllegalArgumentException e) {
            log.warn("获取周报失败: {}", e.getMessage());
            return ApiResponse.error(400, e.getMessage());
        } catch (Exception e) {
            log.error("获取周报异常", e);
            return ApiResponse.error(500, "获取周报失败");
        }
    }

    /**
     * 从HTTP请求中获取用户openid
     * 通过解析Authorization头中的JWT token获取
     */
    private String getUserOpenidFromRequest(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            throw new BusinessException(401, "请先登录");
        }
        
        String token = authHeader.substring(7);
        String openid = jwtUtil.getOpenidFromToken(token);
        if (openid == null) {
            throw new BusinessException(401, "登录已过期，请重新登录");
        }
        
        return openid;
    }
}
