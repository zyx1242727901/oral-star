package com.oralstar.controller;

import com.oralstar.common.Result;
import com.oralstar.dto.CompletePracticeRequest;
import com.oralstar.dto.PracticeResultResponse;
import com.oralstar.service.PracticeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 练习控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/practice")
@RequiredArgsConstructor
public class PracticeController {

    private final PracticeService practiceService;

    /**
     * 完成练习
     * POST /api/v1/practice/complete
     * 
     * @param request 完成练习请求
     * @return 练习结果响应
     */
    @PostMapping("/complete")
    public Result<PracticeResultResponse> completePractice(@Valid @RequestBody CompletePracticeRequest request) {
        log.info("完成练习请求: childId={}", request.getChildId());
        
        try {
            PracticeResultResponse response = practiceService.completePractice(request);
            return Result.success(response);
        } catch (IllegalArgumentException e) {
            log.warn("完成练习失败: {}", e.getMessage());
            return Result.error(400, e.getMessage());
        } catch (Exception e) {
            log.error("完成练习异常", e);
            return Result.error(500, "系统错误，请稍后重试");
        }
    }
}
