package com.oralstar.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 题目响应DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QuestionResponse {

    /**
     * 题目列表
     */
    private List<QuestionItem> questions;

    /**
     * 题目项
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class QuestionItem {

        /**
         * 题目ID（用于后续答案校验）
         */
        private String id;

        /**
         * 题目内容（不包含答案）
         * 格式示例："5 + 3 = ?", "1.25 + 2.36 = ?", "1/4 + 2/4 = ?"
         */
        private String content;

        /**
         * 题目类型
         * add, sub, mul, div, decimal_add, decimal_sub, fraction_add, fraction_sub
         */
        private String type;

        /**
         * 题目难度
         */
        private String difficulty;
    }
}
