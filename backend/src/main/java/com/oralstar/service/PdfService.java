
package com.oralstar.service;

import com.oralstar.dto.GeneratePdfRequest;
import com.oralstar.dto.PdfResponse;

/**
 * PDF服务接口
 */
public interface PdfService {

    /**
     * 生成PDF练习题
     *
     * @param userOpenid 用户openid
     * @param request 生成PDF请求
     * @return PDF响应
     */
    PdfResponse generatePdf(String userOpenid, GeneratePdfRequest request);

    /**
     * 检查用户今日剩余PDF生成次数
     *
     * @param userOpenid 用户openid
     * @return 剩余次数（VIP用户返回-1表示无限制）
     */
    int getRemainingCount(String userOpenid);
}
