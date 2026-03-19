
package com.oralstar.controller;

import com.oralstar.common.ApiResponse;
import com.oralstar.dto.PaperSubmitRequest;
import com.oralstar.dto.PaperSubmitResponse;
import com.oralstar.service.PracticeService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * 纸质练习录入控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/paper")
@RequiredArgsConstructor
public class PaperController {

    private final PracticeService practiceService;

    /**
     * 提交纸质练习录入
     * POST /api/v1/paper/submit
     */
    @PostMapping("/submit")
    public ApiResponse<PaperSubmitResponse> submitPaperPractice(
            @Valid @RequestBody PaperSubmitRequest request,
            HttpServletRequest httpRequest) {
        
        // 从请求属性中获取用户openid（由JWT拦截器设置）
        String userOpenid = (String) httpRequest.getAttribute("userOpenid");
        if (userOpenid == null || userOpenid.isEmpty()) {
            return ApiResponse.error(401, "请先登录");
        }
        
        try {
            // 参数校验
            if (request.getChildId() == null) {
                return ApiResponse.error(400, "孩子ID不能为空");
            }
            if (request.getTotalQuestions() == null || request.getTotalQuestions() <= 0) {
                return ApiResponse.error(400, "总题数必须大于0");
            }
            if (request.getCorrectCount() == null || request.getCorrectCount() < 0) {
                return ApiResponse.error(400, "正确题数不能为负数");
            }
            if (request.getCorrectCount() > request.getTotalQuestions()) {
                return ApiResponse.error(400, "正确题数不能大于总题数");
            }
            if (request.getQuestionTypes() == null || request.getQuestionTypes().isEmpty()) {
                return ApiResponse.error(400, "请至少选择一种题型");
            }
            
            // 提交纸质练习
            PaperSubmitResponse response = practiceService.submitPaperPractice(request);
            return ApiResponse.success(response);
            
        } catch (IllegalStateException e) {
            // 今日已录入
            log.warn("纸质练习录入失败: {}", e.getMessage());
            return ApiResponse.error(400, e.getMessage());
        } catch (IllegalArgumentException e) {
            // 参数错误
            log.warn("纸质练习录入参数错误: {}", e.getMessage());
            return ApiResponse.error(400, e.getMessage());
        } catch (Exception e) {
            log.error("纸质练习录入异常", e);
            return ApiResponse.error(500, "系统错误，请稍后重试");
        }
    }

    /**
     * 检查今日是否已录入纸质练习
     * GET /api/v1/paper/check
     */
    @GetMapping("/check")
    public ApiResponse<Boolean> checkPaperPracticeToday(
            @RequestParam Long childId,
            HttpServletRequest httpRequest) {
        
        // 从请求属性中获取用户openid（由JWT拦截器设置）
        String userOpenid = (String) httpRequest.getAttribute("userOpenid");
        if (userOpenid == null || userOpenid.isEmpty()) {
            return ApiResponse.error(401, "请先登录");
        }
        
        try {
            boolean hasPractice = practiceService.hasPaperPracticeToday(childId);
            return ApiResponse.success(hasPractice);
        } catch (Exception e) {
            log.error("检查纸质练习状态异常", e);
            return ApiResponse.error(500, "系统错误，请稍后重试");
        }
    }
}
