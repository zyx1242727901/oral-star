package com.oralstar.service;

import com.oralstar.dto.AnswerResultResponse;
import com.oralstar.dto.GenerateQuestionRequest;
import com.oralstar.dto.QuestionResponse;
import com.oralstar.dto.SubmitAnswerRequest;
import com.oralstar.entity.Question;

/**
 * 题目服务接口
 */
public interface QuestionService {

    /**
     * 生成题目
     *
     * @param request 生成题目请求
     * @return 题目响应
     */
    QuestionResponse generateQuestions(GenerateQuestionRequest request);

    /**
     * 提交答案
     *
     * @param request 提交答案请求
     * @return 答案结果响应
     */
    AnswerResultResponse submitAnswer(SubmitAnswerRequest request);

    /**
     * 根据题目ID获取题目（包含答案，用于校验）
     *
     * @param questionId 题目ID
     * @return 题目实体（包含答案）
     */
    Question getQuestionById(String questionId);

    /**
     * 从缓存中移除题目（答题完成后清理）
     *
     * @param questionId 题目ID
     */
    void removeQuestionFromCache(String questionId);
}