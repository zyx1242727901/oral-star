package com.oralstar.controller;

import com.oralstar.common.ApiResponse;
import com.oralstar.dto.AnswerResultResponse;
import com.oralstar.dto.GenerateQuestionRequest;
import com.oralstar.dto.QuestionResponse;
import com.oralstar.dto.SubmitAnswerRequest;
import com.oralstar.service.QuestionService;
import com.oralstar.utils.JwtUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 题目控制器
 * 处理题目相关的API请求
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/question")
@RequiredArgsConstructor
public class QuestionController {

    private final QuestionService questionService;
    private final JwtUtil jwtUtil;

    /**
     * 生成题目接口
     * POST /api/v1/question/generate
     *
     * @param request 生成题目请求
     * @return 题目响应
     */
    @PostMapping("/generate")
    public ApiResponse<QuestionResponse> generateQuestions(@Valid @RequestBody GenerateQuestionRequest request) {
        log.info("收到生成题目请求, childId={}, count={}", request.getChildId(), request.getCount());

        try {
            QuestionResponse response = questionService.generateQuestions(request);
            log.info("题目生成成功, 题目数量={}", response.getQuestions().size());
            return ApiResponse.success(response);
        } catch (RuntimeException e) {
            log.error("题目生成失败: {}", e.getMessage(), e);

            // 根据异常类型返回不同的错误码
            if (e.getMessage().contains("孩子档案不存在")) {
                return ApiResponse.notFound(e.getMessage());
            }

            return ApiResponse.badRequest(e.getMessage());
        } catch (Exception e) {
            log.error("题目生成异常: {}", e.getMessage(), e);
            return ApiResponse.serverError("服务暂时不可用，请重试");
        }
    }

    /**
     * 提交答案接口
     * POST /api/v1/question/answer
     *
     * @param request 提交答案请求
     * @param httpRequest HTTP请求，用于获取token
     * @return 答案结果响应
     */
    @PostMapping("/answer")
    public ApiResponse<AnswerResultResponse> submitAnswer(
            @Valid @RequestBody SubmitAnswerRequest request,
            HttpServletRequest httpRequest) {
        
        // 验证用户登录状态
        getUserOpenidFromRequest(httpRequest);
        
        log.info("收到提交答案请求, questionId={}, childId={}", request.getQuestionId(), request.getChildId());

        try {
            AnswerResultResponse response = questionService.submitAnswer(request);
            log.info("答案提交成功, isCorrect={}, expEarned={}", response.getIsCorrect(), response.getExpEarned());
            return ApiResponse.success(response);
        } catch (RuntimeException e) {
            log.error("答案提交失败: {}", e.getMessage(), e);

            // 根据异常类型返回不同的错误码
            if (e.getMessage().contains("题目不存在")) {
                return ApiResponse.notFound(e.getMessage());
            }

            return ApiResponse.badRequest(e.getMessage());
        } catch (Exception e) {
            log.error("答案提交异常: {}", e.getMessage(), e);
            return ApiResponse.serverError("服务暂时不可用，请重试");
        }
    }

    /**
     * 从HTTP请求中获取用户openid
     * 通过解析Authorization头中的JWT token获取
     */
    private String getUserOpenidFromRequest(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            throw new com.oralstar.exception.BusinessException(401, "请先登录");
        }
        
        String token = authHeader.substring(7);
        String openid = jwtUtil.getOpenidFromToken(token);
        if (openid == null) {
            throw new com.oralstar.exception.BusinessException(401, "登录已过期，请重新登录");
        }
        
        return openid;
    }
}