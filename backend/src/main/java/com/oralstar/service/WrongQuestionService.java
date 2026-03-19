
package com.oralstar.service;

import com.oralstar.dto.WrongQuestionListResponse;

/**
 * 错题服务接口
 */
public interface WrongQuestionService {

    /**
     * 获取错题列表
     *
     * @param childId 孩子ID
     * @param questionType 题型筛选（可选）
     * @param page 页码
     * @param pageSize 每页大小
     * @return 错题列表响应
     */
    WrongQuestionListResponse getWrongQuestionList(Long childId, String questionType, Integer page, Integer pageSize);
}
