package com.oralstar.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * 完成练习请求 DTO
 */
@Data
public class CompletePracticeRequest {

    /**
     * 孩子ID
     */
    @NotNull(message = "孩子ID不能为空")
    private Long childId;

    /**
     * 练习记录ID（由生成题目接口返回，如果是新练习则为空）
     */
    private Long practiceId;

    /**
     * 答题记录列表
     */
    private List<AnswerRecord> answers;

    /**
     * 练习难度
     */
    private String difficulty;

    /**
     * 用时秒数
     */
    private Integer durationSeconds;

    /**
     * 答题记录内部类
     */
    @Data
    public static class AnswerRecord {
        /**
         * 题目ID
         */
        private String questionId;

        /**
         * 题目内容
         */
        private String content;

        /**
         * 题目类型
         */
        private String type;

        /**
         * 正确答案
         */
        private String correctAnswer;

        /**
         * 用户答案
         */
        private String userAnswer;

        /**
         * 是否正确
         */
        private Boolean isCorrect;
    }
}
