package com.oralstar.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 答案结果响应DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AnswerResultResponse {

    /**
     * 是否正确
     */
    private Boolean isCorrect;

    /**
     * 正确答案
     */
    private String correctAnswer;

    /**
     * 获得的经验值
     */
    private Integer expEarned;
}
