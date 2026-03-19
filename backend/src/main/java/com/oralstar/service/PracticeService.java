package com.oralstar.service;

import com.oralstar.dto.CompletePracticeRequest;
import com.oralstar.dto.PaperSubmitRequest;
import com.oralstar.dto.PaperSubmitResponse;
import com.oralstar.dto.PracticeResultResponse;

/**
 * 练习服务接口
 */
public interface PracticeService {

    /**
     * 完成练习
     * 
     * @param request 完成练习请求
     * @return 练习结果响应
     */
    PracticeResultResponse completePractice(CompletePracticeRequest request);

    /**
     * 提交纸质练习录入
     * 
     * @param request 纸质练习录入请求
     * @return 纸质练习录入响应
     */
    PaperSubmitResponse submitPaperPractice(PaperSubmitRequest request);

    /**
     * 检查今日是否已录入纸质练习
     * 
     * @param childId 孩子ID
     * @return true-已录入，false-未录入
     */
    boolean hasPaperPracticeToday(Long childId);
}
