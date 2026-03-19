
package com.oralstar.dto;

import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * 错题列表响应DTO
 */
@Data
public class WrongQuestionListResponse {
    
    /**
     * 错题列表
     */
    private List<WrongQuestionItem> wrongQuestions;
    
    /**
     * 总数
     */
    private Integer total;
    
    /**
     * 当前页码
     */
    private Integer page;
    
    /**
     * 每页大小
     */
    private Integer pageSize;
    
    /**
     * 总页数
     */
    private Integer totalPages;
    
    /**
     * 题型统计
     */
    private List<TypeStat> typeStats;
    
    /**
     * 错题项
     */
    @Data
    public static class WrongQuestionItem {
        /**
         * 错题ID
         */
        private Long id;
        
        /**
         * 题目内容
         */
        private String content;
        
        /**
         * 正确答案
         */
        private String correctAnswer;
        
        /**
         * 用户错误答案
         */
        private String userAnswer;
        
        /**
         * 题目类型
         */
        private String questionType;
        
        /**
         * 题目类型名称
         */
        private String questionTypeName;
        
        /**
         * 题目难度
         */
        private String difficulty;
        
        /**
         * 错误次数
         */
        private Integer wrongCount;
        
        /**
         * 最后错误时间
         */
        private String lastWrongTime;
        
        /**
         * 是否已掌握
         */
        private Boolean isMastered;
    }
    
    /**
     * 题型统计
     */
    @Data
    public static class TypeStat {
        /**
         * 题型代码
         */
        private String type;
        
        /**
         * 题型名称
         */
        private String typeName;
        
        /**
         * 数量
         */
        private Integer count;
        
        /**
         * 占比（百分比）
         */
        private Double percentage;
    }
}
